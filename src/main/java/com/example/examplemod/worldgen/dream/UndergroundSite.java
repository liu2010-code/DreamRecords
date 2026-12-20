package com.example.examplemod.worldgen.dream;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;

/** One disjoint catchment per grid cell. Geometry is sampled in absolute block coordinates. */
final class UndergroundSite {
    static final int SPACING = 224;
    static final int OFFSET = 64;
    enum Region {
        CLOUD("cloud",52,41,20), GROVE("grove",54,51,17), ICE("snow",139,38,23),
        PORT("ruins",25,37,19), SKY("sky",201,33,19), RIFT("abyss",-16,43,15);
        final String key;
        final int level, length, width;
        Region(String key,int level,int length,int width) { this.key=key; this.level=level; this.length=length; this.width=width; }
    }
    final Region region;
    final int cx, cz, gridX, gridZ;
    private UndergroundSite(Region region, int cx, int cz) { this.region=region; gridX=cx; gridZ=cz;
        long hash=Mth.getSeed(cx,23,cz);
        this.cx=cx+Math.floorMod(hash,17)-8;
        // Put the survey gallery in the southern shoulder of its host cell, clear of the tarn.
        this.cz=cz+(region==Region.SKY ? 65 : Math.floorMod(hash>>17,17)-8); }

    static int center(int coordinate) { return Math.floorDiv(coordinate-OFFSET+SPACING/2,SPACING)*SPACING+OFFSET; }
    private static final ThreadLocal<UndergroundSite> lastSite = new ThreadLocal<>();
    static UndergroundSite near(int x,int z) {
        int cx=center(x), cz=center(z);
        var cached=lastSite.get();
        if(cached!=null && cached.gridX==cx && cached.gridZ==cz) return cached;
        var a=DreamAtlas.at(cx,cz);
        Region region=Region.CLOUD;
        if(a.abyss()>.16) region=a.rift()>68 ? Region.RIFT : null;
        else if(a.palace()>.22) region=a.tarn()>.8 && DreamAtlas.radius(a.x(),a.z(),1420,-740,300,211)<.82 ? Region.SKY : null;
        else if(a.ruins()>.15) region=a.crypt()>2.4 ? Region.PORT : null;
        else if(a.snow()>.23) region=a.icePass()>75 ? Region.ICE : null;
        else if(a.bamboo()>.17) region=Region.GROVE;
        // Preserve the original arrival terrace, crypt, glacier gallery and terminal fault.
        var result=new UndergroundSite(region,cx,cz); lastSite.set(result); return result;
    }

    /** Includes a two-block collar so mineral chambers cannot puncture water or structure walls. */
    boolean reserves(int x,int y,int z) {
        if(region==null || y < region.level-10) return false;
        int dx=x-cx, dz=z-cz;
        return (Math.abs(dx)<=region.length+6 && Math.abs(dz)<=region.width+6 && y<=region.level+25)
                || (dx>=12 && dx<=96 && Math.abs(dz)<=6 && y<320);
    }

    record Slice(int floor,int ceiling,int water,Block bottom,Block top,BlockState furnishing,int detailY,
                 BlockState detail,boolean post,int postBottom,int postTop) {
        BlockState at(int y) {
            if(y==floor) return bottom.defaultBlockState();
            if(y==ceiling) return top.defaultBlockState();
            if(y==detailY && detail!=null) return detail;
            if(post && y>=postBottom && y<=postTop) return furnishing;
            if(y<=water) return Blocks.WATER.defaultBlockState();
            return Blocks.CAVE_AIR.defaultBlockState();
        }
    }
    private static final BlockState EAST_RAIL = Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE,RailShape.EAST_WEST);
    private static final BlockState CASCADE = Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL,8);
    private static final BlockState BERRIES = Blocks.CAVE_VINES.defaultBlockState().setValue(CaveVines.BERRIES,true);
    Slice slice(int x,int z,DreamColumn land,double rough) {
        if(region==null) return null;
        int dx=x-cx,dz=z-cz, base=region.level;
        if(dx< -region.length-4 || dx>89 || Math.abs(dz)>region.width+4) return null;
        double bend=(region==Region.GROVE ? 4 : 1.6)*Math.sin(dx*.086);
        double u=(double)dx/region.length,v=(dz-bend)/region.width;
        double edge=1-u*u-v*v+.055*rough;
        boolean adit=dx>=12 && dx<=89 && Math.abs(dz)<=3;
        if(edge<=0 && !adit) return null;
        boolean shaft=dx>=86 && Math.abs(dz)<=2;
        boolean shelf=region==Region.SKY;
        int surface=shelf ? land.islandTop : land.ground;
        if(shelf && (base<land.islandBase+2 || surface<base+5 || land.lakeTop>surface)) return null;
        // Adjacent terrain keeps its roof over the old vault, glacier and protected rift.
        if(!shelf && (land.vaultPillar || land.caveLining!=null || land.ground<base-4 || land.bed< -64)) return null;
        int floor=base,water=-65;
        double channel=dz-4-bend;
        if(region==Region.CLOUD || region==Region.ICE || region==Region.GROVE) {
            double basin=region==Region.GROVE ? 1-Math.abs(channel)/5 : 1-Math.hypot(dx/(region.length*.8),channel/(region.width*.62));
            if(region==Region.GROVE) basin*=DreamAtlas.smooth((region.length-Math.abs(dx))/11.0);
            floor-=Math.max(0,(int)(basin*(region==Region.GROVE?6:8)));
            water=base-1;
            // The river drops one block at each sill. Keep the bank and fixtures above high water.
            if(region==Region.GROVE && basin>0) {
                int drop=Math.floorDiv(dx+region.length,19);
                floor-=drop;
                water-=drop;
            }
        } else if(region==Region.RIFT && Math.abs(dz-6)<3) floor-=6;
        int ceiling=base+3+(int)(Math.sqrt(Math.max(0,edge))*(region==Region.PORT ? 7 : region==Region.SKY ? 15 : 11));
        if(adit && dx>=16) {
            // A walkable grade pierces the local surface. Stopping at the first daylight avoids building into air.
            floor=Math.max(floor,base+(dx-16));
            ceiling=Math.max(ceiling,floor+5);
        }
        // Continue below a river crossing as a sealed culvert and surface on the far bank.
        boolean submerged=!shelf && land.water>=surface;
        if(adit && submerged) {
            floor=Math.min(floor,surface-5);
            ceiling=surface-1;
            shaft=false;
        }
        // Under a river the terminal shaft has a stone collar and rises above high water.
        boolean collar=submerged && dx>=85 && dx<=89 && Math.abs(dz)<=2;
        if(collar) {
            ceiling=land.water+1;
            shaft=true;
        } else if(shaft) ceiling=surface+1;
        if(floor>surface || (!adit && surface<ceiling+2)) return null;
        if(shelf && land.lakeTop>=0) return null;

        var bottom=switch(region){case GROVE-> Blocks.MOSS_BLOCK;case ICE-> Blocks.PACKED_ICE;case SKY-> Blocks.CALCITE;case PORT->Blocks.CRACKED_STONE_BRICKS;case RIFT->Blocks.POLISHED_BLACKSTONE;default->Blocks.TUFF;};
        var top=switch(region){case GROVE->com.example.examplemod.DreamRecords.LING_SOIL.get();case ICE->Blocks.BLUE_ICE;case SKY->Blocks.SMOOTH_BASALT;case PORT->Blocks.STONE_BRICKS;case RIFT->Blocks.BASALT;default->Blocks.DRIPSTONE_BLOCK;};
        int hash=Mth.abs((int)Mth.getSeed(x,0,z)%1000);
        BlockState detail=null,postState=null;int detailY=floor+1,postBottom=floor+1,postTop=floor;boolean post=false;
        if(!adit && edge>.05) {
            if(region==Region.CLOUD && Math.abs(dz+10)<=2 && Math.abs(dx)<30) {
                if(dx%8==0 && Math.abs(dz+10)==2){post=true;postState=Blocks.SPRUCE_LOG.defaultBlockState();postTop=floor+4;}
                if(dx%8==0){detail=Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.Z);detailY=base+5;}
                else if(dz==-10){detail=EAST_RAIL;}
            } else if(region==Region.PORT && dx%12==0 && Math.abs(dz)<=9) {
                if(Math.abs(dz)==9){post=true;postState=Blocks.MOSSY_STONE_BRICKS.defaultBlockState();postTop=base+6;}
                detailY=base+7+(9-Math.abs(dz))/4;detail=Blocks.STONE_BRICKS.defaultBlockState();
            } else if(region==Region.RIFT && dx==-5 && Math.abs(dz)<=5) {
                if(Math.abs(dz)>=4){post=true;postState=Blocks.CRYING_OBSIDIAN.defaultBlockState();postTop=base+5;}
                detailY=base+6;detail=Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
            } else if(region==Region.SKY && Math.abs(dx)<9 && Math.abs(dz+6)<4) {
                bottom=Blocks.COPPER_BLOCK;
            } else if(region==Region.GROVE && hash%8==0) {
                detailY=ceiling-1;detail=hash%24==0 ? BERRIES : Blocks.HANGING_ROOTS.defaultBlockState();
            } else if((region==Region.ICE || region==Region.SKY) && hash%13==0 && floor>=water && Math.abs(dz)>5) {
                bottom=Blocks.AMETHYST_BLOCK;detail=Blocks.AMETHYST_CLUSTER.defaultBlockState();
            } else if(region==Region.PORT && hash%27==0){detail=Blocks.BROWN_MUSHROOM.defaultBlockState();}
            else if(region==Region.RIFT && hash%31==0 && dz<0){bottom=Blocks.CRIMSON_NYLIUM;detail=Blocks.CRIMSON_ROOTS.defaultBlockState();}
        }
        if(!adit && detail==null && !post && hash%29==0 && region==Region.CLOUD) {detailY=ceiling-1;detail=Blocks.HANGING_ROOTS.defaultBlockState();}
        if(!adit && detail==null && hash%37==0 && region==Region.ICE) {detailY=ceiling-1;detail=Blocks.GLOW_LICHEN.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(Direction.UP),true);}
        if(!adit && detail==null && hash%37==0 && region==Region.SKY) {detailY=ceiling-1;detail=Blocks.SPORE_BLOSSOM.defaultBlockState();}
        if(collar && (dx==85 || dx==89 || Math.abs(dz)==2)) {
            post=true;postState=Blocks.STONE_BRICKS.defaultBlockState();postTop=land.water;
            // Leave an opening into the dry culvert below the riverbed.
            if(dx==85 && Math.abs(dz)<2) postBottom=floor+4;
        }
        if(shaft && dx>=88 && (!collar || Math.abs(dz)<2)) {post=true;postTop=collar ? land.water : surface;postState=dx==89 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.WEST);}
        if(region==Region.GROVE && floor<water && Math.floorMod(dx+region.length,19)==0) {
            detailY=water+1;detail=CASCADE;
        }
        if(region==Region.GROVE && dx== -40 && Math.abs(dz-4-bend)<2 && floor<base-2) {
            bottom=Blocks.MAGMA_BLOCK; // A dark spring vent upstream and a gravel fan at the opposite end.
        } else if(region==Region.GROVE && dx>32 && floor<base) bottom=Blocks.GRAVEL;
        if(hash%43==0 && !adit) top=switch(region){case ICE,CLOUD,GROVE->Blocks.SEA_LANTERN;case SKY->Blocks.SHROOMLIGHT;case PORT,RIFT->Blocks.OCHRE_FROGLIGHT;};
        // Let daylight reach the last ascending steps; no dangling roof in an exposed entrance.
        if(ceiling>=surface && adit) { ceiling=collar ? land.water+1 : surface+1; top=Blocks.AIR; }
        return new Slice(floor,ceiling,water,bottom,top,postState,detailY,detail,post,postBottom,postTop);
    }
}
