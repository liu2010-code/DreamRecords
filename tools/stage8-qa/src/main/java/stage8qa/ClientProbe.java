package stage8qa;
import static stage8qa.Probe.*;
import com.example.examplemod.DreamGate;
import com.example.examplemod.arts.Arts;
import com.example.examplemod.heritage.Journal;
import com.example.examplemod.storage.*;
import com.example.examplemod.worldgen.dream.SpiritVein;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid="stage8qa",value=Dist.CLIENT)
public class ClientProbe {
    static volatile int state;
    static int ticks,frames;
    static final boolean write=phase.equals("write");
    static void fail(Throwable t){log("FAIL state="+state+" "+t);t.printStackTrace();state=9;}
    static int command(ServerPlayer p,String cmd)throws Exception{
        return p.server.getCommands().getDispatcher().execute(cmd,p.createCommandSourceStack());
    }
    static void enter(ServerPlayer p)throws Exception{
        var s=p.server;var d=s.getLevel(DreamGate.DREAM);var inv=p.getInventory();
        check(s.isSingleplayerOwner(p.getGameProfile()),"owner");
        var reserve=s.getWorldPath(LevelResource.ROOT).resolve("data/dreamingofvisitingcoraltrees_veins/"+core.asLong()+"/reserve.dat");
        var raw=Arts.mineral("raw_cloudstone");
        var node=SpiritVein.readCore(d.registryAccess(),core,d.getBlockState(core));
        if(write){
            check(Files.notExists(reserve)&&inv.countItem(raw)==0,"unclean seed");
            p.setGameMode(GameType.SURVIVAL);
            Journal.pages(p).putString("Stage8",combo);
            inv.setItem(9,StorageRings.TIDE_RING.toStack());
        }else{
            check(p.serverLevel()==d && combo.equals(Journal.pages(p).getString("Stage8")),"restore dimension or journal");
            check(inv.countItem(raw)==1 && inv.countItem(StorageRings.TIDE_RING.get())==1,"restore inventory");
            check(Files.readString(reserve).split(" ")[4].equals("108"),"restore reserve");
        }
        d.setBlockAndUpdate(core.above(),Blocks.AIR.defaultBlockState());
        d.setBlockAndUpdate(core.above(2),Blocks.AIR.defaultBlockState());
        p.teleportTo(d,-54.5,49,-82.5,0,90);p.setShiftKeyDown(true);p.setOnGround(true);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.AMETHYST_SHARD));
        check(command(p,"specialquest status")==1 && command(p,"lingmai")==1,"status");
        check(command(p,"lingmai collect")==1,"real collect "+p.pick(4.5,1,false));
        p.setShiftKeyDown(false);
        var record=Files.readString(reserve);
        check(record.split(" ")[4].equals(write?"108":"96") && inv.countItem(raw)==(write?1:2),"draw balance");
        log("DRAW owner="+p.getUUID()+" journal="+Journal.pages(p).getString("Stage8")+" specialquest=1 node="+node+" reserve="+record+" ore="+inv.countItem(raw));
        d.setDayTime(1000);
        int y=d.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,-55,-83);
        p.teleportTo(d,-54.5,y+1,-82.5,180,12);
        state=2;
    }
    static void ring(ServerPlayer p)throws Exception{
        check(RingItem.open(p,9),"open");
        var key=p.getInventory().getItem(9).get(StorageRings.KEY.get()).id();
        var file=Path.of("identity.txt");String expected=p.getUUID()+" "+key;
        if(write){
            Files.writeString(file,expected,StandardOpenOption.CREATE_NEW);
            p.containerMenu.getSlot(3).set(new ItemStack(Items.EMERALD,23));
            p.closeContainer();check(RingItem.open(p,9),"reopen");
        }
        check(expected.equals(Files.readString(file)),"identity");
        var cargo=p.containerMenu.getSlot(3).getItem();
        check(cargo.is(Items.EMERALD)&&cargo.getCount()==23&&p.getInventory().countItem(Items.EMERALD)==0,"vault");
        log("SERVER ring owner/key="+expected+" slot3="+cargo);state=4;
    }
    static void shot(Minecraft mc,String name)throws Exception{
        try(var img=Screenshot.takeScreenshot(mc.getMainRenderTarget())){img.writeToFile(Path.of(phase+"-"+name+".png"));}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();
        try{
            if(state==9){mc.stop();return;}
            if(++ticks>1800)throw new AssertionError("timeout "+mc.screen);
            if(mc.screen instanceof BackupConfirmScreen confirm)for(var w:confirm.children())
                if(w instanceof Button b && b.getMessage().equals(Component.translatable("selectWorld.backupJoinSkipButton"))){b.onPress();return;}
            var s=mc.getSingleplayerServer();if(s==null||mc.player==null||mc.level==null)return;
            var id=mc.player.getUUID();
            if(state==0&&mc.screen==null){state=1;s.execute(()->{try{enter(s.getPlayerList().getPlayer(id));}catch(Throwable t){fail(t);}});}
            else if(state==2&&mc.screen==null&&mc.level.dimension().equals(DreamGate.DREAM)&&mc.level.hasChunkAt(core)&&mc.level.getBlockState(core).is(SpiritVein.CORE.get())&&++frames>60){
                log("CLIENT dimension="+mc.level.dimension().location()+" pos="+mc.player.blockPosition()+" core="+mc.level.getBlockState(core));
                shot(mc,"dream");frames=0;state=3;s.execute(()->{try{ring(s.getPlayerList().getPlayer(id));}catch(Throwable t){fail(t);}});
            }else if(state==4&&mc.screen instanceof RingScreen screen){
                var stack=screen.getMenu().getSlot(3).getItem();
                if(!stack.is(Items.EMERALD)||stack.getCount()!=23||++frames<12)return;
                shot(mc,"ring");log("CLIENT RingScreen slot3="+stack);state=5;
                s.execute(()->{try{var p=s.getPlayerList().getPlayer(id);p.closeContainer();s.saveEverything(false,true,true);log("PASS");state=9;}catch(Throwable t){fail(t);}});
            }
        }catch(Throwable t){fail(t);}
    }
}
