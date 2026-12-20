package survivalqa;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import com.example.examplemod.cultivation.Cultivation;
import java.nio.file.*;
import java.util.*;
@EventBusSubscriber(modid="survivalqa",value=Dist.CLIENT)
public class Walk {
    static final Path ROUTE=Path.of("route.flag");
    static final boolean enabled=Files.exists(ROUTE);
    static boolean stopping,digging,offer,found;
    static int frames,changes;
    static String snapshot;
    @SubscribeEvent public static void render(net.neoforged.neoforge.client.event.ScreenEvent.Render.Post event)throws Exception {
        if(!enabled || !(event.getScreen() instanceof com.example.examplemod.quest.TrialScreen trial))return;
        var buttons=trial.children().stream().filter(w->w instanceof Button b && b.visible).map(w->(Button)w).toList();
        String text=buttons.stream().map(b->b.getMessage().getString()+"="+b.active).toList().toString();
        ++frames;
        if(!text.equals(snapshot)){
            snapshot=text;msg("UI_CHANGE frame="+frames+" labels="+Base64.getEncoder().encodeToString(text.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
            event.getGuiGraphics().flush();photo(Minecraft.getInstance(),"frame"+(++changes));
        }
        if(trial.getTitle().getString().contains("骑缝印") && !buttons.isEmpty() && !(buttons.size()==3 && text.contains("左移") && text.contains("右移") && (text.contains("合印")||text.contains("读交班令"))))throw new AssertionError("wrong seal controls "+text);
    }
    static int t,wait,still,scene,stage;static double gx=68,gz=-16;
    static void msg(String text){System.out.println("WALK "+t+" "+text);}
    static void action(Minecraft m,String act){msg("action="+act);m.player.connection.sendCommand(act);}
    static void advance(Minecraft m){release(m);report(m);path.clear();stage++;scene=0;still=0;trapped=0;msg("stage="+stage);}
static String run="walk";static Vec3 last;static BlockPos tree; static boolean started;
    static void photo(Minecraft m,String name)throws Exception{try(var im=Screenshot.takeScreenshot(m.getMainRenderTarget())){im.writeToFile(Path.of(run+"-"+name+".png"));}}
    static void report(Minecraft m){var p=m.player;var c=Cultivation.get(p);System.out.println("S9 tick="+t+" mode="+m.gameMode.getPlayerMode()+" player="+p.getUUID()+" pos="+p.blockPosition()+" dim="+p.level().dimension().location()+" rank="+c.rank().id()+" xp="+c.experience()+" qi="+c.qi()+" health="+p.getHealth()+" food="+p.getFoodData().getFoodLevel()+" bag="+p.getInventory().items.stream().filter(x->!x.isEmpty()).toList()+" hit="+m.hitResult);}
    static void look(Minecraft m,Vec3 pos){var p=m.player;var delta=pos.subtract(p.getEyePosition());p.setYRot((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));p.setXRot((float)-Math.toDegrees(Math.atan2(delta.y,delta.horizontalDistance())));}
    static void release(Minecraft m){var o=m.options;if(digging){o.keyAttack.setDown(false);digging=false;}o.keyUp.setDown(false);o.keyJump.setDown(false);o.keyShift.setDown(false);o.keyUse.setDown(false);}
    @SubscribeEvent public static void hurt(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post e) {
        if (enabled && e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p)
            msg("DAMAGE "+p.getUUID()+" source="+e.getSource().getMsgId()+" amount="+e.getNewDamage()+" coords="+p.blockPosition());
    }
    @SubscribeEvent public static void notice(net.neoforged.neoforge.client.event.ClientChatReceivedEvent e){
        if(enabled && e.getMessage().getString().contains("从原处扩查"))offer=true;
        if(enabled && e.getMessage().getString().contains("到外庭寻找讲述者"))found=true;
        if(enabled)System.out.println("NOTICE "+t+" "+java.util.Base64.getEncoder().encodeToString(e.getMessage().getString().getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e)throws Exception{
        if(!enabled||stopping)return;
        var m=Minecraft.getInstance();if(++wait>45000){release(m);m.stop();return;}
        if(m.screen instanceof BackupConfirmScreen confirm)for(var w:confirm.children())if(w instanceof Button b&&b.getMessage().equals(Component.translatable("selectWorld.backupJoinSkipButton"))){b.onPress();return;}
        var p=m.player;if(p==null||m.getSingleplayerServer()==null||m.level==null)return;
        if(!started){
            var route=Files.readAllLines(ROUTE);run=route.getFirst();
            for(String l:route.get(1).split(";"))if(!l.isBlank())queue.add(l.strip());
            started=true;
            System.out.println("MODS "+net.neoforged.fml.ModList.get().getMods().stream().map(v->v.getModId()+"@"+v.getVersion()).toList());
        }
        ++t;var o=m.options;
        if(t==1||t%200==0)report(m);
        if(run.startsWith("rebirth") && t<200 && (!p.isAlive() || m.screen instanceof net.minecraft.client.gui.screens.DeathScreen)) {
            if(m.screen instanceof net.minecraft.client.gui.screens.DeathScreen death)for(var w:death.children())if(w instanceof Button b && b.active && b.getMessage().equals(Component.translatable("deathScreen.respawn"))){photo(m,"death");msg("RESPAWN");b.onPress();break;}
            return;
        }
        if (run.startsWith("road") && p.isAlive() && m.gameMode.getPlayerMode()==GameType.SURVIVAL && !p.isPassenger() && p.isInWater()) {
            if(t%15==1 && p.getHealth()<19 && Cultivation.get(p).qi()>=12)action(m,"cultivation use mend");
            o.keyJump.setDown(true);o.keyUp.setDown(true);o.keyUse.setDown(false);p.setXRot(-28);
            if(!queue.isEmpty() && queue.peek().startsWith("fly ")) {
                var course=queue.peek().split(" ");
                p.setYRot((float)Math.toDegrees(Math.atan2(p.getX()-Double.parseDouble(course[1]),Double.parseDouble(course[2])-p.getZ())));
            }else p.setYRot(-156.5f);
            if(t%100==0)msg("SWIM air="+p.getAirSupply());
            if(p.getHealth()<7||t%180==0&&p.getAirSupply()<0){report(m);release(m);stopping=true;m.stop();}
            flightPhase=0;phaseTime=0;return;
        }
        if(run.startsWith("road")){o.keyJump.setDown(false);o.keyUp.setDown(false);}
        if((run.startsWith("rescue")||run.startsWith("recover")) && t<=40 && p.isAlive() && m.gameMode.getPlayerMode()==GameType.SURVIVAL){
            if(t==1||t==6||t==12||t==19)action(m,"cultivation use mend");
            if(run.startsWith("rescue") && (t==3||t==14||t==23||t==32)){if(p.level().dimension()!=net.minecraft.world.level.Level.OVERWORLD && p.onGround())action(m,"mengxu travel");}
            if(t==26)report(m);return;
        }
        if(!p.isAlive()||m.gameMode.getPlayerMode()!=GameType.SURVIVAL||!p.getUUID().toString().equals("cbb742cf-f623-3abf-becf-74c4b0ee719d")||p.getHealth()<7
             ||o.keyRight.isDown()||o.keyDown.isDown()||o.keyLeft.isDown()||o.keyAttack.isDown()&&!digging){
            msg("ABORT input or player state");report(m);photo(m,"stop");release(m);stopping=true;m.stop();return;}
        if(t<55)return;
        if(queue.isEmpty()){msg("HALT empty");release(m);report(m);stopping=true;m.stop();return;}
        if(m.screen!=null && !(m.screen instanceof com.example.examplemod.quest.TrialScreen || m.screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen || m.screen instanceof com.example.examplemod.relic.RelicScreen || m.screen instanceof net.minecraft.client.gui.screens.ReceivingLevelScreen || m.screen instanceof net.minecraft.client.gui.screens.inventory.DispenserScreen || m.screen instanceof com.example.examplemod.storage.RingScreen || m.screen instanceof net.minecraft.client.gui.screens.inventory.CraftingScreen)){
            msg("ABORT unexpected screen "+m.screen);release(m);photo(m,"screen");stopping=true;m.stop();return;}
        var line=queue.peek();var arg=line.split(" ");String op=arg[0];++scene;
        if(scene==1){msg("DO "+line);still=0;last=null;path.clear();}
        if(scene>(op.equals("fly")||run.startsWith("walkBack")?40000:4400)){msg("timeout");done(m);queue.clear();return;}
        if(op.equals("end")){report(m);photo(m,"end");release(m);stopping=true;msg("SAVED_ROUTE_END");m.stop();return;}
        if(op.equals("wait")){if(scene>=Integer.parseInt(arg[1]))done(m);return;}
        if(op.equals("status")){msg("particles="+o.particles().get()+" daytime="+m.level.getDayTime());report(m);photo(m,arg[1]);msg("view="+p.getYRot()+","+p.getXRot()+" hit="+(m.hitResult instanceof BlockHitResult b?b.getBlockPos()+" "+m.level.getBlockState(b.getBlockPos()):m.hitResult)+" ground="+p.onGround()+" vehicle="+p.getVehicle());done(m);return;}
        if(op.equals("guides")){
            for(var g:m.level.entitiesForRendering())if(g.hasCustomName() || g instanceof com.example.examplemod.heritage.SiteGuide)msg("GUIDE "+g.getName().getString()+" "+g.blockPosition()+" visible="+p.hasLineOfSight(g));done(m);return;
        }
        if(op.equals("survey") && (offer||found)){
            photo(m,"scan"+t);
            if(found){done(m);return;}
            offer=false;action(m,"mengxu locate farther");return;
        }
        if(op.equals("defend")||op.equals("survey")){
            var near=m.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(7),a->a instanceof net.minecraft.world.entity.monster.Enemy && a.isAlive() && p.hasLineOfSight(a));
            var mob=near.stream().min(Comparator.comparingDouble(a->a.distanceToSqr(p))).orElse(null);
            if(mob!=null){look(m,mob.getEyePosition());
                if(m.hitResult instanceof EntityHitResult hit && hit.getEntity()==mob && p.canInteractWithEntity(mob,0) && p.getAttackStrengthScale(0)>.94f){
                    msg("DEFEND "+mob.getName().getString());m.gameMode.attack(p,mob);p.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                }
            }
            if(scene%80==0&&p.getHealth()<18&&Cultivation.get(p).qi()>=12)action(m,"cultivation use mend");
            if(scene>=Integer.parseInt(arg[1]))done(m);return;
        }
        if(op.equals("collect")){
            var pos=coord(arg);look(m,pos.getCenter());o.keyShift.setDown(true);
            if(scene==12 && m.hitResult instanceof BlockHitResult b && b.getBlockPos().equals(pos)
                    && m.level.getBlockState(pos).is(com.example.examplemod.worldgen.dream.SpiritVein.CORE.get()))action(m,"lingmai collect");
            if(scene>=24)done(m);return;
        }
        if(op.equals("drift")){
            var dest=coord(arg);
            var here=p.blockPosition();
            var dx=Integer.signum(dest.getX()-here.getX());var dz=Integer.signum(dest.getZ()-here.getZ());
            if(dx!=0 && dz!=0){if(Math.abs(dest.getX()-here.getX())>=Math.abs(dest.getZ()-here.getZ()))dz=0;else dx=0;}
            if(dx==0&&dz==0){done(m);return;}
            if(scene==1){driftStart=here;stepTicks=0;}
            if(!here.equals(driftStart)){msg("TUNNEL "+here);driftStart=here;stepTicks=0;}
            if(++stepTicks>145||here.getY()!=dest.getY()||!p.onGround()){msg("STOP tunnel "+here);done(m);return;}
            var face=here.offset(dx,0,dz);o.keyUp.setDown(false);
            for(var a:List.of(face.above(),face)){
                if(clear(m,a))continue;
                look(m,a.getCenter());
                boolean aim=m.hitResult instanceof BlockHitResult b && b.getType()==HitResult.Type.BLOCK && b.getBlockPos().equals(a);
                if(!aim){o.keyAttack.setDown(false);digging=false;return;}
                var block=m.level.getBlockState(a);var name=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block.getBlock()).getPath();
                if(!p.getMainHandItem().isCorrectToolForDrops(block)||name.startsWith("spirit_vein")||!block.getFluidState().isEmpty()){
                    msg("STOP face "+name+" "+a);done(m);return;
                }
                digging=true;o.keyAttack.setDown(true);return;
            }
            o.keyAttack.setDown(false);digging=false;
            if(!m.level.getBlockState(face.below()).isFaceSturdy(m.level,face.below(),net.minecraft.core.Direction.UP)) {msg("STOP edge");done(m);return;}
            look(m,face.getCenter());p.setXRot(0);o.keyUp.setDown(true);return;
        }
        if(op.equals("outcrop")){
            var center=p.blockPosition();var visible=new ArrayList<BlockPos>();
            for(var a:BlockPos.betweenClosed(center.offset(-48,-36,-48),center.offset(48,16,48))){
                if(!m.level.getBlockState(a).is(com.example.examplemod.Dreamingofvisitingcoraltrees.LING_STONE.get()))continue;
                for(var dir:net.minecraft.core.Direction.values()){
                    var face=a.relative(dir);
                    if(!m.level.isEmptyBlock(face)||!m.level.canSeeSky(face))continue;
                    visible.add(a.immutable());break;
                }
            }
            visible.sort(Comparator.comparingDouble(center::distSqr));msg("SUNLIT ROCK "+visible.size()+" closest="+visible.stream().limit(5).toList());done(m);return;
        }
        if(op.equals("scan")){var base=p.blockPosition();int radius=Integer.parseInt(arg[1]);var targets=new HashMap<String,List<BlockPos>>();for(int i=2;i<arg.length;i++)targets.put(arg[i],new ArrayList<>());
            for(var a:BlockPos.betweenClosed(base.offset(-radius,-35,-radius),base.offset(radius,24,radius))){var st=m.level.getBlockState(a);if(st.isAir())continue;var id=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();var ls=targets.get(id);if(ls!=null)ls.add(a.immutable());}
            targets.forEach((id,ls)->{ls.sort(Comparator.comparingDouble(base::distSqr));msg("SCAN "+id+" count="+ls.size()+" nearby="+ls.stream().limit(4).toList()+" open="+ls.stream().filter(a->{for(var b:net.minecraft.core.Direction.values())if(m.level.isEmptyBlock(a.relative(b)))return true;return false;}).limit(6).toList());});done(m);return;}
        if(op.equals("grid")){var a=coord(arg);var end=a.offset(Integer.parseInt(arg[4]),Integer.parseInt(arg[5]),Integer.parseInt(arg[6]));for(int x=a.getX();x<=end.getX();x++)for(int z=a.getZ();z<=end.getZ();z++){var row=new ArrayList<String>();for(int y=a.getY();y<=end.getY();y++)row.add(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(m.level.getBlockState(new BlockPos(x,y,z)).getBlock()).getPath());msg("grid "+x+","+z+" from "+a.getY()+" "+row);}done(m);return;}
        if(op.equals("relic")){m.setScreen(new com.example.examplemod.relic.RelicScreen(null));done(m);return;}
        if(op.equals("owned")){for(var w:m.screen.children())if(w instanceof Button b && b.getMessage().getString().equals("全部法宝")){b.onPress();break;}done(m);return;}
        if(op.equals("inventory")){if(m.screen==null)m.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(p));done(m);return;}
        if(op.equals("close")){if(m.screen!=null)m.screen.onClose();done(m);return;}
        if(op.equals("slots")){var menu=p.containerMenu;msg("menu="+menu.getClass()+" cursor="+menu.getCarried()+" "+menu.slots.stream().filter(v->v.hasItem()).map(v->v.index+"="+v.getItem()).toList());done(m);return;}
        if(op.equals("button")){
            if(m.screen instanceof com.example.examplemod.quest.TrialScreen trial){
                var choices=trial.children().stream().filter(w->w instanceof Button b&&b.visible&&b.active).map(w->(Button)w).toList();
                msg("buttons="+choices.stream().map(b->b.getMessage().getString()).toList());int i=Integer.parseInt(arg[1]);
                if(i>=0&&i<choices.size())choices.get(i).onPress();
            }else msg("trial not open");done(m);return;
        }
        if(op.equals("mouse")){
            var ui=m.screen;
            if(ui instanceof com.example.examplemod.storage.RingScreen ring){
                var slot=p.containerMenu.getSlot(Integer.parseInt(arg[1]));
                int x=ring.getGuiLeft()+slot.x+8,y=ring.getGuiTop()+slot.y+8;
                if(scene==1)ui.mouseClicked(x,y,0);
                if(scene>=3){ui.mouseReleased(x,y,0);done(m);}
            }else {msg("wrong menu");scene=0;queue.clear();}return;
        }
        if(op.equals("click")){if(m.screen==null){msg("No screen");queue.clear();scene=0;return;}if(scene%5==0){var a=arg[scene/5];char code=a.charAt(0);int n=Integer.parseInt(a.substring(1));var menu=p.containerMenu;msg("click="+a+" item="+menu.getSlot(n).getItem()+" cursor="+menu.getCarried());m.gameMode.handleInventoryMouseClick(menu.containerId,n,code=='r'?1:0,code=='q'?net.minecraft.world.inventory.ClickType.QUICK_MOVE:net.minecraft.world.inventory.ClickType.PICKUP,p);if(scene/5==arg.length-1)done(m);}return;}
        if(op.equals("cmd")){String a=line.substring(4);if(a.matches("mengxu locate( farther| cancel)?")||a.equals("mengxu act M09 name do")||a.equals("specialquest status")||a.equals("mengxu death")||a.equals("mengxu ring")||a.equals("cultivation use mend")||a.matches("relic (equip|train|cast) dreamingofvisitingcoraltrees:tide_needle")||a.equals("cultivation breakthrough")||a.matches("technique (equip|cast) dreamingofvisitingcoraltrees:listening_blade")||a.matches("mengxu act M06 (ring|answer|listen) do")||a.matches("mengxu act M05 (master (try_taixu|taixu)|rescue do)")||a.equals("mengxu")||a.equals("mengxu travel")||a.equals("cultivation land")||a.equals("cultivation")||a.equals("expeditions")||a.equals("lingmai")||a.equals("lingmai collect")||a.equals("mengxu act M07 label do")||a.equals("mengxu act M07 store do")||a.matches("mengxu act M08 (before|after|seal) do")||a.equals("sect")||a.equals("mengxu act M04 report one")||a.equals("mengxu act M05 lesson do"))action(m,a);else {msg("REJECT "+a);queue.clear();release(m);return;}done(m);return;}
        if(op.equals("select")){int k=Integer.parseInt(arg[1]);if(k>=1&&k<=9)p.getInventory().selected=k-1;done(m);return;}
        if(op.equals("view")){p.setYRot(Float.parseFloat(arg[1]));p.setXRot(Float.parseFloat(arg[2]));done(m);return;}
        if(op.equals("look")){look(m,new Vec3(Double.parseDouble(arg[1]),Double.parseDouble(arg[2]),Double.parseDouble(arg[3])));done(m);return;}
        if(op.equals("press")){if(scene>Integer.parseInt(arg[1])){done(m);return;}o.keyUse.setDown(line.contains("use"));o.keyJump.setDown(line.contains("jump"));o.keyUp.setDown(line.contains("forward"));o.keyShift.setDown(line.contains("shift"));return;}
        if(op.equals("dig")){
            var a=coord(arg);look(m,a.getCenter());
            if(scene==5)msg("DIG hand="+p.getMainHandItem()+" hit="+m.hitResult+" target="+m.level.getBlockState(a));
            if(scene>120||m.level.isEmptyBlock(a)||m.screen!=null||scene>=5&&(!(m.hitResult instanceof BlockHitResult hit)||!hit.getBlockPos().equals(a))){done(m);return;}
            if(scene>=5){digging=true;o.keyAttack.setDown(true);}return;
        }
        if(op.equals("mine")||op.equals("use")){var a=coord(arg);look(m,a.getCenter());if(scene<4)return;var b=m.hitResult instanceof BlockHitResult bh?bh.getBlockPos():null;
            if(scene==4)msg("aim="+b+" target="+m.level.getBlockState(a)+" hand="+p.getMainHandItem());
            if(!a.equals(b)||scene>170||m.level.isEmptyBlock(a)||m.screen!=null){done(m);return;}if(op.equals("mine")){
                if(m.hitResult instanceof BlockHitResult bh&&bh.getType()==HitResult.Type.BLOCK&&p.canInteractWithBlock(a,0)){
                    if(scene==4)m.gameMode.startDestroyBlock(a,bh.getDirection());else m.gameMode.continueDestroyBlock(a,bh.getDirection());
                    p.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                }
            }else {o.keyUse.setDown(scene==5);if(scene>7)done(m);}return;}
        if(op.equals("monitor")){
            if(scene%5==0)msg("PILOT "+p.position()+" riding="+p.isPassenger()+" qi="+Cultivation.get(p).qi());
            if(scene>=Integer.parseInt(arg[1]))done(m);return;
        }
        if(op.equals("fly")){
            double dx=Double.parseDouble(arg[1])+.5-p.getX(),dz=Double.parseDouble(arg[2])+.5-p.getZ();
            double dist=Math.hypot(dx,dz);
            if(scene==1){flightPhase=0;phaseTime=0;last=null;}
            phaseTime++;o.keyUse.setDown(false);
            if(m.screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen)m.screen.onClose();
            if(phaseTime%100==0)msg("fly remain="+dist+" phase="+flightPhase+" pos="+p.blockPosition()+" qi="+Cultivation.get(p).qi());
            if(p.getHealth()<7){done(m);queue.clear();return;}
            if(flightPhase==0){
                if(dist<5){report(m);done(m);return;}
                if (!p.onGround()) return;
                if (run.startsWith("road")) {
                    if (p.getHealth()<19 && Cultivation.get(p).qi()>=12 && phaseTime%15==1) action(m,"cultivation use mend");
                    if (Cultivation.get(p).qi()<70) {
                        var foe=m.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(6),a->a instanceof net.minecraft.world.entity.monster.Enemy && a.isAlive() && p.hasLineOfSight(a)).stream().min(Comparator.comparingDouble(a->a.distanceToSqr(p))).orElse(null);
                        if(foe!=null){look(m,foe.getEyePosition());if(m.hitResult instanceof EntityHitResult h && h.getEntity()==foe && p.canInteractWithEntity(foe,0) && p.getAttackStrengthScale(0)>.94f){m.gameMode.attack(p,foe);p.swing(net.minecraft.world.InteractionHand.MAIN_HAND);}}
                        return;
                    }
                } else if(Cultivation.get(p).qi()<48)return;
                if(!p.getMainHandItem().toString().contains("jade_flying_sword")){done(m);queue.clear();return;}
                p.setYRot((float)Math.toDegrees(Math.atan2(-dx,dz)));p.setXRot(-89);flightPhase=1;phaseTime=0;return;
            }
            if(flightPhase==1){o.keyUse.setDown(phaseTime==6);if(p.getVehicle()!=null){flightPhase=2;phaseTime=0;last=p.position();}else if(phaseTime>25){report(m);photo(m,"noFlight"+t);done(m);queue.clear();}return;}
            if(flightPhase==2){
                p.setYRot((float)Math.toDegrees(Math.atan2(-dx,dz)));
                p.setXRot(run.startsWith("road") ? (run.startsWith("roadTrial")?(phaseTime<38?-89:phaseTime<68?-18:0):(p.getY()<128 && phaseTime<180 && dist>10?-89:0)) : (phaseTime<45?-89:phaseTime<80?-24:-3));
                if(phaseTime%30==0){if(last.distanceTo(p.position())<1.4)still++;else still=0;last=p.position();}
                if(still==1)p.setXRot(-89);
                if(run.startsWith("roadTemple") && dist>15 && p.getY()<168 && !m.level.noCollision(p,p.getBoundingBox().expandTowards(dx/dist*4,0,dz/dist*4))) p.setXRot(-89);
                if(dist<2.2||Cultivation.get(p).qi()<=15||p.getVehicle()==null||still>=2){
                    photo(m,"over"+t);report(m);action(m,"cultivation land");flightPhase=3;phaseTime=0;
                }return;
            }
            if(flightPhase==3&&p.getVehicle()==null&&p.onGround()){
                report(m);photo(m,"rest"+t);if(still>=2){done(m);queue.clear();return;}
                flightPhase=0;phaseTime=0;scene=2;still=0;
            }return;
        }
        if(run.startsWith("walkBack") && op.equals("go")){
            if(p.isInWater()&&p.getAirSupply()<240){o.keyJump.setDown(true);o.keyUp.setDown(false);p.setXRot(-45);if(p.getAirSupply()<90){release(m);stopping=true;m.stop();}return;}
            if(t%30==1 && p.getHealth()<20 && Cultivation.get(p).qi()>=12)action(m,"cultivation use mend");
            if(t%1200==0)photo(m,"trail"+t);
            if(p.getAirSupply()<160 || p.getHealth()<12){photo(m,"danger"+t);report(m);release(m);stopping=true;m.stop();return;}
        }
        if(!op.equals("go")){msg("REJECT "+line);queue.clear();release(m);return;}
        gx=Double.parseDouble(arg[1])+.5;gz=Double.parseDouble(arg[2])+.5;
        if(Math.hypot(gx-p.getX(),gz-p.getZ())<(arg.length>3?Double.parseDouble(arg[3]):.47)&&p.onGround()){done(m);return;}
        if(t%20==0){if(last!=null && Math.hypot(last.x-p.getX(),last.z-p.getZ())<.65)still+=20;else still=0;last=p.position();}
        if(t%200==0){if(mark!=null&&mark.distanceTo(p.position())<4){trapped++;path.clear();}else trapped=0;mark=p.position();}
        if(still>160||trapped>=3){release(m);report(m);photo(m,"blocked"+t);trapped=0;done(m);queue.clear();return;}
        if(still>10 && t%20==0){if(!path.isEmpty())avoid.put(path.getFirst(),t+180);path.clear();}
        while(!path.isEmpty() && Math.hypot(path.getFirst().getX()+.5-p.getX(),path.getFirst().getZ()+.5-p.getZ())<.38)path.removeFirst();
        if(path.isEmpty()&&(p.onGround()||p.isInWater() && (t%10==0)))plan(m);
        if(run.startsWith("walkBack") && path.isEmpty()){
            p.setYRot((float)Math.toDegrees(Math.atan2(p.getX()-gx,gz-p.getZ())));p.setXRot(-10);o.keyUp.setDown(true);o.keyJump.setDown(p.isInWater()||p.horizontalCollision);return;
        }
        var next=path.isEmpty()?p.blockPosition().south():path.getFirst();
        look(m,new Vec3(next.getX()+.5,p.getEyeY(),next.getZ()+.5));p.setXRot(9);
        o.keyUp.setDown(true);o.keyJump.setDown(p.isInWater()||p.horizontalCollision||next.getY()>p.getY()+.55);
    }
    static final Deque<String> queue=new ArrayDeque<>();
    static BlockPos coord(String[] arg){return new BlockPos(Integer.parseInt(arg[1]),Integer.parseInt(arg[2]),Integer.parseInt(arg[3]));}
    static void done(Minecraft m){release(m);msg("DONE "+queue.remove()+" @"+m.player.position());scene=0;path.clear();}
    static int flightPhase,phaseTime;
    static Vec3 mark;
    static int trapped,stepTicks;static BlockPos driftStart;
    static final Deque<BlockPos> path=new ArrayDeque<>();
    static final Map<BlockPos,Integer> avoid=new HashMap<>();
    record Node(BlockPos p,Node prev,double g,double h) {}
    static boolean water(Minecraft m,BlockPos pos){return m.level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER);}
    static boolean clear(Minecraft m,BlockPos pos){var state=m.level.getBlockState(pos);return state.getCollisionShape(m.level,pos).isEmpty() && !state.getFluidState().is(net.minecraft.tags.FluidTags.LAVA) && !state.is(net.minecraft.world.level.block.Blocks.POWDER_SNOW);}
    static double dist(BlockPos a){return Math.hypot(gx-a.getX(),gz-a.getZ());}
    static void plan(Minecraft m){
        var here=m.player.blockPosition();if(water(m,here.below())&&!water(m,here))here=here.below();if(water(m,here)&&water(m,here.above()))here=here.above();
        var best=new Node(here,null,0,dist(here));var todo=new PriorityQueue<Node>(Comparator.comparingDouble(n->n.g+1.6*n.h));todo.add(best);
        var seen=new HashSet<BlockPos>();int count=0;
        while(!todo.isEmpty()&&++count<24000){
            var cur=todo.poll();if(!seen.add(cur.p))continue;
            if(cur.h<best.h)best=cur;
            if(cur.h<.8||here.distSqr(cur.p)>40*40)break;
            for(var dir:net.minecraft.core.Direction.Plane.HORIZONTAL){
                var side=cur.p.relative(dir);
                for(int dy=1;dy>=-2;dy--){
                    var dest=side.above(dy);if(seen.contains(dest)||avoid.getOrDefault(dest,0)>t)continue;
                    if(dy==1&&!clear(m,cur.p.above(2)))continue;
                    if(dy<=0&&!clear(m,side.above()))break;
                    if(!clear(m,dest)||!clear(m,dest.above())){if(dy==1)continue;break;}
                    var wet=water(m,dest);var floor=dest.below();
                    if(water(m,dest.above()))break;
                    if(dest.getY() < (here.getY()<50 ? 22 : 50))break; if(!wet && !m.level.getBlockState(floor).isFaceSturdy(m.level,floor,net.minecraft.core.Direction.UP))continue;
                    todo.add(new Node(dest,cur,cur.g+1+(wet?.36:0)+(dy>0?.6:0),dist(dest)));break;
                }
            }
        }
        for(var n=best;n.prev!=null;n=n.prev)path.addFirst(n.p);
        if(t%20==0)System.out.println("PLAN "+here+" -> "+best.p+" via="+path.peekFirst()+" count="+count);
    }
}

