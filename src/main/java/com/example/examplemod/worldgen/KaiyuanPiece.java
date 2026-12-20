package com.example.examplemod.worldgen;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.heritage.Landmark;
import com.example.examplemod.heritage.Precinct;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

final class KaiyuanPiece extends StructurePiece implements Precinct {
    @Override public Landmark landmark() { return Landmark.KAIYUAN; }
    @Override public BlockPos blueprintOrigin() { return new BlockPos(boundingBox.minX(), boundingBox.minY(), boundingBox.minZ()); }
    @Override public boolean originalSize() { return scale() == SiteScale.ORIGINAL; }

    private static final SiteScale COMPACT = SiteScale.KAIYUAN;
    // Saved pre-resize starts carry the original bounding box and use the original tiles.
    private SiteScale scale() { return boundingBox.getXSpan() == 272 ? SiteScale.ORIGINAL : COMPACT; }

    // The reference search covers the start chunk plus eight chunks on either side.
    KaiyuanPiece(int x, int grade, int z) {
        super(KaiyuanStructure.PIECE.get(), 0, new BoundingBox(x, grade, z, x + COMPACT.length(272) - 1, grade + COMPACT.length(75), z + COMPACT.length(256) - 1));
    }

    KaiyuanPiece(CompoundTag tag) { super(KaiyuanStructure.PIECE.get(), tag); }

    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        // The saved bounding box contains both origin and construction grade.
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
                            BoundingBox clip, ChunkPos chunk, BlockPos pivot) {
        int ox = boundingBox.minX(), oz = boundingBox.minZ(), grade = boundingBox.minY();
        for (int z = Math.max(clip.minZ(), oz); z <= Math.min(clip.maxZ(), boundingBox.maxZ()); z++) {
            for (int x = Math.max(clip.minX(), ox); x <= Math.min(clip.maxX(), boundingBox.maxX()); x++) {
                landscape(level, x, z, scale().sourceCell(x - ox), scale().sourceCell(z - oz), grade);
            }
        }
        // 32-block tiles and the origin are chunk-aligned. No mutable placement settings are shared.
        int tx = (chunk.getMinBlockX() - ox) / 32, tz = (chunk.getMinBlockZ() - oz) / 32;
        var id = ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, scale().tiles("kaiyuan") + tx + "_" + tz);
        var template = level.getLevel().getStructureManager().get(id).orElseThrow(() -> new IllegalStateException("Missing " + id));
        var origin = new BlockPos(ox + tx * 32, grade, oz + tz * 32);
        var settings = new StructurePlaceSettings().setBoundingBox(clip).setKnownShape(true)
                .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
        template.placeInWorld(level, origin, origin, settings, random, 2);
    }

    private static void landscape(WorldGenLevel level, int x, int z, int u, int v, int grade) {
        int dx = Math.max(0, Math.max(8 - u, u - 263));
        int dz = Math.max(0, Math.max(8 - v, v - 230));
        boolean inside = dx == 0 && dz == 0;
        int along = v - 230;
        double pathAxis = 136 + 2.4 * Math.sin(along * 0.12);
        boolean approach = along > 0 && along < 25 && Math.abs(u - pathAxis) <= 6 - along / 7;
        double reach = 7 + Math.sin(x * .11) + Math.cos(z * .15);
        double weight = 1 - Math.min(1, Math.hypot(dx, dz) / reach);
        if (approach) weight = Math.max(weight, 1 - along / 24.0);
        if (weight <= 0 && !approach) return;
        gradeColumn(level, x, z, grade, weight, inside, approach, along);
    }

    static void gradeColumn(WorldGenLevel level, int x, int z, int grade, double weight,
                            boolean inside, boolean approach, int along) {
        var pos = new BlockPos.MutableBlockPos();
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
        int ground = top;
        while (ground > level.getMinBuildHeight()) {
            var state = level.getBlockState(pos.set(x, ground, z));
            if (state.blocksMotion() && !state.is(BlockTags.LOGS) && !state.is(BlockTags.LEAVES)
                    && !state.is(Blocks.MUSHROOM_STEM) && !state.is(Blocks.RED_MUSHROOM_BLOCK) && !state.is(Blocks.BROWN_MUSHROOM_BLOCK)) break;
            ground--;
        }
        int surface = Mth.floor(Mth.lerp(weight, ground, grade) + 0.5);
        if (!inside && !approach && ground == surface) return;
        for (int y = top; y > surface; y--) level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
        // Fill all open cuts to their actual bed, with soil over stone including under the pond.
        for (int y = Math.min(ground + 1, surface - 1); y < surface; y++) {
            level.setBlock(pos.set(x, y, z), (y < surface - 3 ? Blocks.STONE : Blocks.DIRT).defaultBlockState(), 2);
        }
        BlockState cap = Blocks.GRASS_BLOCK.defaultBlockState();
        if (approach) {
            long fleck = Math.floorMod(Mth.getSeed(x, grade, z), 9);
            cap = (along < 5 ? Blocks.ANDESITE : fleck < 2 ? Blocks.GRAVEL : Blocks.DIRT_PATH).defaultBlockState();
        }
        level.setBlock(pos.set(x, surface, z), cap, 2);
    }
    @Override public boolean containsCompassVisitor(BlockPos p) {
        int u = scale().sourceCell(p.getX() - boundingBox.minX()), v = scale().sourceCell(p.getZ() - boundingBox.minZ());
        int height = p.getY() - boundingBox.minY();
        return u >= 8 && u <= 263 && v >= 8 && v <= 230 && height >= 1 && height <= scale().length(10);
    }
}
