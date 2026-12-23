package com.example.examplemod.boss;

import static com.example.examplemod.DreamRecords.MODID;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 莲华·照心器灵。所有领域、幻象和净念节点均由服务端状态驱动。 */
public final class KaiyuanBoss extends PathfinderMob {
    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<KaiyuanBoss>> TYPE = TYPES.register("kaiyuan_boss", () -> EntityType.Builder.of(KaiyuanBoss::new, MobCategory.MONSTER).sized(.9f, 2.5f).clientTrackingRange(12).updateInterval(1).build(MODID + ":kaiyuan_boss"));
    public static final DeferredHolder<EntityType<?>, EntityType<KaiyuanLotusNode>> NODE_TYPE = TYPES.register("kaiyuan_lotus_node", () -> EntityType.Builder.of(KaiyuanLotusNode::new, MobCategory.MISC).sized(.55f, .8f).clientTrackingRange(12).updateInterval(1).build(MODID + ":kaiyuan_lotus_node"));
    public static final DeferredHolder<EntityType<?>, EntityType<KaiyuanIllusion>> ILLUSION_TYPE = TYPES.register("kaiyuan_illusion", () -> EntityType.Builder.of(KaiyuanIllusion::new, MobCategory.MISC).sized(.8f, 2.3f).clientTrackingRange(12).updateInterval(1).build(MODID + ":kaiyuan_illusion"));
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(KaiyuanBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> NODES = SynchedEntityData.defineId(KaiyuanBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(KaiyuanBoss.class, EntityDataSerializers.STRING);
    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("boss.kaiyuan.name"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
    private BlockPos origin = BlockPos.ZERO;
    private String challengeKey = "";
    private boolean completionHandled;

    private KaiyuanBoss(EntityType<? extends KaiyuanBoss> type, Level level) { super(type, level); setPersistenceRequired(); bossBar.setCreateWorldFog(false); }
    public static void register(IEventBus bus) { TYPES.register(bus); bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e) -> { e.put(TYPE.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 280).add(Attributes.MOVEMENT_SPEED, .28).add(Attributes.ATTACK_DAMAGE, 11).add(Attributes.KNOCKBACK_RESISTANCE, .85).add(Attributes.FOLLOW_RANGE, 36).build()); e.put(NODE_TYPE.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1).build()); e.put(ILLUSION_TYPE.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 12).build()); }); }
    @Override protected void registerGoals() { goalSelector.addGoal(0, new FloatGoal(this)); goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05, true)); goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16)); goalSelector.addGoal(8, new RandomLookAroundGoal(this)); targetSelector.addGoal(1, new HurtByTargetGoal(this)); targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true)); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(PHASE, 1); b.define(NODES, 0); b.define(ANIMATION, "lotus_idle"); }
    public int phase() { return entityData.get(PHASE); } public int nodes() { return entityData.get(NODES); } public String animationState() { return entityData.get(ANIMATION); } public String challengeKey() { return challengeKey; } public BlockPos origin() { return origin; }
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) { if (phase() == 3 && nodes() != 15) amount *= .15f; boolean hit = super.hurt(source, amount); if (level() instanceof ServerLevel) refreshPhase(); return hit; }
    public void refreshPhase() { int next = phase() >= 3 ? 3 : getHealth() <= getMaxHealth()/3 ? 3 : getHealth() <= getMaxHealth()*2/3 ? 2 : 1; if (next != phase()) { entityData.set(PHASE, next); entityData.set(ANIMATION, next == 2 ? "heart_mirror" : "purity_formation"); announce(next); if (next == 3) spawnNodes(); } }
    public void configure(BlockPos origin, String key) { this.origin = origin; this.challengeKey = key; setCustomName(Component.translatable("boss.kaiyuan.name")); setCustomNameVisible(true); }
    public CompoundTag participants() { return getPersistentData().getCompound("Participants").copy(); }
    public void addParticipant(Player p, double amount) { CompoundTag t = getPersistentData().getCompound("Participants"); String id = p.getStringUUID(); t.putDouble(id, t.getDouble(id) + Math.max(0, amount)); getPersistentData().put("Participants", t); }
    @Override protected void customServerAiStep() { super.customServerAiStep(); refreshPhase(); if (level() instanceof ServerLevel level) { BossBalance.tick(this, level, 280); if (phase() == 1 && tickCount % 70 == 0) lotusCycle(level); if (phase() == 2 && tickCount % 100 == 0) spawnIllusions(level); if (phase() == 3 && tickCount % 60 == 0) purityPulse(level); syncBar(level); } }
    private void announce(int p) { for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(36))) player.displayClientMessage(Component.translatable("boss.kaiyuan.phase." + p), true); }
    private void lotusCycle(ServerLevel level) { entityData.set(ANIMATION, "lotus_cycle"); int pattern = (tickCount / 70) % 3; double safe = 3.5 + pattern * 2.0; BossSkillEffects.lotusBloom(level, position(), safe); level.sendParticles(ParticleTypes.END_ROD, getX(), getY()+.2, getZ(), 48, safe, .15, safe, .02); level.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.HOSTILE, .8f, 1.2f); for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(9))) { double d = p.distanceTo(this); if (d < safe - 1.0 || d > safe + 1.8) p.hurt(level.damageSources().magic(), BossBalance.skill(p, 4 + pattern)); } }
    private void spawnIllusions(ServerLevel level) { entityData.set(ANIMATION, "mirror_reveal"); int real = Math.floorMod(tickCount / 100, 3); for (int i=0;i<3;i++) { KaiyuanIllusion illusion = ILLUSION_TYPE.get().create(level); if (illusion == null) continue; double a = i * Math.PI * 2 / 3; illusion.configure(getUUID(), challengeKey, i == real); illusion.moveTo(getX()+Math.cos(a)*4.5, getY(), getZ()+Math.sin(a)*4.5, (float)(a*180/Math.PI), 0); level.addFreshEntity(illusion); } level.sendParticles(ParticleTypes.ENCHANT, getX(), getY()+1, getZ(), 30, 2, .5, 2, .02); }
    private void purityPulse(ServerLevel level) { entityData.set(ANIMATION, "purity_pulse"); BossSkillEffects.lotusBloom(level, position(), 5.5); for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(7))) if ((nodes() & 15) != 15) p.hurt(level.damageSources().magic(), BossBalance.skill(p, 5)); }
    private void spawnNodes() { if (!(level() instanceof ServerLevel level)) return; if (!level.getEntitiesOfClass(KaiyuanLotusNode.class, getBoundingBox().inflate(12), n -> challengeKey.equals(n.key)).isEmpty()) return; for (int i=0;i<4;i++) { double a=i*Math.PI/2; KaiyuanLotusNode n=NODE_TYPE.get().create(level); if(n!=null){n.configure(getUUID(),challengeKey,i); n.moveTo(getX()+Math.cos(a)*6,getY(),getZ()+Math.sin(a)*6); level.addFreshEntity(n);} } }
    public boolean activateNode(Player player, int index) { if (level().isClientSide() || phase()!=3 || index<0 || index>3 || (nodes() & (1<<index)) != 0) return false; int expected = Integer.bitCount(nodes()); if(index != expected){ player.displayClientMessage(Component.translatable("boss.kaiyuan.node_wrong"), true); player.hurt(((ServerLevel)level()).damageSources().magic(), 3); return false; } entityData.set(NODES, nodes() | (1<<index)); entityData.set(ANIMATION, "node_resonance"); player.displayClientMessage(Component.translatable("boss.kaiyuan.node", index+1), true); return true; }
    private void syncBar(ServerLevel level) { var viewers=level.getEntitiesOfClass(ServerPlayer.class,getBoundingBox().inflate(48),p->p.isAlive()&&!p.isSpectator()); for(ServerPlayer p:List.copyOf(bossBar.getPlayers()))if(!viewers.contains(p))bossBar.removePlayer(p); viewers.forEach(bossBar::addPlayer); bossBar.setProgress(Math.max(0,getHealth()/getMaxHealth())); }
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bossBar.addPlayer(p);} @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bossBar.removePlayer(p);}
    @Override public void die(net.minecraft.world.damagesource.DamageSource source){if(!level().isClientSide()&&!completionHandled){completionHandled=true;BossFramework.complete(this);}super.die(source);bossBar.removeAllPlayers();}
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);t.putLong("Origin",origin.asLong());t.putString("ChallengeKey",challengeKey);} @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);if(t.contains("Origin"))origin=BlockPos.of(t.getLong("Origin"));challengeKey=t.getString("ChallengeKey");setCustomName(Component.translatable("boss.kaiyuan.name"));setCustomNameVisible(true);}

    public static final class KaiyuanLotusNode extends Mob { private java.util.UUID bossId; private String key=""; private int index; private KaiyuanLotusNode(EntityType<? extends Mob> t,Level l){super(t,l);setPersistenceRequired();} void configure(java.util.UUID id,String k,int i){bossId=id;key=k;index=i;setGlowingTag(true);setCustomName(Component.translatable("entity."+MODID+".kaiyuan_lotus_node"));setCustomNameVisible(true);} @Override protected void registerGoals(){} @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);} @Override protected InteractionResult mobInteract(Player p,InteractionHand h){if(h!=InteractionHand.MAIN_HAND||!(p instanceof ServerPlayer sp)||!(level() instanceof ServerLevel l))return InteractionResult.PASS; if(!(l.getEntity(bossId) instanceof KaiyuanBoss boss)||!key.equals(boss.challengeKey()))return InteractionResult.FAIL; return boss.activateNode(sp,index)?InteractionResult.SUCCESS:InteractionResult.CONSUME;} @Override public void tick(){super.tick();if(level() instanceof ServerLevel l&&(!(l.getEntity(bossId) instanceof KaiyuanBoss b)||!b.isAlive()||b.phase()!=3||(b.nodes()&(1<<index))!=0))discard();} @Override public boolean isPushable(){return false;} @Override public boolean canBeCollidedWith(){return false;} @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(bossId!=null)t.putUUID("Boss",bossId);t.putString("Key",key);t.putInt("Index",index);} @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);if(t.hasUUID("Boss"))bossId=t.getUUID("Boss");key=t.getString("Key");index=t.getInt("Index");} }
    public static final class KaiyuanIllusion extends Mob { private java.util.UUID bossId; private String key=""; private boolean real; private int life; private KaiyuanIllusion(EntityType<? extends Mob> t,Level l){super(t,l);setPersistenceRequired();} void configure(java.util.UUID id,String k,boolean r){bossId=id;key=k;real=r;setGlowingTag(r);setCustomName(Component.translatable("entity."+MODID+".kaiyuan_illusion"));setCustomNameVisible(false);} public boolean real(){return real;} @Override protected void registerGoals(){} @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);} @Override public void tick(){super.tick();life++;if(level() instanceof ServerLevel l&&(!(l.getEntity(bossId) instanceof KaiyuanBoss b)||!b.isAlive()||b.phase()!=2||life>90))discard();} @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource s,float amount){if(real)return super.hurt(s,amount); if(s.getEntity() instanceof Player p)p.hurt(((ServerLevel)level()).damageSources().magic(),2); discard(); return false;} @Override public boolean isPushable(){return false;} @Override public boolean canBeCollidedWith(){return true;} @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(bossId!=null)t.putUUID("Boss",bossId);t.putString("Key",key);t.putBoolean("Real",real);t.putInt("Life",life);} @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);if(t.hasUUID("Boss"))bossId=t.getUUID("Boss");key=t.getString("Key");real=t.getBoolean("Real");life=t.getInt("Life");setGlowingTag(real);} }
}
