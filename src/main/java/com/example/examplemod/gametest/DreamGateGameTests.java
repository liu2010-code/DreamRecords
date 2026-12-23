package com.example.examplemod.gametest;

import com.example.examplemod.DreamGate;
import com.example.examplemod.GoldenBell;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import com.example.examplemod.LaojunyanBlock;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.core.registries.Registries;
import com.example.examplemod.worldgen.dream.DreamChunkGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.example.examplemod.DreamRecords.*;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class DreamGateGameTests {
    @GameTest(templateNamespace = "minecraft", template = "ling_grove")
    public static void dreamTerrainLandmarks(GameTestHelper helper) throws IOException {
        var level = helper.getLevel();
        var generator = dreamStem(level).generator();
        for (long seed : new long[]{1, 7, 61027}) {
            var random = RandomState.create(NoiseGeneratorSettings.dummy(),
                    level.registryAccess().lookupOrThrow(Registries.NOISE), seed);
            var lake = generator.getBaseColumn(1420, -740, level, random);
            helper.assertTrue(lake.getBlock(222).is(Blocks.WATER) && lake.getBlock(200).isSolid(),
                    "Star tarn should hold water over a solid shelf, seed " + seed);
            var vault = generator.getBaseColumn(1450, 160, level, random);
            helper.assertTrue(vault.getBlock(23).is(Blocks.DEEPSLATE_BRICKS) && vault.getBlock(30).isAir(),
                    "Keep the central vault aisle open, seed " + seed);
            var ice = generator.getBaseColumn(-900, -1100, level, random);
            helper.assertTrue(ice.getBlock(146).isAir(), "Ice gallery blocked, seed " + seed);
            var rift = generator.getBaseColumn(2420, 940, level, random);
            helper.assertTrue(rift.getBlock(-64).isAir(), "Rift sealed, seed " + seed);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void dreamNoiseHeightmapsMatchBaseTerrain(GameTestHelper helper) throws IOException {
        var level = helper.getLevel();
        var generator = dreamStem(level).generator();
        var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        var random = RandomState.create(NoiseGeneratorSettings.dummy(), level.registryAccess().lookupOrThrow(Registries.NOISE), 7);
        for (var pos : new ChunkPos[]{new ChunkPos(0, 0), new ChunkPos(88, -47)}) {
            var chunk = new ProtoChunk(pos, UpgradeData.EMPTY, level, biomes, null);
            chunk.setPersistedStatus(ChunkStatus.BIOMES);
            generator.fillFromNoise(Blender.empty(), random, level.structureManager(), chunk).join();
            for (var type : new Heightmap.Types[]{Heightmap.Types.WORLD_SURFACE_WG, Heightmap.Types.OCEAN_FLOOR_WG}) {
                var map = chunk.getOrCreateHeightmapUnprimed(type);
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int worldX = pos.getBlockX(x);
                        int worldZ = pos.getBlockZ(z);
                        int expected = generator.getBaseHeight(worldX, worldZ, type, level, random);
                        helper.assertTrue(map.getFirstAvailable(x, z) == expected,
                                "Unexpected " + type + " height at " + worldX + ", " + worldZ);
                    }
                }
            }
        }
        helper.succeed();
    }

    private static LevelStem dreamStem(ServerLevel level) throws IOException {
        var id = ResourceLocation.fromNamespaceAndPath(MODID, "dimension/citong_dream.json");
        try (var reader = level.getServer().getResourceManager().openAsReader(id)) {
            var ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
            return LevelStem.CODEC.parse(ops, JsonParser.parseReader(reader)).getOrThrow();
        }
    }

    // A dedicated server can exercise the actual transition. The test launcher only creates vanilla dimensions.
    @GameTest(timeoutTicks = 640, templateNamespace = "minecraft", template = "ling_grove")
    public static void axeOpensDreamGate(GameTestHelper helper) throws IOException {
        var source = helper.getLevel();
        var dream = source.getServer().getLevel(DreamGate.DREAM);
        if (dream == null && source.getServer() instanceof GameTestServer) {
            var generator = dreamStem(source).generator();
            helper.assertTrue(generator instanceof DreamChunkGenerator, "Expected dream basin generator");
            helper.assertTrue(generator.getBiomeSource().possibleBiomes().size() == 15, "Expected fifteen dream biomes");
            helper.succeed();
            return;
        }
        helper.assertTrue(dream != null, "Dream dimension missing");
        var root = helper.absolutePos(new BlockPos(7, 8, 7));
        var player = GameTestPlayers.join(helper);
        player.awardStat(net.minecraft.stats.Stats.ITEM_CRAFTED.get(CLOUD_COMPASS.get()));
        var statue = LAOJUNYAN.get().defaultBlockState().setValue(LaojunyanBlock.FACING,Direction.SOUTH);
        source.setBlockAndUpdate(root,statue);
        LAOJUNYAN.get().setPlacedBy(source,root,statue,player,LAOJUNYAN_ITEM.toStack());
        var piece = root.above();
        helper.assertTrue(source.getBlockState(piece).is(LAOJUNYAN.get()), "Expected non-root statue part");
        var hit = new BlockHitResult(Vec3.atCenterOf(piece), Direction.SOUTH, piece, false);
        player.moveTo(piece.getX()+0.5, piece.getY(), piece.getZ()+2.5);
        player.setNoGravity(true);
        var origin = player.getBoundingBox().inflate(3);
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.items.size(); i++) inventory.setItem(i, new ItemStack(Items.BRICK, 11));
        player.setItemInHand(InteractionHand.OFF_HAND, KAITIAN_AXE.toStack());
        strike(player, hit);
        helper.assertTrue(gates(player).isEmpty(), "Offhand axe opened dream gate");
        player.setItemInHand(InteractionHand.MAIN_HAND, QINGLONG_YANYUEDAO.toStack());
        strike(player, hit);
        helper.assertTrue(gates(player).isEmpty(), "Untransformed blade opened gate");
        player.setItemInHand(InteractionHand.MAIN_HAND, KAITIAN_AXE.toStack());
        player.gameMode.useItemOn(player, source, player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(GoldenBell.active(player) && gates(player).isEmpty(), "Right click on statue must only raise the shield");
        player.gameMode.useItemOn(player, source, player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
        strike(player, hit);
        helper.assertTrue(!GoldenBell.active(player) && gates(player).size() == 1, "Left click must only open a gate");
        strike(player, hit);
        helper.assertTrue(LAOJUNYAN_ITEM.toStack().getMaxStackSize() == 1, "Statues must not stack");
        var exits = new Vec3[2];
        var returnStatue = new BlockPos[1];
        helper.startSequence().thenIdle(20).thenExecute(() -> {
            helper.assertTrue(player.level() == source && gates(player).size() == 1, "Waiting should leave one open gate");
        }).thenIdle(200).thenExecute(() -> {
            helper.assertTrue(player.level() == source && gates(player).isEmpty() && inventory.countItem(LAOJUNYAN_ITEM.get()) == 0, "Unused gate did not expire");
            helper.assertTrue(source.getBlockState(root).is(LAOJUNYAN.get()), "Expiration consumed statue");
            strike(player, hit);
        }).thenIdle(20).thenExecute(() -> {
            exits[0] = gates(player).getFirst().position();
            player.setPos(exits[0]);
        }).thenWaitUntil(() -> helper.assertTrue(player.level() == dream, "Waiting for travel to the dream")).thenExecute(() -> {
            helper.assertTrue(player.getMainHandItem().is(KAITIAN_AXE.get()), "Transfer failed or lost equipped axe");
            helper.assertTrue(inventory.countItem(LAOJUNYAN_ITEM.get()) == 1 && inventory.countItem(Items.BRICK) == 34*11, "Incorrect reward or ejection");
            for (int[] offset : LaojunyanBlock.layout(Direction.SOUTH)) {
                helper.assertTrue(!source.getBlockState(root.offset(offset[0],offset[1],offset[2])).is(LAOJUNYAN.get()), "Original statue or orphan part survived passage");
            }
            var drops = source.getEntitiesOfClass(ItemEntity.class, origin, item -> item.getItem().is(Items.BRICK));
            helper.assertTrue(drops.size() == 1 && drops.getFirst().getItem().getCount() == 11, "Expected full ejected stack at departure");
            var floor = player.blockPosition().below();
            helper.assertTrue(dream.getBlockState(floor).isFaceSturdy(dream, floor, Direction.UP) && dream.isEmptyBlock(floor.above()), "Unsafe arrival");
            var base = floor.offset(12, 5, 0);
            returnStatue[0] = base.above();
            prepareStatueFootprint(dream, returnStatue[0]);
            player.moveTo(base.getX()+.5,base.getY()+1,base.getZ()+3.5, 180, 0);
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            int rewardSlot = inventory.findSlotMatchingItem(LAOJUNYAN_ITEM.toStack());
            player.setItemInHand(InteractionHand.OFF_HAND, inventory.removeItemNoUpdate(rewardSlot));
            var groundHit = new BlockHitResult(Vec3.atBottomCenterOf(base.above()), Direction.UP, base, false);
            helper.assertTrue(use(player, InteractionHand.OFF_HAND, groundHit) && dream.getBlockState(base.above()).is(LAOJUNYAN.get()), "Reward statue could not be placed");
            var statueHit = new BlockHitResult(Vec3.atCenterOf(base.above()).add(0,0,.5), Direction.SOUTH, base.above(), false);
            strike(player, statueHit);
        }).thenIdle(20).thenExecute(() -> {
            exits[1] = gates(player).getFirst().position();
            player.setPos(exits[1]);
        }).thenWaitUntil(() -> helper.assertTrue(player.level() == source, "Waiting for return travel")).thenExecute(() -> {
            helper.assertTrue(player.position().distanceTo(exits[0]) < .01, "Expected Overworld exit " + exits[0] + ", got " + player.level().dimension().location() + " " + player.position());
            helper.assertTrue(dream.isEmptyBlock(returnStatue[0]) && inventory.countItem(LAOJUNYAN_ITEM.get()) == 1, "Return trip must carry the placed statue back");
            prepareStatueFootprint(source, root);
            player.moveTo(root.getX()+.5,root.getY(),root.getZ()+3.5,180,0);
            player.setItemInHand(InteractionHand.OFF_HAND, inventory.removeItemNoUpdate(inventory.findSlotMatchingItem(LAOJUNYAN_ITEM.toStack())));
            var floorHit = new BlockHitResult(Vec3.atBottomCenterOf(root),Direction.UP,root.below(),false);
            helper.assertTrue(use(player,InteractionHand.OFF_HAND,floorHit), "Could not place the returned statue");
            strike(player, new BlockHitResult(Vec3.atCenterOf(root),Direction.SOUTH,root,false));
        }).thenIdle(20).thenExecute(() -> player.setPos(gates(player).getFirst().position())).thenWaitUntil(() -> helper.assertTrue(player.level() == dream, "Waiting for re-entry")).thenExecute(() -> {
            helper.assertTrue(player.level() == dream && player.position().distanceTo(exits[1]) < .01, "Dream exit location was lost");
            helper.assertTrue(source.isEmptyBlock(root) && inventory.countItem(LAOJUNYAN_ITEM.get()) == 1, "Statue was duplicated on re-entry");
            LOGGER.info("Dream gate timeout, placement and both saved return positions verified");
            source.getServer().getPlayerList().remove(player);
        }).thenSucceed();
    }

    private static void prepareStatueFootprint(ServerLevel level, BlockPos root) {
        // The player looks north, so the south-facing statue extends back from the root.
        level.setBlockAndUpdate(root.below(), Blocks.STONE.defaultBlockState());
        for (int[] offset : LaojunyanBlock.layout(Direction.SOUTH)) {
            level.setBlockAndUpdate(root.offset(offset[0], offset[1], offset[2]), Blocks.AIR.defaultBlockState());
        }
    }

    private static java.util.List<DreamGate> gates(ServerPlayer player) {
        return player.serverLevel().getEntitiesOfClass(DreamGate.class, player.getBoundingBox().inflate(6));
    }

    private static void strike(ServerPlayer player, BlockHitResult hit) {
        player.gameMode.handleBlockBreakAction(hit.getBlockPos(), ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK,
                hit.getDirection(), player.level().getMaxBuildHeight(), 0);
    }

    private static boolean use(ServerPlayer player, InteractionHand hand, BlockHitResult hit) {
        return player.getItemInHand(hand).useOn(new UseOnContext(player, hand, hit)).consumesAction();
    }
}
