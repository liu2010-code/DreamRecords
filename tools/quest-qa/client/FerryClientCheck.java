package com.example.examplemod.quest;

import com.example.examplemod.DreamGate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.nio.file.*;

@EventBusSubscriber(modid="dreamingofvisitingcoraltrees",value=Dist.CLIENT)
public class FerryClientCheck {
    private static int frames, state;
    private static final SceneTrial[] CHAPTERS={SceneTrial.SLEEVE,SceneTrial.STARS,SceneTrial.SEAL,SceneTrial.ROSTER,SceneTrial.WAVE3};
    private static int chapter;
    private static boolean captured;
    private static volatile boolean verified;
    @SubscribeEvent public static void tick(ClientTickEvent.Post e) throws Exception {
        var mc=Minecraft.getInstance();
        if (++frames>2400) { Files.writeString(Path.of("result.txt"),"FAIL timeout "+state); mc.stop(); return; }
        if (mc.screen instanceof BackupConfirmScreen confirm) for (var entry:confirm.children())
            if (entry instanceof Button b && b.getMessage().equals(Component.translatable("selectWorld.backupJoinSkipButton"))) {
                b.onPress(); return;
            }
        if (mc.player==null || mc.getSingleplayerServer()==null || mc.level==null) return;
        if (state==0) {
            var id=mc.player.getUUID(); var server=mc.getSingleplayerServer();
            server.execute(()->{
                var p=server.getPlayerList().getPlayer(id); var b=Ledger.of(p);
                b.tag.putString("M01","done"); b.tag.putString("M02","done");
                var dream=server.getLevel(DreamGate.DREAM); dream.getChunk(1,0); dream.setDayTime(1000);
                p.setGameMode(GameType.CREATIVE); p.teleportTo(dream,17.5,94,4.5,180,5);
                FerryActor.appear(p,b);
            });
            state++; return;
        }
        if (!mc.level.dimension().equals(DreamGate.DREAM)) return;
        if (state<=2 && mc.level.getEntitiesOfClass(FerryActor.class,new AABB(mc.player.blockPosition()).inflate(15)).size()!=2) return;
        if(state==1) {
            mc.player.connection.sendCommand("mengxu");
            mc.setScreen(new ChatScreen(""));
            state++; frames=0;
        } else if(state==2 && frames>30) {
            try(var shot=Screenshot.takeScreenshot(mc.getMainRenderTarget())) { shot.writeToFile(Path.of("ferry.png")); }
            mc.setScreen(null);
            state++; frames=0;
        } else if (state==3) {
            SceneTrial trial=CHAPTERS[chapter];
            var id=mc.player.getUUID(); var server=mc.getSingleplayerServer();
            server.execute(()->{
                var p=server.getPlayerList().getPlayer(id); var b=Ledger.of(p);
                var q=Story.ALL.get(trial.quest);
                for(String prerequisite:q.needs()) b.tag.putString(prerequisite,"done");
                b.tag.putString(q.id(),trial.node);
                if(trial==SceneTrial.STARS) b.choose("M05","master","tianyan");
                var place=b.current(q).place(); var level=p.serverLevel();
                level.getChunk(place.x>>4,place.z>>4);
                Vec3 safe=StoryTravel.landing(p,level,place.point(level));
                if(safe==null) throw new AssertionError(place.name);
                p.teleportTo(safe.x,safe.y,safe.z);
                StoryActions.act(p,q.id(),trial.node,trial.reply);
            });
            captured=false; state++; frames=0;
        } else if(state==4 && mc.screen instanceof TrialScreen screen && frames%12==0) {
            var menu=screen.getMenu(); var trial=CHAPTERS[chapter];
            if(menu.trial()!=trial) return;
            if(!captured) {
                try(var shot=Screenshot.takeScreenshot(mc.getMainRenderTarget())) { shot.writeToFile(Path.of("chapter-"+(chapter+1)+".png")); }
                captured=true;
            }
            int key=trial.mode==SceneTrial.Mode.ALIGN && menu.offset()!=0 ? (menu.offset()>0 ? 0 : 1) : trial.expected(menu.stage());
            String label=trial.labels(menu.stage()).get(key);
            for(var child:screen.children()) if(child instanceof Button button && button.active && button.getMessage().getString().equals(label)) {
                boolean last=menu.stage()+1==trial.prompts.size() && key==trial.expected(menu.stage());
                button.onPress();
                if(last) { state++; frames=0; }
                break;
            }
        } else if(state==5 && !(mc.screen instanceof TrialScreen)) {
            var server=mc.getSingleplayerServer(); var id=mc.player.getUUID(); var trial=CHAPTERS[chapter];
            server.execute(()->{
                var p=server.getPlayerList().getPlayer(id);
                verified=trial.reply.equals(Ledger.of(p).choice(trial.quest,trial.node));
            });
            state++; frames=0;
        } else if(state==6 && verified) {
            verified=false;
            if(++chapter==CHAPTERS.length) {
                Files.writeString(Path.of("result.txt"),"PASS five chapter screens completed through client buttons and server checkpoints");
                mc.stop();
            } else { state=3; frames=0; }
        }
    }
}

