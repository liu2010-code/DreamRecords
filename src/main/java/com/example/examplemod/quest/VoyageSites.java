package com.example.examplemod.quest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Shared, stationary scenery generated once with each new chunk. Choices never edit this scenery. */
public final class VoyageSites {
    private final WorldGenLevel level;
    private final ChunkPos chunk;

    private VoyageSites(WorldGenLevel level, ChunkPos chunk) { this.level = level; this.chunk = chunk; }
    /** Footprints of the quay, tidal crossing, underground warehouse and survey platforms. */
    public static boolean reserved(int x, int z) {
        if (x >= -4 && x <= 25 && z >= -7 && z <= 9 || x >= 2404 && x <= 2456 && z >= 903 && z <= 911
                || x >= 1445 && x <= 1463 && z >= 155 && z <= 165) return true;
        for (Place place : STATIONS) if (Math.abs(x - place.x) <= 4 && Math.abs(z - place.z) <= 4) return true;
        return false;
    }
    private static final Place[] STATIONS = {Place.TABLE, Place.BENCH, Place.BED_BENCH, Place.NAME_BENCH, Place.CALC, Place.RELAY};

    public static void decorate(WorldGenLevel level, ChunkPos chunk) {
        var site = new VoyageSites(level,chunk);
        if (chunk.x >= -1 && chunk.x <= 1 && chunk.z >= -1 && chunk.z <= 0) site.port();
        if (chunk.x >= 150 && chunk.x <= 153 && chunk.z == 56) site.tide();
        site.station(Place.TABLE,Blocks.SPRUCE_PLANKS,Blocks.BELL);
        site.station(Place.BENCH,Blocks.SMOOTH_QUARTZ,Blocks.LECTERN);
        site.station(Place.BED_BENCH,Blocks.SMOOTH_QUARTZ,Blocks.LOOM);
        site.station(Place.NAME_BENCH,Blocks.SMOOTH_QUARTZ,Blocks.BELL);
        site.station(Place.CALC,Blocks.POLISHED_ANDESITE,Blocks.DAYLIGHT_DETECTOR);
        site.station(Place.RELAY,Blocks.CALCITE,Blocks.BELL);
        if (chunk.x == 90 && chunk.z == 10) {
            site.fill(1447,1447,24,24,161,163,Blocks.SPRUCE_PLANKS);
            site.set(1447,25,162,Blocks.LECTERN.defaultBlockState());
            site.set(1453,24,161,Blocks.LANTERN.defaultBlockState());
        }
        if (chunk.x == 91 && chunk.z == 9) {
            site.fill(1458,1461,24,24,157,157,Blocks.SPRUCE_PLANKS);
            site.fill(1459,1460,25,25,157,157,Blocks.WHITE_WOOL);
        }
    }
    private void set(int x,int y,int z,BlockState state) {
        if ((x >> 4) == chunk.x && (z >> 4) == chunk.z) level.setBlock(new BlockPos(x,y,z),state,2);
    }
    private void fill(int x1,int x2,int y1,int y2,int z1,int z2,Block block) {
        for (int x = Math.max(x1,chunk.getMinBlockX()); x <= Math.min(x2,chunk.getMaxBlockX()); x++)
            for (int z = Math.max(z1,chunk.getMinBlockZ()); z <= Math.min(z2,chunk.getMaxBlockZ()); z++)
                for (int y=y1; y<=y2; y++) set(x,y,z,block.defaultBlockState());
    }
    // Shared bounds keep a neighboring deposit from mining the station's calcite paving.
    public static boolean insideStation(WorldGenLevel level, BlockPos pos) {
        for (Place site : STATIONS) {
            if (Math.abs(pos.getX() - site.x) > 3 || Math.abs(pos.getZ() - site.z) > 3) continue;
            int dy = pos.getY() - stationFloor(level, site);
            if (dy >= -2 && dy <= 3) return true;
        }
        return false;
    }

    private static int stationFloor(WorldGenLevel level, Place site) {
        var source = level.getLevel().getChunkSource();
        return source.getGenerator().getBaseHeight(site.x,site.z,net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG,
                level,source.randomState()) - 1;
    }

    private void station(Place site, Block paving, Block fixture) {
        int x=site.x,z=site.z;
        if (Math.abs(chunk.getMiddleBlockX()-x)>13 || Math.abs(chunk.getMiddleBlockZ()-z)>13) return;
        int y = stationFloor(level, site);
        fill(x-3,x+3,y-2,y,z-3,z+3,paving);
        fill(x-3,x+3,y+1,y+3,z-3,z+3,Blocks.AIR);
        set(x,y+1,z-2,fixture.defaultBlockState());
        for(int dx : new int[]{-3,3}) {
            set(x+dx,y+1,z+2,Blocks.STONE_BRICK_WALL.defaultBlockState());
            set(x+dx,y+2,z+2,Blocks.LANTERN.defaultBlockState());
        }
    }
    private void port() {
        fill(-2,23,94,99,-5,7,Blocks.AIR);
        fill(-2,23,93,93,-5,7,Blocks.GRAVEL);
        fill(-1,21,93,93,0,2,Blocks.SPRUCE_PLANKS);
        fill(10,22,93,93,-4,5,Blocks.SPRUCE_PLANKS);
        for (int[] post : new int[][]{{6,0},{13,1},{21,-4}}) {
            fill(post[0],post[0],93,94,post[1],post[1],Blocks.STRIPPED_SPRUCE_LOG);
            set(post[0],95,post[1],Blocks.CHAIN.defaultBlockState());
        }
        for (int x : new int[]{15,21}) for (int z : new int[]{-2,3}) fill(x,x,94,97,z,z,Blocks.DARK_OAK_LOG);
        fill(14,22,98,98,-3,4,Blocks.DEEPSLATE_TILE_SLAB);
        fill(15,21,99,99,-2,3,Blocks.SPRUCE_SLAB);
        set(17,97,2,Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true));
        for (int i=2; i<=12; i+=2) set(i,93,(i/2)%2==0 ? 1 : 2,Blocks.MUD_BRICKS.defaultBlockState());
        fill(14,19,94,94,6,6,Blocks.DARK_OAK_SLAB);
        set(14,95,6,Blocks.SPRUCE_TRAPDOOR.defaultBlockState());
        set(19,95,6,Blocks.SPRUCE_TRAPDOOR.defaultBlockState());
        set(17,95,6,Blocks.FLOWER_POT.defaultBlockState());
    }
    private void tide() {
        fill(2406,2454,48,48,905,909,Blocks.DARK_OAK_PLANKS);
        fill(2406,2454,49,52,905,909,Blocks.AIR);
        for (int x=2407; x<=2454; x+=5) {
            fill(x,x,24,49,905,905,Blocks.STRIPPED_DARK_OAK_LOG);
            fill(x,x,24,49,909,909,Blocks.STRIPPED_DARK_OAK_LOG);
            set(x,50,905,Blocks.LANTERN.defaultBlockState());
            for (int dx=1; dx<5 && x+dx<=2454; dx++)
                set(x+dx,49,909,Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS,Direction.Axis.X));
        }
    }
}

