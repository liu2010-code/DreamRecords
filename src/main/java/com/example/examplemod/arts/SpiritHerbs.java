package com.example.examplemod.arts;

import static com.example.examplemod.DreamRecords.*;
import com.example.examplemod.cultivation.RealmRules;
import com.mojang.serialization.MapCodec;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class SpiritHerbs {
    public enum Soil {
        CLOUD, WOOD, FROST, ASH, STAR, RIFT;
        public Supplier<Block> block;
    }

    public enum Herb {
        CLOUD_PEAKS(1, Soil.CLOUD), MIST_MEADOW(0, Soil.CLOUD), PINE_RIDGE(1, Soil.CLOUD),
        JADE_BAMBOO(1, Soil.WOOD), HERBAL_CREEK(0, Soil.WOOD), SPIRIT_FOREST(2, Soil.WOOD),
        ANCIENT_SNOWPEAKS(2, Soil.FROST), GLACIAL_GROTTO(3, Soil.FROST),
        SUNKEN_PORT(2, Soil.ASH), WITHERED_WOODS(3, Soil.ASH), DEEP_NECROPOLIS(4, Soil.ASH),
        CELESTIAL_TERRACE(4, Soil.STAR), STAR_TARN(5, Soil.STAR),
        LAST_TIDE(5, Soil.RIFT), CHAOS_RIFT(6, Soil.RIFT);

        public final int tier;
        public final Soil soil;
        public Supplier<Crop> crop;
        Supplier<Item> medicine;
        boolean liquid() {
            return switch (this) {
                case MIST_MEADOW, HERBAL_CREEK, GLACIAL_GROTTO, SUNKEN_PORT, DEEP_NECROPOLIS, STAR_TARN, LAST_TIDE -> true;
                default -> false;
            };
        }
        Herb(int tier, Soil soil) { this.tier = tier; this.soil = soil; }
        String biome() { return name().toLowerCase(Locale.ROOT); }
        public BlockState ripe() { return crop.get().defaultBlockState().setValue(Crop.RIPE, true); }
    }

    public static void register() {
        for (var soil : Soil.values()) {
            String id = soil.name().toLowerCase(Locale.ROOT) + "_medicine_bed";
            var bed = BLOCKS.registerSimpleBlock(id, BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).noLootTable());
            soil.block = bed;
            ITEMS.registerSimpleBlockItem(id, bed);
        }
        for (var h : Herb.values()) {
            String id = h.biome() + "_herb";
            h.crop = BLOCKS.register(id, () -> new Crop(BlockBehaviour.Properties.ofFullCopy(Blocks.FERN)
                    .randomTicks().lightLevel(s -> s.getValue(Crop.RIPE) ? 5 : 0)));
            ITEMS.register(id, () -> new BlockItem(h.crop.get(), new Item.Properties()) {
                @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
                    lines.add(RealmRules.minimum(h.tier));
                    lines.add(Component.translatable("biome.dreamrecords." + h.biome()).append(" · ").append(h.soil.block.get().getName()));
                    lines.add(Component.literal(h.liquid() ? "副手空玉瓶，背包备三相丹砂 · " : "副手三相丹砂 · ").append(h.medicine.get().getDescription()));
                    lines.add(Component.literal("异土枯萎 · 成熟空手采收"));
                }
            });
            h.medicine = ITEMS.register(h.biome() + (h.liquid() ? "_draught" : "_pill"), () -> new PillFurnace.Pill(h,h.tier));
        }
        PillFurnace.register();
    }

    public static void display(CreativeModeTab.Output output) {
        for (var soil : Soil.values()) output.accept(soil.block.get());
        for (var h : Herb.values()) {
            output.accept(h.crop.get());
            output.accept(h.medicine.get());
        }
        PillFurnace.display(output);
    }

    private static final Set<Block> ROCKS = Set.of(Blocks.MOSS_BLOCK, Blocks.GRAVEL, Blocks.SNOW_BLOCK,
            Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.CALCITE, Blocks.BASALT, Blocks.POLISHED_BASALT,
            Blocks.TUFF, Blocks.DEEPSLATE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS);

    public static void scatter(WorldGenLevel level, ChunkPos chunk) {
        var random = RandomSource.create(level.getSeed() ^ chunk.toLong() * 341873128712L);
        var pos = new BlockPos.MutableBlockPos();
        // Search exposed cave floors as well as the surface and suspended islands.
        for (int i=0; i<5; i++) {
            int x=chunk.getBlockX(random.nextInt(16)), z=chunk.getBlockZ(random.nextInt(16));
            if (com.example.examplemod.sect.SectSites.nearby(x,z)!=null) continue;
            int top=level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG,x,z);
            boolean open=true;
            for (int y=Math.min(top-1,level.getMaxBuildHeight()-2); y>=level.getMinBuildHeight(); y--) {
                var floor=level.getBlockState(pos.set(x,y,z));
                boolean exposed=open;
                open=floor.isAir();
                if (!exposed || open || !(floor.is(LING_GRASS_BLOCK.get()) || floor.is(LING_SOIL.get())
                        || ROCKS.contains(floor.getBlock()))) continue;
                var above=pos.above();
                if (!level.isEmptyBlock(above)) continue;
                var biome=level.getBiome(above).unwrapKey().orElseThrow().location();
                for (var h : Herb.values()) {
                    if (!biome.getNamespace().equals(MODID) || !biome.getPath().equals(h.biome())) continue;
                    if (random.nextInt(2 + h.tier*h.tier) != 0) break;
                    level.setBlock(pos,h.soil.block.get().defaultBlockState(),2);
                    level.setBlock(above,h.ripe(),2);
                    break;
                }
            }
        }
    }

    public static final class Crop extends BushBlock {
        public static final BooleanProperty RIPE = BooleanProperty.create("ripe");
        private static final MapCodec<Crop> CODEC = simpleCodec(Crop::new);
        Crop(Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(RIPE, false));
        }
        @Override public MapCodec<Crop> codec() { return CODEC; }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(RIPE); }
        @Override protected boolean mayPlaceOn(BlockState floor, BlockGetter level, BlockPos pos) {
            return floor.is(Blocks.FARMLAND) || floor.isFaceSturdy(level, pos, Direction.UP);
        }
        private Herb herb() {
            for (var h : Herb.values()) if (h.crop.get() == this) return h;
            throw new IllegalStateException("Unregistered herb");
        }
        private boolean suited(LevelReader level, BlockPos pos) {
            return level.getBlockState(pos.below()).is(herb().soil.block.get());
        }
        @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
            if (!level.isClientSide && !suited(level,pos)) level.scheduleTick(pos,this,40);
        }
        @Override protected BlockState updateShape(BlockState state, Direction side, BlockState adjacent, LevelAccessor level,
                                                    BlockPos pos, BlockPos neighbor) {
            if (side == Direction.DOWN && !suited(level,pos)) level.scheduleTick(pos,this,40);
            return state;
        }
        @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (!suited(level,pos)) level.setBlockAndUpdate(pos, Blocks.DEAD_BUSH.defaultBlockState().canSurvive(level,pos)
                    ? Blocks.DEAD_BUSH.defaultBlockState() : Blocks.AIR.defaultBlockState());
        }
        @Override protected boolean isRandomlyTicking(BlockState state) { return !state.getValue(RIPE); }
        @Override protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (suited(level,pos) && random.nextInt(2 + herb().tier * 2) == 0)
                level.setBlockAndUpdate(pos,state.setValue(RIPE,true));
        }
        @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!state.getValue(RIPE) || !suited(level,pos) || !player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
            if (!level.isClientSide && level.setBlockAndUpdate(pos,state.setValue(RIPE,false)))
                popResource(level,pos,new ItemStack(this));
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }
}
