package survivalqa;

import java.nio.file.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

// Only runs on a temporary instance prepared by run.py. No input queue or idle automation.
@EventBusSubscriber(modid="survivalqa", value=Dist.CLIENT)
public class Walk {
    static final boolean enabled = Files.isRegularFile(Path.of("probe.flag"));
    static final boolean legacy = Files.isRegularFile(Path.of("legacy.flag"));
    static int t, age, replies, slot, finish;
    static boolean forward, stopped;
    static long sent;
    static String first;
    static void release(Minecraft m) {
        if (forward) m.options.keyUp.setDown(false);
        forward=false;
    }
    static void stop(Minecraft m,String why) {
        release(m);
        stopped=true;
        System.out.println("PROBE stop="+why+" forward="+m.options.keyUp.isDown());
        m.stop();
    }
    static void query(Minecraft m,String phase) {
        Timings.phase=phase;
        sent=System.nanoTime();
        System.out.println("PROBE "+phase+" "+m.player.position());
        m.player.connection.sendCommand(phase.equals("cached") ? "mengxu locate guandi_temple" : "mengxu locate");
    }
    @SubscribeEvent public static void chat(ClientChatReceivedEvent e) {
        if(!enabled || stopped || sent==0) return;
        String line=e.getMessage().getString();
        if(line.contains("寻址中断") || line.contains("附近没有查到")){stop(Minecraft.getInstance(),line);return;}
        if(line.contains("已核对")) System.out.println("PROBE "+line);
        if(!line.contains(" · X ") || !line.contains("  Z ")) return;
        System.out.println("PROBE reply="+line+" ms="+(System.nanoTime()-sent)/1000000);
        if(++replies==1) first=line;
        else if(!first.equals(line)) {stop(Minecraft.getInstance(),"mismatch");return;}
        sent=0;
        finish=t+15;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e) throws Exception {
        if(!enabled || stopped) return;
        var m=Minecraft.getInstance();
        if(++age>8500){stop(m,"timeout");return;}
        if(t==0 && m.screen instanceof BackupConfirmScreen confirm) {
            for(var w:confirm.children()) if(w instanceof Button b && b.getMessage().equals(Component.translatable("selectWorld.backupJoinSkipButton"))) {b.onPress();return;}
        }
        var p=m.player;
        if(legacy && (m.screen instanceof com.example.examplemod.relic.RelicScreen
                || m.screen instanceof com.example.examplemod.technique.TechniqueScreen)) {
            if(p==null || !p.isAlive() || p.getInventory().selected!=slot){stop(m,"legacy state changed");return;}
            legacyTick(m,++t);
            return;
        }
        if(p==null || m.getSingleplayerServer()==null || m.level==null || m.screen!=null){
            if(t>0) stop(m,"unexpected screen or disconnect");
            return;
        }
        if(t==0) slot=p.getInventory().selected;
        var o=m.options;
        if(!p.isAlive() || m.gameMode.getPlayerMode()!=GameType.SURVIVAL || slot!=p.getInventory().selected ||
                o.keyUp.isDown()!=forward || o.keyDown.isDown() || o.keyRight.isDown() || o.keyLeft.isDown() ||
                o.keyJump.isDown() || o.keyShift.isDown() || o.keyAttack.isDown() || o.keyUse.isDown()) {
            stop(m,"input or state conflict, alive="+p.isAlive()+" selected="+p.getInventory().selected+" expected="+slot);return;
        }
        ++t;
        if(legacy){legacyTick(m,t);return;}
        if(t==50){p.connection.sendCommand("mengxu");Timings.phase="idle";System.out.println("PROBE idle "+p.position()+" "+m.gameMode.getPlayerMode());}
        if(t==100){Timings.phase="walk";forward=true;o.keyUp.setDown(true);}
        if(t==125){release(m);System.out.println("PROBE release "+p.position());Timings.phase="settle";}
        if(t==150) query(m,"cold");
        if(t==finish){
            try(var im=Screenshot.takeScreenshot(m.getMainRenderTarget())){im.writeToFile(Path.of(Timings.phase+".png"));}
            if(replies==1) query(m,"cached"); else stop(m,"complete");
        }
    }

    static void photo(Minecraft m, String name) throws Exception {
        try(var im=Screenshot.takeScreenshot(m.getMainRenderTarget())){im.writeToFile(Path.of(name+".png"));}
    }
    static void legacyTick(Minecraft m, int tick) throws Exception {
        var p=m.player;
        if(tick==40 || tick==150) {
            var c=com.example.examplemod.cultivation.Cultivation.get(p);
            System.out.println("LEGACY "+p.getUUID()+" "+m.gameMode.getPlayerMode()+" "+p.position()+" "+c.rank().id()+" xp="+c.experience()+" qi="+c.qi());
        }
        if(tick==40) p.connection.sendCommand("mengxu");
        if(tick==50) p.connection.sendCommand("mengxu death");
        if(tick==65) photo(m,"journal");
        if(tick==70) m.setScreen(new com.example.examplemod.relic.RelicScreen(null));
        if(tick==80 && m.screen!=null) {
            for(var w:m.screen.children()) if(w instanceof Button b && b.getMessage().getString().equals("全部法宝")) {b.onPress();break;}
        }
        if(tick==90 && m.screen!=null) {
            for(var w:m.screen.children()) if(w instanceof Button b && b.getMessage().getString().equals("培养")) {
                System.out.println("LEGACY trainActive="+b.active+" tooltip="+b.getTooltip().toCharSequence(m).size());
                m.screen.setFocused(b);
                m.setLastInputType(net.minecraft.client.InputType.KEYBOARD_TAB);
            }
        }
        if(tick==101){photo(m,"relic");m.setScreen(null);}
        if(tick==110) m.setScreen(new com.example.examplemod.technique.TechniqueScreen(null));
        if(tick==120 && m.screen!=null) {
            for(var w:m.screen.children()) if(w instanceof Button b && b.getMessage().getString().contains("紫霆指")) {b.onPress();break;}
        }
        if(tick==130){photo(m,"technique");m.setScreen(null);}
        if(tick==150) stop(m,"complete");
    }
}
