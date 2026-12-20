package com.example.examplemod.worldgen.dream;

import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.neoforged.bus.api.IEventBus;

import static com.example.examplemod.DreamRecords.BLOCKS;

/** Only natural cores carry a grade. No block items, ticking entities or global position index. */
public final class SpiritVein {
    public enum Element implements StringRepresentable {
        NEUTRAL, WOOD, COLD, FIRE, LIGHTNING, STELLAR, CHAOS;
        public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
    }

    public enum Grade implements StringRepresentable {
        COMMON, MEDIUM, LARGE, SUPREME;
        public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
    }

    public static final EnumProperty<Element> ELEMENT = EnumProperty.create("element", Element.class);
    public static final EnumProperty<Grade> GRADE = EnumProperty.create("grade", Grade.class);
    public static final Supplier<Block> CORE = BLOCKS.register("spirit_vein_core", Core::new);
    public static final Supplier<Block> TRACE = BLOCKS.register("spirit_vein_trace", Trace::new);

    static void register(IEventBus bus) { SpiritVeinSettings.register(bus); }

    private static class Trace extends Block {
        Trace() { super(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).noLootTable()); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> states) {
            states.add(ELEMENT);
        }
    }

    private static final class Core extends Trace {
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> states) {
            super.createBlockStateDefinition(states);
            states.add(GRADE);
        }
    }

    public record Node(BlockPos center, Grade grade, Element element, int radius) {
        public boolean contains(BlockPos pos) { return center.distSqr(pos) <= (double)radius * radius; }
    }

    public static Node readCore(RegistryAccess registries, BlockPos pos, BlockState state) {
        if (!state.is(CORE.get())) throw new IllegalArgumentException("Expected a natural spirit vein core");
        Grade grade = state.getValue(GRADE);
        int radius = SpiritVeinSettings.get(registries).tiers().get(grade.ordinal()).radius();
        return new Node(pos.immutable(), grade, state.getValue(ELEMENT), radius);
    }
}
