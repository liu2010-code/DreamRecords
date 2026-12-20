package com.example.examplemod.worldgen;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.heritage.Landmark;
import com.example.examplemod.heritage.Precinct;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

final class QingjingPiece extends StructurePiece implements Precinct {
    @Override public Landmark landmark() { return Landmark.QINGJING; }
    @Override public BlockPos blueprintOrigin() { return new BlockPos(boundingBox.minX(), boundingBox.minY(), boundingBox.minZ()); }
    @Override public boolean originalSize() { return scale() == SiteScale.ORIGINAL; }

    private static final SiteScale COMPACT = SiteScale.QINGJING;
    // Saved pre-resize starts carry the original bounding box and use the original tiles.
    private SiteScale scale() { return boundingBox.getXSpan() == 256 ? SiteScale.ORIGINAL : COMPACT; }

    // The reference search covers the start chunk plus eight chunks on either side.
    private final int pathEnd;

    QingjingPiece(int x, int grade, int z, int pathEnd) {
        super(QingjingStructure.piece.get(), 0, new BoundingBox(x, grade, z, x + COMPACT.length(256) - 1, grade + COMPACT.length(51), z + COMPACT.length(160) - 1));
        this.pathEnd = pathEnd;
    }

    QingjingPiece(CompoundTag tag) { super(QingjingStructure.piece.get(), tag); pathEnd = tag.contains("PathEnd") ? tag.getInt("PathEnd") : boundingBox.minY(); }

    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("PathEnd", pathEnd);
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
        var id = ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, scale().tiles("qingjing") + tx + "_" + tz);
        var template = level.getLevel().getStructureManager().get(id).orElseThrow(() -> new IllegalStateException("Missing " + id));
        var origin = new BlockPos(ox + tx * 32, grade, oz + tz * 32);
        var settings = new StructurePlaceSettings().setBoundingBox(clip).setKnownShape(true)
                .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
        template.placeInWorld(level, origin, origin, settings, random, 2);
    }

    private void landscape(WorldGenLevel level, int x, int z, int u, int v, int grade) {
        int dx = Math.max(0, Math.max(16 - u, u - 239));
        int dz = Math.max(0, Math.max(16 - v, v - 136));
        int along = v - 136;
        double axis = 104 + 2 * Math.sin(along / 9.0);
        boolean approach = along > 0 && along < 23 && Math.abs(u - axis) <= 6 - along / 5;
        double reach = 13 + Math.sin(x * .11) + Math.cos(z * .15);
        double weight = 1 - Math.min(1, Math.hypot(dx, dz) / reach);
        if (approach) weight = Math.max(weight, 1 - along / 23.0);
        if (approach) {
            int road = grade + (int) Math.round((pathEnd - grade) * along / 23.0);
            KaiyuanPiece.gradeColumn(level, x, z, road, 1, false, true, along);
        } else if (weight > 0) KaiyuanPiece.gradeColumn(level, x, z, grade, weight, dx == 0 && dz == 0, approach, along);
    }
    @Override public boolean containsCompassVisitor(BlockPos p) {
        int u = scale().sourceCell(p.getX() - boundingBox.minX()), v = scale().sourceCell(p.getZ() - boundingBox.minZ());
        int height = p.getY() - boundingBox.minY();
        return u >= 16 && u <= 239 && v >= 16 && v <= 136 && height >= 1 && height <= scale().length(10);
    }
}
