package com.example.examplemod.boss;

import static com.example.examplemod.DreamRecords.MODID;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

/** 清辉·守界器灵。所有风场、镜面解谜和移位均由服务端权威驱动。 */
public final class QingHuiBoss extends PathfinderMob {
    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<QingHuiBoss>> TYPE = TYPES.register("qing_hui_boss", () -> EntityType.Builder.of(QingHuiBoss::new, MobCategory.MONSTER).sized(.9f, 2.4f).clientTrackingRange(12).updateInterval(1).build(MODID+":qing_hui_boss"));
    public static final DeferredHolder<EntityType<?>, EntityType<QingHuiMirror>> MIRROR_TYPE = TYPES.register("qing_hui_mirror", () -> EntityType.Builder.of(QingHuiMirror::new, MobCategory.MISC).sized(.7f, 1.4f).clientTrackingRange(12).updateInterval(1).build(MODID+":qing_hui_mirror"));
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(QingHuiBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WIND=SynchedEntityData.defineId(QingHuiBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MIRRORS=SynchedEntityData.defineId(QingHuiBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> ANIM=SynchedEntityData.defineId(QingHuiBoss.class, EntityDataSerializers.STRING);
    private final ServerBossEvent bar=new ServerBossEvent(Component.translatable("boss.qinghui.name"), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
    private BlockPos origin=BlockPos.ZERO; private String key=""; private int cooldown; private boolean completed;
    private QingHuiBoss(EntityType<? extends QingHuiBoss> t, Level l){super(t,l);setPersistenceRequired();bar.setCreateWorldFog(false);}
    public static void register(IEventBus bus){TYPES.register(bus);bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e)->{e.put(TYPE.get(),Mob.createMobAttributes().add(Attributes.MAX_HEALTH,320).add(Attributes.MOVEMENT_SPEED,.28).add(Attributes.ATTACK_DAMAGE,11).add(Attributes.KNOCKBACK_RESISTANCE,.9).add(Attributes.FOLLOW_RANGE,36).build());e.put(MIRROR_TYPE.get(),Mob.createMobAttributes().add(Attributes.MAX_HEALTH,1).build());});}
    @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1.05,true));goalSelector.addGoal(7,new LookAtPlayerGoal(this,Player.class,16));goalSelector.addGoal(8,new RandomLookAroundGoal(this));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(WIND,0);b.define(MIRRORS,0);b.define(ANIM,"idle");}
    public BlockPos origin(){return origin;} public String challengeKey(){return key;} public int phase(){return entityData.get(PHASE);} public int wind(){return entityData.get(WIND);} public int mirrors(){return entityData.get(MIRRORS);} public String animationState(){return entityData.get(ANIM);}
    public void configure(BlockPos o,String k){origin=o;key=k;setCustomName(Component.translatable("boss.qinghui.name"));setCustomNameVisible(true);}
    private void warn(String k){for(Player p:level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(18)))p.displayClientMessage(Component.translatable(k),true);}
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount){ if(phase()==2 && mirrors()!=15) amount*=.2f; else if(phase()==2 && mirrors()==15) amount*=1.15f; boolean hit=super.hurt(source, amount); if(level() instanceof ServerLevel) refreshPhase(); return hit; }
    public void refreshPhase(){int next=phase()>=3?3:getHealth()<=getMaxHealth()/3?3:getHealth()<=getMaxHealth()*2/3?2:1;if(next!=phase()){entityData.set(PHASE,next);entityData.set(ANIM,next==2?"mirror_reveal":next==3?"moon_shift":"idle");if(next==2)spawnMirrors();announce(next);}}
    @Override protected void customServerAiStep(){super.customServerAiStep();refreshPhase();if(cooldown>0)cooldown--;if(level() instanceof ServerLevel l){BossBalance.tick(this,l,320);if(phase()==1){if(tickCount%40==0){entityData.set(WIND,(wind()+1)%4);warn("boss.qinghui.warn.wind");}windPush(l);}if(phase()==2&&tickCount%50==0)mirrorPulse(l);if(phase()==3&&tickCount%80==0)moonShift(l);sync(l);}}
    private void announce(int p){for(Player p0:level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(36)))p0.displayClientMessage(Component.translatable("boss.qinghui.phase."+p),true);}
    private void windPush(ServerLevel l){int w=wind();for(Player p:l.getEntitiesOfClass(Player.class,new AABB(origin).inflate(18))) {double dx=w==1?-.10:w==3?.10:0, dz=w==0?.10:w==2?-.10:0;p.push(dx,0,dz);}if(tickCount%10==0){BossSkillEffects.mirrorWind(l, position());l.sendParticles(ParticleTypes.CLOUD,getX(),getY()+1,getZ(),18,4,.3,4,.01);l.playSound(null,blockPosition(),SoundEvents.ELYTRA_FLYING,net.minecraft.sounds.SoundSource.HOSTILE,.45f,1.4f);}}
    private void mirrorPulse(ServerLevel l){if(mirrors()!=15){warn("boss.qinghui.warn.mirror");return;}entityData.set(ANIM,"mirror_resonance");BossSkillEffects.mirrorWind(l, position());}
    private void moonShift(ServerLevel l){warn("boss.qinghui.warn.moon");entityData.set(ANIM,"moon_shift");BlockPos dest=origin.offset((tickCount/80%2==0)?8:-8,0,(tickCount/160%2==0)?6:-6);if(l.noCollision(this,new AABB(dest).inflate(.5,1.2,.5)))moveTo(dest.getX()+.5,dest.getY(),dest.getZ()+.5);l.sendParticles(ParticleTypes.END_ROD,getX(),getY()+1,getZ(),35,1,.5,1,.03);}
    private void spawnMirrors(){if(!(level() instanceof ServerLevel l))return;for(int i=0;i<4;i++){double a=i*Math.PI/2;QingHuiMirror m=MIRROR_TYPE.get().create(l);if(m!=null){m.configure(getUUID(),key,i);m.moveTo(origin.getX()+.5+Math.cos(a)*7,origin.getY(),origin.getZ()+.5+Math.sin(a)*7);l.addFreshEntity(m);}}}
    public boolean rotateMirror(Player p,int i){if(level().isClientSide||phase()!=2||i<0||i>3)return false;int mask=mirrors()^(1<<i);entityData.set(MIRRORS,mask);p.displayClientMessage(Component.translatable("boss.qinghui.mirror",i+1),true);if(mask==15){entityData.set(PHASE,3);entityData.set(ANIM,"mirror_resonance");announce(3);}return true;}
    private void sync(ServerLevel l){var v=l.getEntitiesOfClass(ServerPlayer.class,getBoundingBox().inflate(48),p->p.isAlive()&&!p.isSpectator());for(ServerPlayer p:List.copyOf(bar.getPlayers()))if(!v.contains(p))bar.removePlayer(p);v.forEach(bar::addPlayer);bar.setProgress(Math.max(0,getHealth()/getMaxHealth()));}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}@Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public void die(net.minecraft.world.damagesource.DamageSource s){if(!level().isClientSide&&!completed){completed=true;BossFramework.complete(this);}super.die(s);bar.removeAllPlayers();}
    public CompoundTag participants(){return getPersistentData().getCompound("Participants").copy();} public void addParticipant(Player p,double a){CompoundTag t=getPersistentData().getCompound("Participants");String id=p.getStringUUID();t.putDouble(id,t.getDouble(id)+Math.max(0,a));getPersistentData().put("Participants",t);}
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);t.putLong("Origin",origin.asLong());t.putString("ChallengeKey",key);t.putInt("Phase",phase());t.putInt("Wind",wind());t.putInt("Mirrors",mirrors());}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);if(t.contains("Origin"))origin=BlockPos.of(t.getLong("Origin"));key=t.getString("ChallengeKey");if(t.contains("Phase"))entityData.set(PHASE,t.getInt("Phase"));if(t.contains("Wind"))entityData.set(WIND,t.getInt("Wind"));if(t.contains("Mirrors"))entityData.set(MIRRORS,t.getInt("Mirrors"));}
    public static final class QingHuiMirror extends Mob {private java.util.UUID boss;private String key="";private int index;private QingHuiMirror(EntityType<? extends Mob> t,Level l){super(t,l);setPersistenceRequired();}void configure(java.util.UUID b,String k,int i){boss=b;key=k;index=i;setGlowingTag(true);setCustomName(Component.translatable("entity."+MODID+".qing_hui_mirror"));setCustomNameVisible(true);}@Override protected void registerGoals(){}@Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);}@Override protected InteractionResult mobInteract(Player p,InteractionHand h){if(h!=InteractionHand.MAIN_HAND||!(level() instanceof ServerLevel l)||!(l.getEntity(boss) instanceof QingHuiBoss q)||!key.equals(q.challengeKey()))return InteractionResult.PASS;return q.rotateMirror(p,index)?InteractionResult.SUCCESS:InteractionResult.CONSUME;}@Override public void tick(){super.tick();if(level() instanceof ServerLevel l&&(!(l.getEntity(boss) instanceof QingHuiBoss q)||!q.isAlive()||q.phase()!=2))discard();}@Override public boolean isPushable(){return false;}@Override public boolean canBeCollidedWith(){return false;}@Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(boss!=null)t.putUUID("Boss",boss);t.putString("Key",key);t.putInt("Index",index);}@Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);if(t.hasUUID("Boss"))boss=t.getUUID("Boss");key=t.getString("Key");index=t.getInt("Index");}}
}


