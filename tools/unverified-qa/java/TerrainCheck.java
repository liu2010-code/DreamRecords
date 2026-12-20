package com.example.examplemod.gametest;

import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;
import com.example.examplemod.DreamGate;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Compare full columns, including non-ore positions. State IDs are local to each export. */
@EventBusSubscriber(modid=MODID)
public final class TerrainCheck {
    @SubscribeEvent public static void test(ServerStartedEvent e) throws Exception {
        var flag=Path.of("stage7-mode");
        if (!Files.exists(flag) || !Files.readString(flag).startsWith("geo-")) return;
        var server=e.getServer();
        try {
            var world=server.overworld();
            boolean on=server.getLevel(DreamGate.DREAM)!=null;
            if (on!=Files.readString(flag).equals("geo-on")) throw new AssertionError("dimension switch");
            if (on) server.getLevel(DreamGate.DREAM).getChunk(145,64);
            var palette=new LinkedHashMap<String,Integer>();
            var states=new IdentityHashMap<net.minecraft.world.level.block.state.BlockState,Integer>();
            var pos=new BlockPos.MutableBlockPos();
            int columns=0;
            try (var out=new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(Path.of("columns.bin"))))) {
                for (int[] base : new int[][]{{233,-180},{-220,310},{170,195},{-74,-129}})
                    for (int dx=0;dx<2;dx++) for (int dz=0;dz<2;dz++) {
                        var chunk=world.getChunk(base[0]+dx,base[1]+dz);
                        for (int x=chunk.getPos().getMinBlockX();x<=chunk.getPos().getMaxBlockX();x++)
                            for (int z=chunk.getPos().getMinBlockZ();z<=chunk.getPos().getMaxBlockZ();z++) {
                                out.writeInt(x);out.writeInt(z);out.writeInt(world.getHeight(Heightmap.Types.WORLD_SURFACE,x,z));
                                for (int y=-64;y<320;y++) {
                                    var state=chunk.getBlockState(pos.set(x,y,z));
                                    int id=states.computeIfAbsent(state,k -> palette.computeIfAbsent(k.toString(),s -> palette.size()));
                                    out.writeInt(id);
                                }
                                columns++;
                            }
                    }
            }
            Files.write(Path.of("palette.txt"),palette.keySet());
            LOGGER.info("STAGE7 GEO seed={} dream={} columns={} states={}",world.getSeed(),on,columns,palette.size());
        } catch(Throwable t) {LOGGER.error("STAGE7 ERROR",t);} finally {server.halt(false);}
    }
}
