package stage8qa;
import com.example.examplemod.DreamGate;
import com.example.examplemod.storage.*;
import com.example.examplemod.worldgen.dream.SpiritVein;
import com.example.examplemod.gametest.GameTestPlayers;
import com.mojang.authlib.GameProfile;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.*;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

@Mod("stage8qa")
public class Probe {
    static final String phase=System.getProperty("stage8.phase"), combo=System.getProperty("stage8.combo");
    static final BlockPos core=new BlockPos(-55,48,-83);
    static void check(boolean ok,String why){ if(!ok)throw new AssertionError(why); }
    static void log(String s){ System.out.println("S8 "+combo+" "+phase+" "+s); }
    public Probe() throws Exception {
        var list=ModList.get();
        var file=list.getModFileById("dreamingofvisitingcoraltrees").getFile().getFilePath().toRealPath();
        var hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
        log("SOURCE "+file+" sha256="+hash+" mods="+list.getMods().stream().map(m->m.getModId()+"@"+m.getVersion()).toList());
        check(hash.equals(System.getProperty("stage8.hash")) && file.getParent().equals(Path.of("mods").toRealPath()),"wrong binary");
        for(String id:List.of("curios","jade"))check(list.isLoaded(id)==(combo.equals("both")||combo.equals(id)),id);
        if(phase.equals("new")||phase.equals("legacy"))NeoForge.EVENT_BUS.addListener(this::start);
    }
    void start(ServerStartedEvent e){
        var s=e.getServer();
        try{
            var d=s.getLevel(DreamGate.DREAM);check(d!=null,"missing dream");
            if(phase.equals("legacy")){
                var p=GameTestPlayers.join(s.overworld(),new GameProfile(UUID.fromString("54f70ad1-199e-35bf-a792-9daa3055c265"),"VerifyA"));
                check(RingItem.open(p,9),"open old ring");
                var key=p.getInventory().getItem(9).get(StorageRings.KEY.get()).id();
                var slot=p.containerMenu.getSlot(3).getItem();
                log("LEGACY key="+key+" cargo="+slot+" bag="+p.getInventory().countItem(Items.EMERALD));
                check(key.toString().equals("c3e62dd0-3874-4c20-b47a-3599824162c7")&&slot.is(Items.EMERALD)&&slot.getCount()==23&&p.getInventory().countItem(Items.EMERALD)==0,"old balance");
                p.closeContainer();s.getPlayerList().remove(p);
            }else{
                var c=d.getChunkAt(core);var node=SpiritVein.readCore(d.registryAccess(),core,d.getBlockState(core));
                log("GENERATED seed="+d.getSeed()+" chunk="+c.getPos()+" dimension="+d.dimension().location()+" core="+node);
                check(d.getSeed()==61027 && node.grade()==SpiritVein.Grade.COMMON,"wrong generation");
            }
            s.saveEverything(false,true,true);log("PASS");
        }catch(Throwable t){ log("FAIL "+t);t.printStackTrace(); }finally{s.halt(false);}
    }
}
