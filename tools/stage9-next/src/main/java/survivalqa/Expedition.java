package survivalqa;
import com.example.examplemod.cloudcompass.CompassSite;
import com.example.examplemod.heritage.Journal;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.*;
import java.util.regex.*;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
@Mod("survivalqa")
public class Expedition {
    static class Visitor extends ServerPlayer {
        CompassSite target;
        ChunkPos answer;
        String failure;
        int replies;
        Visitor(ServerLevel l, GameProfile profile, CommonListenerCookie cookie){super(l.getServer(),l,profile,cookie.clientInformation());}
        @Override public void sendSystemMessage(Component msg){
            super.sendSystemMessage(msg);
            String line=msg.getString();
            if(line.contains("中断")||line.contains("附近没有")||line.contains("无法寻址")) failure=line;
            Matcher match=Pattern.compile(" · X (-?\\d+)  Z (-?\\d+)").matcher(line);
            if(!match.find())return;
            if(target==null || !line.startsWith(Component.translatable(target.nameKey()).getString()))failure="owner mismatch";
            answer=new ChunkPos(Integer.parseInt(match.group(1))>>4,Integer.parseInt(match.group(2))>>4);
            System.out.println("REPLY "+getUUID()+" "+target+" "+answer+" #"+(++replies));
        }
    }
    int ticks;
    long last,max;
    final List<Visitor> people=new ArrayList<>();
    Visitor retired;
    Visitor join(ServerLevel l,GameProfile profile, CompassSite site)throws Exception{
        var cookie=CommonListenerCookie.createInitial(profile,false);
        var v=new Visitor(l,profile,cookie);
        var c=new Connection(PacketFlow.SERVERBOUND);new EmbeddedChannel(c);NetworkRegistry.configureMockConnection(c);
        l.getServer().getPlayerList().placeNewPlayer(c,v,cookie);
        v.target=site;people.add(v);
        var dispatcher=v.server.getCommands().getDispatcher();
        int ok=dispatcher.execute("mengxu locate "+site.path,v.createCommandSourceStack());
        if(ok!=1)throw new AssertionError("request rejected");
        System.out.println("QUERY ticks="+ticks+" "+v.getUUID()+" "+site+" "+v.position());return v;
    }
    public Expedition(){NeoForge.EVENT_BUS.addListener(this::tick);}
    void tick(ServerTickEvent.Post e){
        var server=e.getServer();if(!server.isDedicatedServer()||!java.nio.file.Files.exists(java.nio.file.Path.of("survey.flag")))return;
        var l=server.overworld();var list=server.getPlayerList();
        try{
            long now=System.nanoTime();if(ticks>2)max=Math.max(max,(now-last)/1000000);last=now;
            if(++ticks==1){
                for(var site:CompassSite.ALL)join(l,new GameProfile(UUID.randomUUID(),"User"+site.ordinal()),site);
                retired=join(l,new GameProfile(UUID.randomUUID(),"Retry"),CompassSite.GUANDI);
                if(server.getCommands().getDispatcher().execute("mengxu locate caoan",retired.createCommandSourceStack())!=0)throw new AssertionError("duplicate accepted");
                System.out.println("DUPLICATE rejected");
            }
            if(ticks==6){list.remove(retired);people.remove(retired);System.out.println("REMOVED "+retired.getUUID());}
            if(ticks==(java.nio.file.Files.readString(java.nio.file.Path.of("survey.flag")).startsWith("fast")?6:22))join(l,retired.getGameProfile(),CompassSite.KAIYUAN);
            if(ticks%400==0)System.out.println("SURVEY ticks="+ticks+" answers="+people.stream().filter(v->v.answer!=null).count()+" maxGapMs="+max);
            if(ticks<22||ticks<11000&&people.stream().anyMatch(v->v.answer==null&&v.failure==null))return;
            boolean pass=retired.replies==0;
            for(var v:people){
                var book=Journal.pages(v).getCompound("DreamVoyage");
                boolean intact=!book.contains("firstAnchor")&&!book.contains("M01");
                boolean valid=false;
                if(v.answer!=null){var chunk=l.getChunk(v.answer.x,v.answer.z,ChunkStatus.STRUCTURE_STARTS,true);
                    var structure=l.registryAccess().registryOrThrow(Registries.STRUCTURE).get(v.target.key);
                    var start=chunk.getStartForStructure(structure);valid=start!=null&&start.isValid();}
                System.out.println("RESULT "+v.getUUID()+" "+v.target+" pos="+v.answer+" count="+v.replies+" start="+valid+" intact="+intact+" reason="+v.failure);
                pass&=valid&&v.replies==1&&intact&&v.failure==null;
            }
            System.out.println("SURVEY "+(pass?"PASS":"INCOMPLETE")+" ticks="+ticks+" maxGapMs="+max+" retiredReplies="+retired.replies);
            for(var v:people)list.remove(v);server.halt(false);
        }catch(Throwable ex){ex.printStackTrace();System.out.println("SURVEY FAIL");server.halt(false);}
    }
}
