package com.example.examplemod.worldgen.dream;

import com.example.examplemod.exploration.Sanctuary;
import com.example.examplemod.quest.VoyageSites;
import com.example.examplemod.sect.SectSites;
import com.example.examplemod.technique.Techniques;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;

/** A single-chunk ritual court. Survey the entire footprint before making any edits. */
final class DaoRuins {
    static void decorate(WorldGenLevel world, ChunkPos chunk) {
        var rng = RandomSource.create(world.getSeed() ^ (chunk.toLong() * 0x9E3779B97F4A7C15L));
        if (rng.nextInt(48) != 0) return;
        int x = chunk.getMiddleBlockX(), z = chunk.getMiddleBlockZ();
        if (SectSites.nearby(x,z) != null || Sanctuary.nearby(x,z,40) != null
                || Math.abs(x) < 48 && Math.abs(z) < 48) return;
        int top = Integer.MIN_VALUE, bottom = Integer.MAX_VALUE;
        int[][] ground = new int[13][13];
        for (int i = -6; i <= 6; i++) for (int j = -6; j <= 6; j++) {
            if (VoyageSites.reserved(x+i,z+j) || SectSites.nearby(x+i,z+j) != null) return;
            int y = world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x+i, z+j) - 1;
            var pos = new BlockPos(x+i,y,z+j);
            if (y < world.getMinBuildHeight()+2 || y+7 >= world.getMaxBuildHeight()
                    || !world.getBlockState(pos).isFaceSturdy(world,pos,Direction.UP)
                    || !world.getFluidState(pos).isEmpty() || world.getBlockEntity(pos) != null) return;
            for (int h = 1; h <= 7; h++)
                if (!world.getBlockState(pos.above(h)).canBeReplaced()) return;
            ground[i+6][j+6] = y;
            top = Math.max(y,top);
            bottom = Math.min(y,bottom);
            if (top - bottom > 2) return;
        }
        var center = new BlockPos(x,top,z);
        var site = world.getBiome(center).unwrapKey().map(k -> Sanctuary.ofBiome(k.location().getPath())).orElse(null);
        if (site == null) return;
        build(world, center, site, ground, rng);
    }

    static void build(WorldGenLevel world, BlockPos center, Sanctuary site, int[][] ground, RandomSource rng) {
        int top = center.getY();
        boolean dark = site.ordinal() >= Sanctuary.RUINS.ordinal();
        var stone = dark ? Blocks.DEEPSLATE_BRICKS : Blocks.STONE_BRICKS;
        var trim = dark ? Blocks.POLISHED_BLACKSTONE : Blocks.POLISHED_ANDESITE;
        var column = dark ? Blocks.POLISHED_BASALT : Blocks.STRIPPED_SPRUCE_LOG;
        boolean gate = rng.nextBoolean();
        for (int i = -5; i <= 5; i++) for (int j = -5; j <= 5; j++) {
            int a = Math.abs(i), b = Math.abs(j);
            if (a+b > 8) continue;
            var pos = center.offset(i,0,j);
            for (int y = ground[i+6][j+6]; y < top; y++)
                world.setBlock(pos.atY(y), stone.defaultBlockState(), 2);
            var tile = a+b == 0 ? Blocks.CHISELED_STONE_BRICKS : a+b == 3 || Math.max(a,b) == 5
                    ? trim : rng.nextInt(6) == 0 ? (dark ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.MOSSY_STONE_BRICKS) : stone;
            world.setBlock(pos,tile.defaultBlockState(),2);
            world.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),2);
        }
        // Three-wide south approach, with a landing at the edge of the court.
        for (int i = -1; i <= 1; i++) {
            int y = ground[i+6][12];
            if (top - y == 2) world.setBlock(center.offset(i,-1,6),
                    Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH),2);
        }
        for (int side : new int[]{-1,1}) {
            for (int j : new int[]{-3,0,3}) {
                var foot = center.offset(side*4,0,j);
                int height = j == -3 && gate ? 4 : 1 + rng.nextInt(3);
                world.setBlock(foot.above(),trim.defaultBlockState(),2);
                for (int h = 2; h <= height; h++) world.setBlock(foot.above(h),column.defaultBlockState(),2);
                if (j == 3) world.setBlock(foot.above(height+1),Blocks.LANTERN.defaultBlockState(),2);
            }
            world.setBlock(center.offset(side*2,1,-3), Blocks.CHISELED_STONE_BRICKS.defaultBlockState(),2);
            world.setBlock(center.offset(side*2,2,-3), Blocks.SOUL_LANTERN.defaultBlockState(),2);
        }
        if (gate) for (int i = -5; i <= 5; i++) {
            world.setBlock(center.offset(i,5,-3),trim.defaultBlockState(),2);
            world.setBlock(center.offset(i,6,-3),Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState(),2);
        }
        var cache = center.offset(0,1,-3);
        world.setBlock(cache,Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH),2);
        if (world.getBlockEntity(cache) instanceof ChestBlockEntity chest) {
            chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,Techniques.id("chests/expeditions/"+site.id)),rng.nextLong());
            chest.setChanged();
        }
    }
}
