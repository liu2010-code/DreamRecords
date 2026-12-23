package com.example.examplemod.sect;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.world.level.block.Blocks.*;
import static com.example.examplemod.arts.SpiritHerbs.Herb.*;

/** Campus coordinates are relative to the centre of the estate. Every write belongs to this chunk. */
final class SectCampus {
    private final WorldGenLevel level;
    private final Sect sect;
    private final int west, north;
    private final Block roof, trim, pillar;
    private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

    SectCampus(WorldGenLevel level, ChunkPos chunk, Sect sect) {
        this.level = level;
        this.sect = sect;
        west = chunk.getMinBlockX() - sect.x;
        north = chunk.getMinBlockZ() - sect.z;
        roof = switch (sect) {
            case TAIXU -> DEEPSLATE_TILES;
            case DANXIA -> MUD_BRICKS;
            case XUANWU -> DARK_PRISMARINE;
            case TIANYAN -> WAXED_OXIDIZED_CUT_COPPER;
            case YOUXU -> POLISHED_BLACKSTONE_BRICKS;
        };
        trim = switch (sect) {
            case TAIXU -> DARK_PRISMARINE;
            case DANXIA -> RED_NETHER_BRICKS;
            case XUANWU -> POLISHED_DEEPSLATE;
            case TIANYAN -> WAXED_WEATHERED_CUT_COPPER;
            case YOUXU -> TUFF_BRICKS;
        };
        pillar = sect == Sect.YOUXU ? STRIPPED_DARK_OAK_LOG : STRIPPED_MANGROVE_LOG;
    }

    private boolean intersects(int x, int z, int w, int d) {
        return west <= x+w && west+15 >= x-w && north <= z+d && north+15 >= z-d;
    }

    private void set(int x, int y, int z, BlockState state) {
        if (x >= west && x < west+16 && z >= north && z < north+16)
            level.setBlock(cursor.set(sect.x+x, sect.floor+y, sect.z+z), state, 2);
    }

    private void put(int x, int y, int z, Block block) {
        set(x, y, z, block.defaultBlockState());
    }

    private void box(int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
        for (int x = Math.max(west,x1); x <= Math.min(west+15,x2); x++)
            for (int z = Math.max(north,z1); z <= Math.min(north+15,z2); z++)
                for (int y = y1; y <= y2; y++) put(x,y,z,block);
    }

    private void lamp(int x, int z) {
        put(x,1,z,POLISHED_DEEPSLATE);
        put(x,2,z,DEEPSLATE_BRICK_WALL);
        put(x,3,z,PEARLESCENT_FROGLIGHT);
        put(x,4,z,DARK_OAK_SLAB);
    }

    void build() {
        grounds();
        // The broad cross streets separate teaching, study, residential and secluded courts.
        hall(0, -64, 25, 19, sect.headquarters() ? 14 : 11, Room.MASTER);
        hall(0, 24, 24, 18, 10, Room.LECTURE);
        hall(-80, -64, 20, 16, 10, Room.LIBRARY);
        hall(80, -64, 19, 15, 9, Room.TREASURY);
        hall(-80, 24, 18, 15, 8, Room.ALCHEMY);
        arena();
        if (!sect.headquarters()) pavilion(0,-126);
        for (int side : new int[]{-1,1}) {
            hall(side*80, 105, 18, 12, 7, side < 0 ? Room.INFIRMARY : Room.OBSERVATORY);
            for (int offset : new int[]{40,80,120}) hall(side*offset,-126,10,9,6,Room.RETREAT);
            for (int z : new int[]{-67,-27,15,57,103}) hall(side*134,z,9,10,6,Room.LODGING);
            for (int z : new int[]{-88,-49,-8,44,80,122}) {
                tree(side*109,z);
                tree(side*51,z+3);
            }
            for (int z : new int[]{-142,-107,-82,-54,-26,9,47,74,120,143})
                lamp(side*7,z);
            for (int z : new int[]{-101,-20,64,133})
                for (int x : new int[]{20,45,70,96,120,144}) lamp(side*x,z+5);
            for (int z : new int[]{-149,149}) pavilion(side*149,z);
            pavilion(side*32,100);
        }
        gate();
        medicineBeds();
        for (int side : new int[]{-1,1}) {
            for (int row : new int[]{-20,64}) gallery(side,row);
            for (int dx : new int[]{24,56,95,127}) {
                tree(side*dx,-94);
                tree(side*dx,140);
            }
            for (int row : new int[]{-80,-40,3,42,90,117})
                tree(side* (row==90 || row==117 ? 20 : 32),row);
            for (int dx : new int[]{20,60,100,140}) {
                tree(side*dx,-136);
                tree(side*dx,-116);
            }
        }
        label(4,157,sect.nameText());
        label(100,48,Component.translatable("sect.hall.disciple"));
    }

    private void medicineBeds() {
        if (!intersects(-80,51,20,5)) return;
        medicineBeds(sect,trim,this::put,this::set);
    }

    @FunctionalInterface interface Placement<T> { void place(int x,int y,int z,T value); }

    static void medicineBeds(Sect sect, Block trim, Placement<Block> blocks, Placement<BlockState> states) {
        var specialty = switch (sect) {
            case TAIXU -> CELESTIAL_TERRACE;
            case DANXIA -> SPIRIT_FOREST;
            case XUANWU -> ANCIENT_SNOWPEAKS;
            case TIANYAN -> SUNKEN_PORT;
            case YOUXU -> WITHERED_WOODS;
        };
        for (int side : new int[]{-1,1}) {
            int cx = -80 + side*12;
            for (int dx=-6; dx<=6; dx++) for (int dz=-4; dz<=4; dz++) {
                int x=cx+dx, z=51+dz;
                blocks.place(x,1,z,AIR);
                if (Math.abs(dx)==6 || Math.abs(dz)==4 || dx%3==0 || dz==0) {
                    blocks.place(x,0,z,trim);
                    if (Math.abs(dx)==6 && Math.abs(dz)==4) blocks.place(x,1,z,LANTERN);
                    continue;
                }
                var herb = side<0 ? HERBAL_CREEK : MIST_MEADOW;
                if (dz<0) herb = side<0 ? PINE_RIDGE : JADE_BAMBOO;
                if (dz==-2 && Math.abs(dx)<=2 && (sect!=Sect.YOUXU || dx>0)) herb=specialty;
                if (sect.headquarters() && dx==1 && dz==2) herb=side<0 ? STAR_TARN : DEEP_NECROPOLIS;
                blocks.place(x,0,z,herb.soil.block.get());
                states.place(x,1,z,herb.ripe());
            }
        }
    }

    private void label(int x,int z,Component name) {
        if (!intersects(x,z,0,0)) return;
        put(x,1,z,DARK_OAK_SIGN);
        if (level.getBlockEntity(cursor) instanceof SignBlockEntity sign) {
            var text = new SignText().setColor(DyeColor.YELLOW).setHasGlowingText(true)
                    .setMessage(1,name).setMessage(2,Component.literal("◆"));
            // A worldgen sign has no Level yet. setText would broadcast a block update.
            var encoded = SignText.DIRECT_CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, text).getOrThrow();
            var tag = new net.minecraft.nbt.CompoundTag();
            tag.put("front_text", encoded);
            tag.put("back_text", encoded.copy());
            sign.loadCustomOnly(tag, level.registryAccess());
        }
    }

    // Open-sided covered passages leave all intersecting north-south lanes free.
    private void gallery(int side,int row) {
        if (!intersects(side*75,row,64,4)) return;
        for (int i=12;i<=138;i++) {
            int x=side*i;
            if (x<west || x>=west+16) continue;
            for (int dz=-4;dz<=4;dz++) {
                int y=6+(4-Math.abs(dz))/2;
                put(x,y,row+dz,Math.abs(dz)==4 || dz==0 ? trim : roof);
                if (dz%2==0 && Math.abs(dz)!=4) put(x,y-1,row+dz,roof);
            }
            if ((i-12)%9==0 && Math.abs(i-40)>3 && Math.abs(i-80)>3 && Math.abs(i-117)>3) {
                for (int offset:new int[]{-3,3}) box(x,1,row+offset,x,5,row+offset,pillar);
                box(x,5,row-3,x,5,row+3,DARK_OAK_PLANKS);
                set(x,4,row,LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
            }
        }
    }

    private void grounds() {
        for (int x=west; x<west+16; x++) for (int z=north; z<north+16; z++) {
            int a = Math.abs(x);
            int edge = Math.min(Math.min(x+160,159-x), Math.min(z+160,159-z));
            int street = Math.min(Math.min(Math.abs(z+101), Math.abs(z+20)),
                    Math.min(Math.abs(z-64), Math.abs(z-133)));
            int lane = Math.min(Math.abs(a-40),Math.abs(a-117));
            boolean link = Math.abs(a-80) <= 3 || (a >= 116 && (Math.abs(z+51)<=2
                    || Math.abs(z+11)<=2 || Math.abs(z-31)<=2 || Math.abs(z-73)<=2 || Math.abs(z-119)<=2));
            boolean road = a<=6 || street<=4 || lane<=3 || link || edge<=8;
            Block ground = road ? (a==6 || street==4 || lane==3 ? POLISHED_ANDESITE : STONE_BRICKS)
                    : MOSS_BLOCK;
            if (a<=4) ground = a==4 ? trim : SMOOTH_QUARTZ;
            if (edge < 2 && a > 6 && Math.abs(z+20)>5) {
                box(x,1,z,x,4,z, (x%10==0 || z%10==0) ? pillar : WHITE_TERRACOTTA);
                put(x,5,z,roof);
                if (edge==1) put(x,6,z,trim);
            }
            // Water is one block below the bridge, with a continuous stone bed and banks.
            double lake = Math.pow(x/36.0,2) + Math.pow((z-100)/20.0,2);
            if (lake<1.05) {
                put(x,-2,z, (x%12==0 && z%9==0) ? SEA_LANTERN : DARK_PRISMARINE);
                put(x,-1,z, lake<.96 ? WATER : STONE_BRICKS);
                ground = lake>=.96 ? ANDESITE : a<=5 ? SPRUCE_PLANKS : AIR;
                if (a==5 && lake<.96) set(x,1,z,DARK_OAK_FENCE.defaultBlockState()
                        .setValue(BlockStateProperties.NORTH,true).setValue(BlockStateProperties.SOUTH,true));
                if (a>7 && lake<.88 && Math.floorMod(x*43+z*17,41)==0) ground=LILY_PAD;
            } else if (!road && Math.floorMod(31*x+19*z+x*z,29)==0) {
                put(x,1,z, (x+z)%3==0 ? FLOWERING_AZALEA : SHORT_GRASS);
            }
            put(x,0,z,ground);
        }
    }

    private void tree(int x,int z) {
        if (!intersects(x,z,6,6)) return;
        int height = 6 + Math.floorMod(x*7+z,4);
        box(x,1,z,x,height,z,CHERRY_LOG);
        for(int i=-1; i<=1; i++) {
            int cx=x+3*i, cz=z+i, top=height+1-2*Math.abs(i);
            box(Math.min(x,cx),top-2,z,Math.max(x,cx),top-2,z,CHERRY_LOG);
            for(int dx=-3;dx<=3;dx++) for(int dz=-3;dz<=3;dz++) for(int dy=-1;dy<=1;dy++) {
                if(dx*dx+dz*dz+dy*dy*4>11 || dx+cx==x && dz+cz==z && dy+top<=height) continue;
                set(cx+dx,top+dy,cz+dz,CHERRY_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT,true));
            }
        }
        set(x+3,height-4,z,LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
    }

    private enum Room { MASTER, LECTURE, LIBRARY, TREASURY, ALCHEMY, INFIRMARY, OBSERVATORY, RETREAT, LODGING }

    private void hall(int x, int z, int w, int d, int h, Room room) {
        if (!intersects(x,z,w+4,d+4)) return;
        box(x-w-2,0,z-d-2,x+w+2,0,z+d+2,SMOOTH_STONE);
        box(x-w,0,z-d,x+w,0,z+d,SPRUCE_PLANKS);
        box(x-w-2,1,z-d-2,x+w+2,1,z+d+2,AIR);
        // Recessed light strips frame the central aisle.
        for (int side : new int[]{-1,1}) {
            for (int i=-w;i<=w;i++)
                screen(x+i,z+side*d,i,w,h,Math.abs(i)<= (w>20 ? 3 : 1) && (side>0 || w>20));
            for (int i=-d+1;i<d;i++) screen(x+side*w,z+i,i,d,h,false);
            for (int i=-d+2; i<=d-2; i+=6) {
                put(x+side*3,0,z+i,OCHRE_FROGLIGHT);
                put(x+side*3,1,z+i,RED_CARPET);
            }
            for (int i=-w+2; i<=w-2; i+=6) {
                box(x+i,1,z+side*(d+2),x+i,h,z+side*(d+2),pillar);
                if (Math.abs(i)<=3) box(x+i,1,z+side*(d+2),x+i,h-1,z+side*(d+2),AIR);
            }
            box(x-w-2,h,z+side*(d+2),x+w+2,h,z+side*(d+2),DARK_OAK_PLANKS);
            for (int i=-w+3;i<w;i+=6)
                set(x+i,h-1,z+side*(d+2),LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
        }
        box(x-1,1,z-d+1,x+1,1,z+d-1,RED_CARPET);
        roof(x,z,w+4,d+4,h+1);
        if (room==Room.MASTER || room==Room.LIBRARY || room==Room.OBSERVATORY) {
            int rise=(d+4)/3;
            box(x-w/2,h+rise+1,z-d/3,x+w/2,h+rise+4,z+d/3,trim);
            for (int i=-w/2+1;i<w/2;i+=3) for(int side:new int[]{-1,1})
                box(x+i,h+rise+2,z+side*(d/3),x+i,h+rise+3,z+side*(d/3),OCHRE_FROGLIGHT);
            roof(x,z,w/2+3,d/3+3,h+rise+5);
        }
        // Timber trusses carry paired lanterns over the desks and book aisles.
        for(int dz=-d+5;dz<d-2;dz+=10) {
            box(x-w,h-1,z+dz,x+w,h-1,z+dz,DARK_OAK_LOG);
            for(int dx=-w+5;dx<w-2;dx+=10) {
                int drop = room==Room.LIBRARY ? 7 : Math.min(h-2,5);
                box(x+dx,drop+1,z+dz,x+dx,h-2,z+dz,CHAIN);
                put(x+dx,drop,z+dz,OCHRE_FROGLIGHT);
                put(x+dx,drop-1,z+dz,DARK_OAK_SLAB);
            }
        }
        furnish(x,z,w,d,room);
        String key = switch (room) {
            case MASTER -> "master";
            case LIBRARY -> "elder";
            case TREASURY -> "keeper";
            case ALCHEMY -> "alchemist";
            default -> room.name().toLowerCase(java.util.Locale.ROOT);
        };
        label(x+4,z+d+3,Component.translatable("sect.hall."+key));
    }

    private void screen(int x,int z,int i,int span,int h,boolean door) {
        put(x,h,z,DARK_OAK_PLANKS);
        if (door) return;
        boolean post = Math.abs(i)==span || i%5==0;
        box(x,1,z,x,h-1,z,post ? pillar : WHITE_TERRACOTTA);
        if (!post) {
            box(x,3,z,x,h-2,z,YELLOW_STAINED_GLASS);
            if (i%5==2 || i%5==-2) put(x,3,z,OCHRE_FROGLIGHT);
        }
    }

    private void roof(int x,int z,int w,int d,int y) {
        for (int i=Math.max(-w,west-x);i<=Math.min(w,west+15-x);i++)
            for(int j=Math.max(-d,north-z); j<=Math.min(d,north+15-z);j++) {
                int u=w-Math.abs(i), v=d-Math.abs(j);
                int depth=Math.min(u,v);
                int lift=Math.max(0, 3-(u+v+1)/2);
                int top=y+depth/3+lift;
                put(x+i,top,z+j,depth==0 || depth%3==2 ? trim : roof);
                if (lift>0 || depth%3==0 && depth>0) put(x+i,top-1,z+j,roof);
                if (j==0 && u>=d-1) put(x+i,top+1,z,trim);
                if (u==0 && v==0) put(x+i,top+1,z,PEARLESCENT_FROGLIGHT);
            }
    }

    private void furnish(int x,int z,int w,int d,Room room) {
        switch (room) {
            case LECTURE -> {
                box(x-13,1,z-15,x+13,1,z-10,DARK_OAK_PLANKS);
                box(x-8,2,z-15,x+8,5,z-15,DARK_PRISMARINE);
                put(x,2,z-11,LECTERN);
                for (int row=-6;row<=12;row+=4) for(int seat=-16;seat<=16;seat+=4) {
                    if (Math.abs(seat)<4) continue;
                    box(x+seat-1,1,z+row,x+seat+1,1,z+row,SPRUCE_SLAB);
                    put(x+seat,1,z+row+1,BLUE_CARPET);
                }
            }
            case LIBRARY -> {
                for (int i=-16;i<=16;i+=5) {
                    if (Math.abs(i)<=3) continue;
                    for(int row:new int[]{-12,2}) {
                        box(x+i,1,z+row,x+i,5,z+row+9,BOOKSHELF);
                        box(x+i,6,z+row,x+i,6,z+row+9,DARK_OAK_SLAB);
                        put(x+i,2,z+row+9,OCHRE_FROGLIGHT);
                    }
                }
                for(int side:new int[]{-1,1}) put(x+side*2,1,z+6,LECTERN);
            }
            case MASTER -> {
                box(x-12,1,z-16,x+12,1,z-10,SMOOTH_QUARTZ);
                box(x-9,2,z-16,x+9,7,z-16,trim);
                box(x,3,z-15,x,7,z-15,PEARLESCENT_FROGLIGHT);
                box(x-2,5,z-15,x+2,5,z-15,PEARLESCENT_FROGLIGHT);
                for(int side:new int[]{-1,1}) for(int dz=-10;dz<=12;dz+=6) {
                    box(x+side*14,1,z+dz,x+side*14,10,z+dz,pillar);
                    lamp(x+side*11,z+dz);
                }
            }
            case TREASURY, ALCHEMY, INFIRMARY, OBSERVATORY, LODGING -> {
                for(int side:new int[]{-1,1}) for(int i=-d+4;i<=d-4;i+=5) {
                    int px=x+side*(w-4);
                    switch(room) {
                        case TREASURY -> {
                            box(px,1,z+i,px,2,z+i+2,BARREL);
                            put(px-side,1,z+i,SMITHING_TABLE);
                        }
                        case ALCHEMY -> {
                            put(px,1,z+i,CAULDRON);
                            put(px,1,z+i+1,BRICKS);
                            put(px,2,z+i+1,BREWING_STAND);
                            put(px,1,z+i+2,FURNACE);
                        }
                        case INFIRMARY, LODGING -> {
                            box(px,1,z+i,px,1,z+i+2,SPRUCE_SLAB);
                            put(px,1,z+i,WHITE_WOOL);
                            put(px-side,1,z+i+2,CRAFTING_TABLE);
                        }
                        case OBSERVATORY -> {
                            put(px,1,z+i,CARTOGRAPHY_TABLE);
                            put(px,1,z+i+1,CHISELED_QUARTZ_BLOCK);
                            put(px,2,z+i+1,AMETHYST_CLUSTER);
                        }
                        default -> throw new IllegalStateException();
                    }
                }
            }
            case RETREAT -> {
                for (int side : new int[]{-1,1}) box(x+side,1,z+d,x+side,5,z+d,pillar);
                box(x,3,z+d,x,5,z+d,DARK_OAK_PLANKS);
                var door = DARK_OAK_DOOR.defaultBlockState();
                set(x,1,z+d,door);
                set(x,2,z+d,door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,
                        net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
                box(x-2,0,z-2,x+2,0,z+2,AMETHYST_BLOCK);
                box(x-2,1,z-2,x+2,1,z+2,PURPLE_CARPET);
                put(x,0,z,PEARLESCENT_FROGLIGHT);
                for (int side:new int[]{-1,1}) {
                    box(x+side*6,1,z-6,x+side*6,3,z+2,BOOKSHELF);
                    lamp(x+side*4,z-4);
                }
            }
        }
    }

    private void arena() {
        if (!intersects(80,24,26,22)) return;
        box(54,0,2,106,0,46,trim);
        box(55,0,3,105,0,45,SMOOTH_SANDSTONE);
        box(54,1,2,106,1,46,AIR);
        for (int i=-18;i<=18;i++) for (int j=-18;j<=18;j++) {
            int r=i*i+j*j;
            if (r>=244 && r<=270 || r>=60 && r<=72) put(80+i,0,24+j,RED_TERRACOTTA);
        }
        for (int i=60; i<=100;i+=8) {
            put(i,1,5,HAY_BLOCK);
            put(i,2,5,TARGET);
            lamp(i,44);
        }
    }

    private void pavilion(int x,int z) {
        if(!intersects(x,z,7,7)) return;
        box(x-5,-1,z-5,x+5,0,z+5,SPRUCE_PLANKS);
        for (int i:new int[]{-4,4}) for(int j:new int[]{-4,4})
            box(x+i,1,z+j,x+i,6,z+j,pillar);
        box(x-5,6,z-5,x+5,6,z+5,DARK_OAK_PLANKS);
        roof(x,z,7,7,7);
        set(x,5,z,LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
    }

    private void gate() {
        if(!intersects(0,150,19,9)) return;
        for (int i:new int[]{-15,-6,6,15}) for (int j:new int[]{145,155}) {
            box(i-1,1,j-1,i+1,1,j+1,POLISHED_DEEPSLATE);
            box(i,2,j,i,11,j,pillar);
        }
        for(int j:new int[]{145,155}) {
            box(-16,10,j,16,11,j,DARK_OAK_PLANKS);
            box(-4,8,j,4,10,j,trim);
            for (int i:new int[]{-12,-8,8,12})
                set(i,9,j,LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
        }
        roof(0,150,19,9,12);
    }
}
