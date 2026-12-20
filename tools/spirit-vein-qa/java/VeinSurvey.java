package com.example.examplemod.worldgen.dream;

import com.example.examplemod.DreamGate;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import static com.example.examplemod.Dreamingofvisitingcoraltrees.MODID;
import static com.example.examplemod.worldgen.dream.SpiritVein.*;

/** Only included by the survey init script. Scan real FULL chunks, never invoke the generator directly. */
@EventBusSubscriber(modid=MODID)
public final class VeinSurvey {
    @SubscribeEvent public static void run(ServerStartedEvent event) throws IOException {
        var server = event.getServer();
        var dream = Objects.requireNonNull(server.getLevel(DreamGate.DREAM));
        var main = server.overworld();
        if (!(main.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator)) throw new AssertionError();
        try (var blocks = Files.newBufferedWriter(Path.of("blocks.csv"));
             var ores = Files.newBufferedWriter(Path.of("ores.csv"))) {
            blocks.write("area,x,y,z,kind,grade,element,radius,biome,rock\n");
            ores.write("area,x,y,z,ore\n");
            for (var line : Files.readAllLines(Path.of("areas.txt"))) {
                String[] a = line.split(" ");
                var level = a[0].equals("main") ? main : dream;
                int x = Integer.parseInt(a[1]), z = Integer.parseInt(a[2]), n = Integer.parseInt(a[3]);
                var chunks = new ArrayList<ChunkPos>();
                for (int i = x; i < x+n; i++) for (int j = z; j < z+n; j++) chunks.add(new ChunkPos(i,j));
                if (Files.exists(Path.of("reverse"))) Collections.reverse(chunks);
                if (Files.exists(Path.of("shuffle"))) Collections.shuffle(chunks, new Random(dream.getSeed()));
                for (ChunkPos c : chunks) level.getChunk(c.x,c.z);
                for (ChunkPos c : chunks) scan(level,c,a[0],blocks,ores);
                blocks.flush(); ores.flush();
                System.out.println("VEIN_QA scanned " + line);
            }
        } finally {
            server.halt(false);
        }
        Files.writeString(Path.of("complete.txt"), Long.toString(dream.getSeed()));
    }

    static boolean mineral(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().endsWith("_ore");
    }
    static boolean vein(BlockState state) { return state.is(CORE.get()) || state.is(TRACE.get()); }

    static void scan(ServerLevel level, ChunkPos c, String area, Writer blocks, Writer ores) throws IOException {
        var chunk = level.getChunk(c.x,c.z);
        for (int i=0; i<chunk.getSectionsCount(); i++) {
            var section = chunk.getSection(i);
            if (!section.maybeHas(s -> vein(s) || mineral(s))) continue;
            for (int x=0; x<16; x++) for (int z=0; z<16; z++) for (int y=0; y<16; y++) {
                var state = section.getBlockState(x,y,z);
                if (!vein(state) && !mineral(state)) continue;
                var p = new BlockPos(c.getBlockX(x),16*chunk.getSectionYFromSectionIndex(i)+y,c.getBlockZ(z));
                String xyz = area+","+p.getX()+","+p.getY()+","+p.getZ()+",";
                if (mineral(state)) { ores.write(xyz+"\""+state+"\"\n"); continue; }
                if (area.equals("main") || UndergroundFixtures.reserved(p) || !chunk.getAllReferences().isEmpty())
                    throw new AssertionError("Protected position " + xyz);
                var column = new DreamColumn(p.getX(),p.getZ(),level.getChunkSource().randomState());
                var host = BuiltInRegistries.BLOCK.getKey(column.at(p.getY()).getBlock());
                var biome = level.getBiome(p).unwrapKey().orElseThrow().location().getPath();
                String grade = "", kind = "trace";
                int radius = 0;
                if (state.is(CORE.get())) {
                    var node = readCore(level.registryAccess(), p, state);
                    grade = node.grade().getSerializedName(); radius = node.radius(); kind = "core";
                    if (!node.contains(p.above(radius)) || node.contains(p.above(radius+1))
                            || !node.contains(p.west(radius)) || node.contains(p.east(radius).above())) throw new AssertionError(xyz);
                }
                blocks.write(xyz+kind+","+grade+","+state.getValue(ELEMENT).getSerializedName()+","+radius+","+biome+","+host+"\n");
            }
        }
    }
}
