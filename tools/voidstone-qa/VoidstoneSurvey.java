package qa.voidstone;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import com.example.examplemod.worldgen.dream.UndergroundFixtures;

/** Separate test-only mod. Reads fully generated chunks from the server running the packaged mod. */
@Mod("voidstoneqa")
public final class VoidstoneSurvey {
    private static final String MOD = "dreamingofvisitingcoraltrees";
    private static final ResourceLocation VOID = ResourceLocation.fromNamespaceAndPath(MOD, "voidstone_ore");

    public VoidstoneSurvey() {
        NeoForge.EVENT_BUS.addListener(VoidstoneSurvey::run);
    }

    private static void run(ServerStartedEvent event) {
        var server = event.getServer();
        try (var ores = Files.newBufferedWriter(Path.of("ores.csv"));
             var rooms = Files.newBufferedWriter(Path.of("chambers.csv"));
             var chunks = Files.newBufferedWriter(Path.of("chunks.csv"))) {
            ores.write("area,x,y,z,ore,biome\n");
            rooms.write("area,x,y,z,biome,ore_blocks\n");
            chunks.write("area,cx,cz,biome,eligible\n");
            for (String line : Files.readAllLines(Path.of("areas.txt"))) {
                var a = line.split(" ");
                var level = a[1].equals("overworld") ? server.overworld() : server.getLevel(
                        ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(MOD, "citong_dream")));
                survey(level, a[0], a[2], Integer.parseInt(a[3]), Integer.parseInt(a[4]),
                        Integer.parseInt(a[5]), Integer.parseInt(a[6]), ores, rooms, chunks);
            }
            Files.writeString(Path.of("survey-complete.txt"), "seed=" + server.overworld().getSeed());
        } catch (Exception e) {
            throw new IllegalStateException("Voidstone survey failed", e);
        } finally {
            server.halt(false);
        }
    }

    private static boolean ore(BlockState state) {
        String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return name.endsWith("_ore") || state.is(Blocks.ANCIENT_DEBRIS);
    }

    private static String biome(ServerLevel level, BlockPos pos) {
        return level.getBiome(pos).unwrapKey().orElseThrow().location().getPath();
    }

    private static void survey(ServerLevel level, String area, String target, int x0, int z0, int width, int depth,
            BufferedWriter ores, BufferedWriter rooms, BufferedWriter chunks) throws IOException {
        var mineral = BuiltInRegistries.BLOCK.get(VOID);
        Set<BlockPos> centers = new HashSet<>();
        // Complete the surrounding decoration before taking the snapshot. Include crystals just across a sample boundary.
        for (int cx=x0-1; cx<=x0+width; cx++) for (int cz=z0-1; cz<=z0+depth; cz++) level.getChunk(cx,cz);
        for (int cx=x0-1; cx<=x0+width; cx++) for (int cz=z0-1; cz<=z0+depth; cz++) {
            boolean inside = cx>=x0 && cx<x0+width && cz>=z0 && cz<z0+depth;
            var chunk = level.getChunk(cx,cz);
            for (int i=0; i<chunk.getSectionsCount(); i++) {
                var section = chunk.getSection(i);
                if (!section.maybeHas(inside ? VoidstoneSurvey::ore : s -> s.is(mineral))) continue;
                for (int x=0; x<16; x++) for (int z=0; z<16; z++) for (int y=0; y<16; y++) {
                    var state = section.getBlockState(x,y,z);
                    if (!ore(state)) continue;
                    var p = new BlockPos(16*cx+x,16*chunk.getSectionYFromSectionIndex(i)+y,16*cz+z);
                    if (inside) {
                        ores.write(area+","+xyz(p)+","+BuiltInRegistries.BLOCK.getKey(state.getBlock())+","+biome(level,p)+"\n");
                    }
                    if (state.is(mineral)) findChamber(level,p,mineral,centers);
                }
            }
        }
        Set<Long> occupied = new HashSet<>();
        for (var p : centers) {
            int cx=p.getX()>>4, cz=p.getZ()>>4;
            if (cx<x0 || cx>=x0+width || cz<z0 || cz>=z0+depth) continue;
            int count = chamber(level,p,mineral);
            rooms.write(area+","+xyz(p)+","+biome(level,p)+","+count+"\n");
            if (target.equals("cloud") || biome(level,p).equals(target)) {
                occupied.add(net.minecraft.world.level.ChunkPos.asLong(cx,cz));
            }
        }
        for (int cx=x0; cx<x0+width; cx++) for (int cz=z0; cz<z0+depth; cz++) {
            var middle = new BlockPos(cx*16+8,-18,cz*16+8);
            boolean eligible = occupied.contains(net.minecraft.world.level.ChunkPos.asLong(cx,cz))
                    || (!target.equals("-") && eligible(level,cx,cz,target));
            chunks.write(area+","+cx+","+cz+","+biome(level,middle)+","+eligible+"\n");
        }
    }

    private static String xyz(BlockPos pos) {
        return pos.getX()+","+pos.getY()+","+pos.getZ();
    }

    private static void findChamber(ServerLevel level, BlockPos ore, Block mineral, Set<BlockPos> centers) {
        for (var p : BlockPos.betweenClosed(ore.offset(-3,-3,-3),ore.offset(3,3,3))) {
            double d=p.distSqr(ore);
            if (d<=4 || d>9 || !level.getBlockState(p).is(Blocks.CAVE_AIR)) continue;
            if (centers.contains(p)) return;
            if (chamber(level,p,mineral)>0) { centers.add(p.immutable()); return; }
        }
    }

    // Verify the whole sphere. Three disconnected crystal faces in one room count as one deposit.
    private static int chamber(ServerLevel level, BlockPos center, Block mineral) {
        int count=0;
        for (var p : BlockPos.betweenClosed(center.offset(-3,-3,-3),center.offset(3,3,3))) {
            double d=p.distSqr(center);
            if (d>9) continue;
            var state=level.getBlockState(p);
            if (d<=4) { if (!state.is(Blocks.CAVE_AIR)) return 0; }
            else if (state.is(mineral)) count++;
            else if (!state.is(Blocks.SMOOTH_BASALT)) return 0;
        }
        return count;
    }

    private static boolean eligible(ServerLevel level, int cx, int cz, String target) {
        boolean cloud=target.equals("cloud");
        String region=cloud ? "cloud" : "ruins";
        var hosts=TagKey.create(Registries.BLOCK,ResourceLocation.fromNamespaceAndPath(MOD,"minerals/"+region+"/rock"));
        var biomes=TagKey.create(Registries.BIOME,ResourceLocation.fromNamespaceAndPath(MOD,"minerals/"+region));
        for (int x=cloud?0:4; x<=(cloud?15:11); x++) for (int z=cloud?0:4; z<=(cloud?15:11); z++) {
            for (int y=cloud?-37:-33; y<=(cloud?5:-3); y++) {
                var c=new BlockPos(cx*16+x,y,cz*16+z);
                if (!level.getBiome(c).is(biomes) || (!cloud && !biome(level,c).equals(target))) continue;
                boolean clear=true;
                for (var p : BlockPos.betweenClosed(c.offset(-3,-3,-3),c.offset(3,3,3))) {
                    if (p.distSqr(c)>9) continue;
                    if (!level.getBlockState(p).is(hosts) || !level.getBiome(p).is(biomes) || UndergroundFixtures.reserved(p)) {
                        clear=false; break;
                    }
                }
                if (clear) return true;
            }
        }
        return false;
    }
}
