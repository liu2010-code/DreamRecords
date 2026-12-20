package com.example.examplemod.worldgen;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.heritage.Landmark;
import com.example.examplemod.heritage.Precinct;
import java.io.IOException;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.*;

final class CaoanPiece extends StructurePiece implements Precinct {
    @Override public Landmark landmark() { return Landmark.CAOAN; }
    @Override public BlockPos blueprintOrigin() { return new BlockPos(boundingBox.minX() + scale().length(BORDER), grade, boundingBox.minZ() + scale().length(BORDER)); }
    @Override public boolean originalSize() { return scale() == SiteScale.ORIGINAL; }

    private static final SiteScale COMPACT = SiteScale.CAOAN;
    // Saved pre-resize starts carry the original bounding box and use the original tiles.
    private SiteScale scale() { return boundingBox.getXSpan() == 228 ? SiteScale.ORIGINAL : COMPACT; }

    private static final int WIDTH = 156, DEPTH = 132, BORDER = 36;
    private static final byte[] PROFILE = loadProfile("caoan-ground.bin", WIDTH, DEPTH);
    private static final byte[] COMPACT_PROFILE = loadProfile("caoan-compact-ground.bin", COMPACT.length(WIDTH), COMPACT.length(DEPTH));
    private final int grade;

    private static byte[] loadProfile(String file, int width, int depth) {
        try (var stream = Objects.requireNonNull(CaoanPiece.class.getResourceAsStream(file))) {
            var data = stream.readAllBytes();
            if (data.length != width * depth * 2) throw new IOException("Invalid Caoan height profile");
            return data;
        } catch (IOException e) { throw new ExceptionInInitializerError(e); }
    }

    CaoanPiece(int x, int y, int z, LevelHeightAccessor heights) {
        super(CaoanStructure.piece.get(), 0, new BoundingBox(x-COMPACT.length(BORDER), heights.getMinBuildHeight(), z-COMPACT.length(BORDER),
                x+COMPACT.length(WIDTH)+COMPACT.length(BORDER)-1, heights.getMaxBuildHeight()-1, z+COMPACT.length(DEPTH)+COMPACT.length(BORDER)-1));
        grade = y;
    }
    CaoanPiece(CompoundTag tag) { super(CaoanStructure.piece.get(), tag); grade = tag.getInt("Grade"); }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c, CompoundTag tag) { tag.putInt("Grade", grade); }

    @Override public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
                                     BoundingBox clip, ChunkPos chunk, BlockPos pivot) {
        int ox = boundingBox.minX()+scale().length(BORDER), oz = boundingBox.minZ()+scale().length(BORDER);
        for (int z = Math.max(clip.minZ(), boundingBox.minZ()); z <= Math.min(clip.maxZ(), boundingBox.maxZ()); z++) {
            for (int x = Math.max(clip.minX(), boundingBox.minX()); x <= Math.min(clip.maxX(), boundingBox.maxX()); x++) {
                landscape(level, x, z, x-ox, z-oz);
            }
        }
        int u = chunk.getMinBlockX()-ox, v = chunk.getMinBlockZ()-oz;
        if (u < 0 || v < 0 || u >= scale().length(WIDTH) || v >= scale().length(DEPTH)) return;
        var id = ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, scale().tiles("caoan")+(u/32)+"_"+(v/32));
        var template = level.getLevel().getStructureManager().get(id).orElseThrow();
        var origin = new BlockPos(ox+u/32*32, grade, oz+v/32*32);
        template.placeInWorld(level, origin, origin, new StructurePlaceSettings().setBoundingBox(clip).setKnownShape(true)
                .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING), random, 2);
    }

    private void landscape(WorldGenLevel level, int x, int z, int u, int v) {
        int width = scale().length(WIDTH), depth = scale().length(DEPTH);
        byte[] profile = scale() == COMPACT ? COMPACT_PROFILE : PROFILE;
        int ex = Mth.clamp(u, 0, width-1), ez = Mth.clamp(v, 0, depth-1), index = ez*width+ex;
        boolean inside = ex == u && ez == v;
        double t = Math.hypot(u-ex, v-ez) * BORDER / scale().length(BORDER) / (31 + 2*Math.sin(x*.09) + 2*Math.cos(z*.08));
        if (t >= 1) return;
        var p = new BlockPos.MutableBlockPos();
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z)-1, ground = top;
        while (ground > level.getMinBuildHeight()) {
            var s = level.getBlockState(p.set(x,ground,z));
            if (s.blocksMotion() && !s.is(BlockTags.LOGS) && !s.is(BlockTags.LEAVES) && !s.is(Blocks.POWDER_SNOW)) break;
            ground--;
        }
        int edge = grade + profile[width*depth+index];
        int target = inside ? grade + profile[index] : (int)Math.round(Mth.lerp(t*t*(3-2*t), edge, ground));
        if (!inside && target == ground) return;
        var cap = level.getBlockState(p.set(x,ground,z));
        for (int y = top; y > target; y--) level.setBlock(p.set(x,y,z), Blocks.AIR.defaultBlockState(), 2);
        int fillTo = inside ? grade-1 : target;
        for (int y = ground+1; y <= fillTo; y++) level.setBlock(p.set(x,y,z), Blocks.STONE.defaultBlockState(), 2);
        if (!inside) level.setBlock(p.set(x,target,z), cap, 2);
    }
    @Override public boolean containsCompassVisitor(BlockPos p) {
        int border = scale().length(BORDER), width = scale().length(WIDTH), depth = scale().length(DEPTH);
        int u = p.getX() - boundingBox.minX() - border, v = p.getZ() - boundingBox.minZ() - border;
        if (u < 0 || v < 0 || u >= width || v >= depth) return false;
        int surface = grade + (scale() == COMPACT ? COMPACT_PROFILE : PROFILE)[v * width + u];
        return p.getY() >= surface && p.getY() <= surface + 3;
    }
}
