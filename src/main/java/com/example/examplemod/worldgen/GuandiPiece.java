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
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.*;

final class GuandiPiece extends StructurePiece implements Precinct {
    @Override public Landmark landmark() { return Landmark.GUANDI; }
    @Override public BlockPos blueprintOrigin() { return new BlockPos(boundingBox.minX(), grade, boundingBox.minZ()); }
    @Override public boolean originalSize() { return scale() == SiteScale.ORIGINAL; }

    private static final SiteScale COMPACT = SiteScale.GUANDI;
    // Saved pre-resize starts carry the original bounding box and use the original tiles.
    private SiteScale scale() { return boundingBox.getXSpan() == 272 ? SiteScale.ORIGINAL : COMPACT; }

    private static final int SIZE = 272;
    private static final byte[] COMPACT_GROUND = loadGround("guandi-compact-ground.bin", COMPACT.length(SIZE));
    private static final byte[] GROUND = loadGround("guandi-ground.bin", SIZE);
    private final int grade;

    private static byte[] loadGround(String file, int width) {
        try (var in = Objects.requireNonNull(GuandiPiece.class.getResourceAsStream(file))) {
            byte[] data = in.readAllBytes();
            if (data.length != width * width) throw new IOException("Invalid Guandi ground mask");
            return data;
        } catch (IOException e) { throw new ExceptionInInitializerError(e); }
    }

    GuandiPiece(int x, int y, int z, LevelHeightAccessor heights) {
        super(GuandiStructure.piece.get(), 0, new BoundingBox(x, heights.getMinBuildHeight(), z,
                x + COMPACT.length(SIZE) - 1, heights.getMaxBuildHeight() - 1, z + COMPACT.length(SIZE) - 1));
        grade = y;
    }
    GuandiPiece(CompoundTag tag) { super(GuandiStructure.piece.get(), tag); grade = tag.getInt("Grade"); }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c, CompoundTag tag) { tag.putInt("Grade", grade); }

    @Override public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
                                     BoundingBox clip, ChunkPos chunk, BlockPos pivot) {
        int ox = boundingBox.minX(), oz = boundingBox.minZ();
        int minX = Math.max(clip.minX(), ox), minZ = Math.max(clip.minZ(), oz);
        int maxX = Math.min(clip.maxX(), boundingBox.maxX()), maxZ = Math.min(clip.maxZ(), boundingBox.maxZ());
        boolean[] safe = new boolean[256];
        // Inspect before mutating. Unknown blocks and block entities are never bulldozed.
        // This also protects existing builds at the edge of older, already explored chunks.
        for (int z = minZ; z <= maxZ; z++) for (int x = minX; x <= maxX; x++) {
            safe[(z & 15) * 16 + (x & 15)] = landscape(level, x, z, x - ox, z - oz);
        }
        int tx = Math.floorDiv(chunk.getMinBlockX() - ox, 32), tz = Math.floorDiv(chunk.getMinBlockZ() - oz, 32);
        var id = ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, scale().tiles("guandi") + tx + "_" + tz);
        var template = level.getLevel().getStructureManager().get(id).orElseThrow(() -> new IllegalStateException("Missing " + id));
        var origin = new BlockPos(ox + tx * 32, grade, oz + tz * 32);
        var settings = new StructurePlaceSettings().setBoundingBox(clip).setKnownShape(true)
                .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING).addProcessor(new StructureProcessor() {
                    @Override public StructureTemplate.StructureBlockInfo process(LevelReader world, BlockPos offset, BlockPos pivot,
                            StructureTemplate.StructureBlockInfo raw, StructureTemplate.StructureBlockInfo placed,
                            StructurePlaceSettings placement, StructureTemplate source) {
                        var p = placed.pos();
                        if (!clip.isInside(p) || !safe[(p.getZ() & 15) * 16 + (p.getX() & 15)]) return null;
                        return placed;
                    }
                    @Override protected StructureProcessorType<?> getType() { return StructureProcessorType.NOP; }
                });
        template.placeInWorld(level, origin, origin, settings, random, 2);
        addLighting(level, clip, ox, oz, safe);
    }

    private static boolean natural(BlockState s) {
        return s.isAir() || s.canBeReplaced() || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.DIRT)
                || s.is(BlockTags.FLOWERS) || s.is(BlockTags.SAPLINGS) || s.is(Blocks.WATER)
                || s.is(Blocks.BROWN_MUSHROOM) || s.is(Blocks.RED_MUSHROOM) || s.is(Blocks.DEAD_BUSH)
                || s.is(BlockTags.OVERWORLD_CARVER_REPLACEABLES)
                || s.is(BlockTags.COAL_ORES) || s.is(BlockTags.IRON_ORES) || s.is(BlockTags.COPPER_ORES)
                || s.is(BlockTags.GOLD_ORES) || s.is(BlockTags.REDSTONE_ORES) || s.is(BlockTags.LAPIS_ORES)
                || s.is(BlockTags.DIAMOND_ORES) || s.is(BlockTags.EMERALD_ORES)
                || s.is(BlockTags.SAND) || s.is(BlockTags.LOGS) || s.is(BlockTags.LEAVES)
                || s.is(Blocks.GRAVEL) || s.is(Blocks.CLAY) || s.is(Blocks.SNOW_BLOCK)
                || s.is(Blocks.ICE) || s.is(Blocks.PACKED_ICE) || s.is(Blocks.BLUE_ICE)
                || s.is(Blocks.SANDSTONE) || s.is(Blocks.RED_SANDSTONE);
    }

    private boolean landscape(WorldGenLevel level, int x, int z, int u, int v) {
        var p = new BlockPos.MutableBlockPos();
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, ground = top;
        while (ground > level.getMinBuildHeight()) {
            var s = level.getBlockState(p.set(x, ground, z));
            if (s.blocksMotion() && !s.is(BlockTags.LOGS) && !s.is(BlockTags.LEAVES) && !s.is(Blocks.POWDER_SNOW)) break;
            ground--;
        }
        // Carve a generous vaulted chamber but retain the mountain above its ceiling.
        int width = boundingBox.getXSpan();
        int ceiling = grade + scale().length(80) + (int)Math.round(scale().length(8)
                * Math.sin(Math.PI * u / (width-1)) * Math.sin(Math.PI * v / (width-1)));
        // The front approach opens to daylight; its datum is sampled from this entrance.
        if (v >= scale().cell(248) && u >= scale().cell(101) && u <= scale().cell(133)) ceiling = Math.max(ceiling, top);
        for (int y = Math.max(level.getMinBuildHeight(), Math.min(ground, grade) - 3); y <= ceiling; y++) {
            var s = level.getBlockState(p.set(x, y, z));
            if (s.hasBlockEntity() || !natural(s)) return false;
        }
        boolean paved = (scale() == COMPACT ? COMPACT_GROUND : GROUND)[v * width + u] != 0;
        int edge = Math.min(Math.min(u, width - 1 - u), Math.min(v, width - 1 - v));
        double t = Math.min(1, (double)edge / scale().length(8));
        int target = paved ? grade : (int)Math.round(ground + (grade - ground) * t * t * (3 - 2 * t));
        var cap = level.getBlockState(p.set(x, ground, z));
        if (!cap.is(BlockTags.DIRT) && !cap.is(BlockTags.SAND) && !cap.is(Blocks.SNOW_BLOCK)) cap = Blocks.GRASS_BLOCK.defaultBlockState();
        for (int y = Math.min(top, ceiling); y > target; y--) level.setBlock(p.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
        // Solid shallow foundation, with soil over stone instead of a floating template.
        for (int y = Math.max(level.getMinBuildHeight(), Math.min(ground, target) - 3); y < target; y++) {
            level.setBlock(p.set(x, y, z), (y < target - 2 ? Blocks.STONE : Blocks.DIRT).defaultBlockState(), 2);
        }
        level.setBlock(p.set(x, target, z), cap, 2);
        return true;
    }

    private void addLighting(WorldGenLevel level, BoundingBox clip, int ox, int oz, boolean[] safe) {
        var torch = Blocks.TORCH.defaultBlockState();
        var p = new BlockPos.MutableBlockPos();
        for (int z = Math.max(clip.minZ(), oz); z <= Math.min(clip.maxZ(), boundingBox.maxZ()); z++) {
            for (int x = Math.max(clip.minX(), ox); x <= Math.min(clip.maxX(), boundingBox.maxX()); x++) {
                if (Math.floorMod(x - ox, 6) != 3 || Math.floorMod(z - oz, 6) != 3
                        || !safe[(z & 15) * 16 + (x & 15)]) continue;
                for (int y = grade + 1; y <= grade + scale().length(73); y++) {
                    p.set(x, y, z);
                    if (!level.getBlockState(p).isAir() || !level.getBlockState(p.above()).isAir()
                            || !torch.canSurvive(level, p)) continue;
                    boolean indoors = y <= grade + scale().length(5);
                    for (int dy = 2; !indoors && dy <= scale().length(16); dy++) {
                        var above = level.getBlockState(p.above(dy));
                        if (above.blocksMotion() && !above.is(BlockTags.LEAVES)) indoors = true;
                    }
                    if (indoors) level.setBlock(p, torch, 2);
                }
            }
        }
    }
    @Override public boolean containsCompassVisitor(BlockPos p) {
        int u = p.getX() - boundingBox.minX(), v = p.getZ() - boundingBox.minZ();
        int width = boundingBox.getXSpan();
        return boundingBox.isInside(p) && p.getY() > grade && p.getY() <= grade + scale().length(9)
                && (scale() == COMPACT ? COMPACT_GROUND : GROUND)[v * width + u] != 0;
    }
}
