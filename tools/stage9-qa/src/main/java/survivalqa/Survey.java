package survivalqa;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.nio.file.*;
@Mod("survivalqa")
public class Survey {
    public Survey(){NeoForge.EVENT_BUS.addListener(this::ready);}
    int batch;
    void ready(ServerStartedEvent e){if(e.getServer().isDedicatedServer())NeoForge.EVENT_BUS.addListener(this::scan);}
    void scan(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e){
        var s=e.getServer();if(!s.isDedicatedServer())return;
        boolean finish=true;try{
            var l=s.overworld(); var r=l.registryAccess(); var g=l.getChunkSource().getGenerator();
            if(Files.exists(Path.of("survey"))){
                var id=ResourceLocation.parse("dreamingofvisitingcoraltrees:kaiyuan_temple");
                var st=r.registryOrThrow(Registries.STRUCTURE).get(id);
                var pl=(RandomSpreadStructurePlacement)r.registryOrThrow(Registries.STRUCTURE_SET).get(id).placement();
                int n=0;
                for(long i=1+batch*20;i<=20+batch*20&&n<1;i++){long seed=i*53237037187L;
                    var cp=pl.getPotentialStructureChunk(seed,0,0); if(cp.x>7||cp.z>7) continue;
                    var rs=RandomState.create(((NoiseBasedChunkGenerator)g).generatorSettings().value(),r.lookupOrThrow(Registries.NOISE),seed);
                    {
                    if(batch<80)System.out.println("SAMPLE "+seed+" "+cp+" "+g.getBiomeSource().getNoiseBiome(cp.x*4,16,cp.z*4,rs.sampler()).unwrapKey().orElseThrow().location()+" height="+g.getBaseHeight(cp.x*16,cp.z*16,Heightmap.Types.OCEAN_FLOOR_WG,l,rs));
                    var start=st.generate(r,g,g.getBiomeSource(),rs,l.getStructureManager(),seed,cp,0,l,st.biomes()::contains);
                    if(start.isValid()){
                        var spawn=rs.sampler().findSpawnPosition();System.out.println("CANDIDATE "+seed+" spawn="+spawn+" site="+start.getBoundingBox());
                        if(spawn.distManhattan(cp.getMiddleBlockPosition(0))<145 && pl.isStructureChunk(net.minecraft.world.level.chunk.ChunkGeneratorStructureState.createForNormal(rs,seed,g.getBiomeSource(),r.registryOrThrow(Registries.STRUCTURE_SET).asLookup()),cp.x,cp.z)){System.out.println("SELECT "+seed);n++;}
                        }
                    }
                }
            if(++batch%10==0)System.out.println("batch="+batch);finish=n>0||batch>=400;
            }else System.out.println("NEW_WORLD seed="+l.getSeed()+" spawn="+l.getSharedSpawnPos()+" mode="+s.getDefaultGameType()+" players="+s.getPlayerCount());
        }finally{if(finish)s.halt(false);}
    }
}




