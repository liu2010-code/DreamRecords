package com.example.examplemod.worldgen.dream;

import com.example.examplemod.DreamGate;
import com.example.examplemod.mineral.DreamDeposit;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32C;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;

/** Compiled only when the worldgen audit init script is enabled. */
@EventBusSubscriber(modid=MODID)
public class WorldAudit {
    static final String[] REGIONS={"cloud","grove","snow","ruins","sky","abyss"};
    static final int[][] CENTERS={{0,0},{180,950},{-900,-1100},{1420,160},{1420,-740},{2410,1050}};
    static final int[][] CHESTS={{72,53,46},{57,55,496},{-386,140,-620},{736,26,57},{1415,202,-554},{1639,-15,724}};
    static final int[][] BIOMES={{0,95,0},{0,80,130},{0,140,-400},{180,105,950},{360,75,950},{480,110,1200},{-900,205,-1100},{-900,145,-1100},{1450,80,160},{1480,75,470},{1450,30,160},{1260,221,-740},{1420,222,-740},{2300,30,1040},{2420,-15,940}};
    static void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
    static void record(String msg){LOGGER.info("DREAM_QA {}",msg);}
    static BlockPos pos(int[] p){return new BlockPos(p[0],p[1],p[2]);}

    @SubscribeEvent public static void run(ServerStartedEvent event) {
        var server=event.getServer();
        try {
            var level=Objects.requireNonNull(server.getLevel(DreamGate.DREAM));
            String phase=Files.readString(Path.of("phase.txt")).strip();
            check(level.getChunkSource().getGenerator() instanceof DreamChunkGenerator,"dream generator");
            check(server.overworld().getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator,"overworld isolation");
            if(phase.equals("replay")) {
                minerals(level);
            } else if(phase.equals("terrain")) {
                terrain(level);
            } else if(phase.equals("generate")) {
                minerals(level);
                terrain(level);
                compareReload(level,true);
            } else if(phase.equals("restart")) {
                compareReload(level,false);
                benchmark(level,400,250,"frontier");
                benchmark(server.overworld(),400,250,"overworld");
                // The new chunks are far outside the original requests. Check their stored biome and substrate.
                var c=level.getChunk(404,254); int x=404*16+8,z=254*16+8;
                var column=new DreamColumn(x,z,level.getChunkSource().randomState());
                check(c.getBlockState(new BlockPos(x,-64,z))==column.at(-64),"frontier foundation");
                check(DreamAtlas.BIOMES.contains(level.getBiome(new BlockPos(x,80,z)).unwrapKey().orElseThrow().location().getPath()),"frontier biome");
            } else if(phase.equals("ticks")) {
                survey = new TickSurvey(level);
                return;
            } else throw new IllegalArgumentException(phase);
            var heap = java.lang.management.ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
            record("heap_end_mib="+(heap.getUsed() >> 20)+" committed_mib="+(heap.getCommitted() >> 20)+" max_mib="+(heap.getMax() >> 20));
            record("PASS "+phase+" "+level.getSeed());
        } catch(Throwable failure) { LOGGER.error("DREAM_QA FAIL",failure); }
        finally { if(survey==null)server.halt(false); }
    }

    // Drive a moving frontier with real tickets while the dedicated server ticks normally.
    private static TickSurvey survey;
    private static final class TickSurvey {
        final ServerLevel level;
        final List<Long> idle=new ArrayList<>(), moving=new ArrayList<>();
        final List<ChunkPos> tickets=new ArrayList<>();
        final List<Long> intervals=new ArrayList<>();
        long previousTime;
        int ticks;
        TickSurvey(ServerLevel level){this.level=level;}
        void update(){
            var server=level.getServer();var chunks=level.getChunkSource();ticks++;
            long now=System.nanoTime();
            if(ticks>100)intervals.add(now-previousTime);
            previousTime=now;
            long nanos=server.getTickTimesNanos()[server.getTickCount()%100];
            if(ticks>20 && ticks<=100)idle.add(nanos);
            if(ticks>100)moving.add(nanos);
            if(ticks>=100 && ticks<260 && ticks%5==0){
                var cp=new ChunkPos(560+(ticks-100)/5,320);
                tickets.add(cp);chunks.addRegionTicket(TicketType.FORCED,cp,2,cp);
            }
            if(ticks<260)return;
            boolean ready=tickets.stream().allMatch(cp->chunks.getChunkNow(cp.x,cp.z)!=null);
            if(!ready && ticks<900)return;
            check(ready,"frontier tickets timed out");latency(idle,"idle_ticks");latency(moving,"exploring_ticks");
            latency(intervals,"tick_intervals");
            record("ticks over_50ms="+moving.stream().filter(n->n>50_000_000L).count()+"/"+moving.size()+" loaded="+tickets.size());
            for(var cp:tickets)chunks.removeRegionTicket(TicketType.FORCED,cp,2,cp);
            record("PASS ticks "+level.getSeed());survey=null;server.halt(false);
        }
    }
    @SubscribeEvent public static void onTick(ServerTickEvent.Post event){
        if(survey!=null)try{survey.update();}catch(Throwable error){LOGGER.error("DREAM_QA FAIL",error);survey=null;event.getServer().halt(false);}
    }

    static void benchmark(ServerLevel level,int cx,int cz,String label){
        var times=new ArrayList<Long>();
        for(int x=0;x<9;x++)for(int z=0;z<9;z++){
            long start=System.nanoTime();level.getChunk(cx+x,cz+z);times.add(System.nanoTime()-start);
        }
        latency(times,label);
    }
    static void latency(List<Long> nanos,String label){
        Collections.sort(nanos);double sum=nanos.stream().mapToDouble(Long::doubleValue).sum()/1e6;
        record(String.format(Locale.ROOT,"time %s n=%d total_ms=%.1f p50_ms=%.2f p95_ms=%.2f max_ms=%.2f",label,nanos.size(),sum,nanos.get(nanos.size()/2)/1e6,nanos.get((int)Math.ceil(nanos.size()*.95)-1)/1e6,nanos.getLast()/1e6));
    }

    static void minerals(ServerLevel level) throws java.io.IOException {
        var deposits=new ArrayList<String>();
        var rules=new HashMap<Block,List<DreamDeposit.Settings>>();
        var features=level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        for(var f:features) if(f.config() instanceof DreamDeposit.Settings s){
            rules.computeIfAbsent(s.ore().getBlock(),unused->new ArrayList<>()).add(s);
            check(!f.place(level.getServer().overworld(),level.getServer().overworld().getChunkSource().getGenerator(),net.minecraft.util.RandomSource.create(1),new BlockPos(0,50,0)),"mineral overworld guard");
        }
        check(rules.size()==12,"12 ores");var seen=new HashSet<Block>();
        for(int i=0;i<REGIONS.length;i++){
            var counts=new TreeMap<String,Integer>();var times=new ArrayList<Long>();
            int radius=i==5?7:5;var p=new BlockPos.MutableBlockPos();
            for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++){
                long start=System.nanoTime();var c=level.getChunk((CENTERS[i][0]>>4)+dx,(CENTERS[i][1]>>4)+dz);times.add(System.nanoTime()-start);
                for(int j=0;j<c.getSectionsCount();j++){
                    var sec=c.getSection(j);if(!sec.maybeHas(s->rules.containsKey(s.getBlock())))continue;
                    for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<16;y++){
                        var block=sec.getBlockState(x,y,z).getBlock();var allowed=rules.get(block);if(allowed==null)continue;
                        p.set(c.getPos().getBlockX(x),c.getSectionYFromSectionIndex(j)*16+y,c.getPos().getBlockZ(z));
                        var biome=level.getBiome(p);check(allowed.stream().anyMatch(s->p.getY()>=s.minY()&&p.getY()<=s.maxY()&&biome.is(s.biomes())),"ore outside biome/height "+block+" "+p);
                        String name=BuiltInRegistries.BLOCK.getKey(block).getPath();
                        counts.merge(name,1,Integer::sum);seen.add(block);
                        deposits.add(p.getX()+","+p.getY()+","+p.getZ()+","+name);
                    }
                }
            }
            record("ores "+REGIONS[i]+" chunks="+times.size()+" "+counts);latency(times,REGIONS[i]);
            if(i==0||i==5){String rare=i==0?"voidstone_ore":"abyss_core_ore";
                int n=counts.getOrDefault(rare,0);check(n>0 && n<times.size()*(i==0?.65:.35),"rare yield "+rare+"="+n);}
        }
        check(seen.size()==12,"missing actual mineral "+seen);
        Files.write(Path.of("deposits.csv"),deposits);
    }

    static void terrain(ServerLevel level){
        var random=level.getChunkSource().randomState();var seen=new HashSet<String>();
        for(int[] xyz:BIOMES){var p=pos(xyz);level.getChunk(p);String name=level.getBiome(p).unwrapKey().orElseThrow().location().getPath();seen.add(name);check(name.equals(DreamAtlas.at(p.getX(),p.getZ()).biome(p.getY())),"biome anchor "+p+" "+name);}
        check(seen.equals(DreamAtlas.BIOMES),"biome coverage "+seen);
        int pairs=0,maxSeam=0,maxInterior=0;String worst="";
        // Include the far watershed folds, the glacier mouth and the edges and interior of both floating landforms.
        for(int[] line:new int[][]{{-1230,-1120,1,0,690},{-1230,-1100,1,0,690},{-250,22,1,0,170},{1420,-1020,0,1,580},{2080,940,1,0,660},{1450,160,1,0,170},{3300,1920,0,1,360},{-2420,-2200,1,0,240}}){
            DreamColumn prev=null;
            for(int j=0;j<line[4];j++){
                int x=line[0]+j*line[2],z=line[1]+j*line[3];var cur=new DreamColumn(x,z,random);
                if(prev!=null){int delta=Math.abs(cur.ground-prev.ground);boolean seam=((line[2]==1?x:z)&15)==0;
                    if(delta>Math.max(maxSeam,maxInterior))worst=x+","+z;
                    if(seam)maxSeam=Math.max(maxSeam,delta);else maxInterior=Math.max(maxInterior,delta);pairs++;}
                if(cur.islandTop>=cur.islandBase){check(cur.islandBase>=-64 && cur.islandTop<320,"island interval");}
                prev=cur;
            }
        }
        // Cross the ice gallery shell all around its eastern mouth (including off-axis points).
        for(int x=-790;x<=-490;x++)for(int z=-1132;z<=-1020;z++){
            var a=new DreamColumn(x,z,random);
            for(int axis=0;axis<2;axis++){
                var b=new DreamColumn(x-(axis==0?1:0),z-(axis==1?1:0),random);
                int d=Math.abs(a.ground-b.ground);boolean seam=((axis==0?x:z)&15)==0;
                if(d>Math.max(maxSeam,maxInterior))worst=x+","+z;
                if(seam)maxSeam=Math.max(maxSeam,d);else maxInterior=Math.max(maxInterior,d);pairs++;
            }
        }
        record("relief pairs="+pairs+" seam_max="+maxSeam+" interior_max="+maxInterior+" worst="+worst);
        check(Math.max(maxSeam,maxInterior)<=15,"abrupt land step "+worst);
        var ledge=new DreamColumn(-235,22,random);check(ledge.islandBase>ledge.ground+1 && ledge.islandTop>ledge.islandBase,"cloud island");
        var tarn=new DreamColumn(1420,-740,random);check(tarn.at(222).is(Blocks.WATER)&&tarn.at(200).isSolid(),"floating lake floor");
        check(new DreamColumn(2420,940,random).at(-64).isAir(),"rift opening");
        // Inspect generated floating terrain and the complete water column below the cloud ledge.
        int waterfall=0,suspended=0,pool=0;var cursor=new BlockPos.MutableBlockPos();
        for(int[] box:new int[][]{{-308,-158,6,36},{1340,1500,-790,-690},{1040,1070,-842,-822}}){
            for(int x=box[0];x<=box[1];x+=2)for(int z=box[2];z<=box[3];z+=2){
                var col=new DreamColumn(x,z,random);var chunk=level.getChunk(x>>4,z>>4);
                if(col.fallTop>col.ground+15 && col.fallBottom==col.ground+1){
                    for(int y=col.fallBottom;y<=col.fallTop;y++)check(chunk.getBlockState(cursor.set(x,y,z)).is(Blocks.WATER),"interrupted waterfall "+cursor);waterfall++;
                }
                if(col.islandBase>col.ground+4 && col.islandTop-col.islandBase>=4){
                    check(!chunk.getBlockState(cursor.set(x,col.islandBase,z)).isAir(),"missing floating base "+cursor);
                    if(col.fallTop<col.ground && col.cavern==null){check(chunk.getBlockState(cursor.set(x,col.islandBase-2,z)).isAir(),"blocked floating gap "+cursor);suspended++;}
                }
                if(col.lakeTop>col.islandTop+1){
                    check(chunk.getBlockState(cursor.set(x,col.islandTop,z)).isSolid() && !chunk.getFluidState(cursor.above()).isEmpty(),"suspended lake leak "+cursor);pool++;
                }
            }
        }
        check(waterfall>0 && suspended>0 && pool>0,"missing float/water geometry");record("floating gap="+suspended+" fall="+waterfall+" lake="+pool);
        for(int k=0;k<CHESTS.length;k++){
            var p=pos(CHESTS[k]);level.getChunk(p);check(level.getBlockEntity(p) instanceof ChestBlockEntity,"no reward at "+p);
            var chest=(ChestBlockEntity)level.getBlockEntity(p);check(chest.getLootTable()!=null && chest.getLootTable().location().getPath().endsWith("/"+REGIONS[k]),"regional reward "+p);
            int air=0,water=0;var q=new BlockPos.MutableBlockPos();
            for(int x=p.getX()-16;x<=p.getX()+16;x++)for(int z=p.getZ()-4;z<=p.getZ()+20;z++){
                var c=level.getChunk(x>>4,z>>4);var col=new DreamColumn(x,z,random);
                for(int y=p.getY()-8;y<p.getY()+16;y++){
                    var block=c.getBlockState(q.set(x,y,z));if(block.isAir())air++;if(block.is(Blocks.WATER))water++;
                    if(((x&15)==0||(z&15)==0)&&col.cavern!=null&&col.at(y).is(Blocks.WATER))check(block.is(Blocks.WATER),"broken cave water seam "+q);
                }
            }
            check(air>1000 && air<17000,"cavity volume at "+p);if(k<3)check(water>100,"dry basin "+p);
            record("cave "+REGIONS[k]+" air="+air+" water="+water);
        }
    }

    static void compareReload(ServerLevel level,boolean write) throws Exception {
        var lines=new ArrayList<String>();
        for(int[] xyz:CHESTS){var p=pos(xyz);
            for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){
                var c=level.getChunk((p.getX()>>4)+x,(p.getZ()>>4)+z);lines.add(c.getPos()+" "+fingerprint(c));}
            var chest=(ChestBlockEntity)level.getBlockEntity(p);lines.add(p+" "+chest.getLootTable()+" "+chest.getLootTableSeed());
        }
        Path file=Path.of("snapshot.txt");if(write)Files.write(file,lines);else check(Files.readAllLines(file).equals(lines),"saved blocks/biomes/chests changed");
        record("snapshot chunks=54 chests=6");
    }
    static long fingerprint(LevelChunk c){
        var crc=new CRC32C();var row=new byte[64];
        for(var section:c.getSections()){
            for(int y=0;y<16;y++)for(int z=0;z<16;z++){
                for(int x=0;x<16;x++){int id=Block.getId(section.getBlockState(x,y,z));for(int j=0;j<4;j++)row[4*x+j]=(byte)(id>>>(8*j));}crc.update(row);}
            for(int x=0;x<4;x++)for(int y=0;y<4;y++)for(int z=0;z<4;z++)crc.update(section.getNoiseBiome(x,y,z).unwrapKey().orElseThrow().location().toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        return crc.getValue();
    }
}
