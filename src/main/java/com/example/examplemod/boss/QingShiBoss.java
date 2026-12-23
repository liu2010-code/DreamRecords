package com.example.examplemod.boss;

import static com.example.examplemod.DreamRecords.MODID;

import com.example.examplemod.heritage.Landmark;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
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

/** 青誓·偃月器灵。独立的阶段、技能、封印机关和动画状态均由服务端权威驱动。 */
public final class QingShiBoss extends PathfinderMob {
    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<QingShiBoss>> TYPE = TYPES.register("qing_shi_boss", () -> EntityType.Builder.of(QingShiBoss::new, MobCategory.MONSTER).sized(.9f, 2.5f).clientTrackingRange(12).updateInterval(1).build(MODID + ":qing_shi_boss"));
    public static final DeferredHolder<EntityType<?>, EntityType<QingShiSealNode>> NODE_TYPE = TYPES.register("qing_shi_seal_node", () -> EntityType.Builder.of(QingShiSealNode::new, MobCategory.MISC).sized(.65f, 1f).clientTrackingRange(12).updateInterval(2).build(MODID + ":qing_shi_seal_node"));
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(QingShiBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEALS = SynchedEntityData.defineId(QingShiBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(QingShiBoss.class, EntityDataSerializers.STRING);
    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("boss.guandi.name"), BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.PROGRESS);
    private BlockPos origin = BlockPos.ZERO;
    private String challengeKey = "";
    private boolean completionHandled;
    private int skillCooldown;

    private QingShiBoss(EntityType<? extends QingShiBoss> type, Level level) { super(type, level); setPersistenceRequired(); bossBar.setCreateWorldFog(false); }
    public static void register(IEventBus bus) { TYPES.register(bus); bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e) -> { e.put(TYPE.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 300).add(Attributes.MOVEMENT_SPEED, .30).add(Attributes.ATTACK_DAMAGE, 13).add(Attributes.KNOCKBACK_RESISTANCE, .9).add(Attributes.FOLLOW_RANGE, 36).build()); e.put(NODE_TYPE.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1).build()); }); }
    @Override protected void registerGoals() { goalSelector.addGoal(0, new FloatGoal(this)); goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true)); goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16)); goalSelector.addGoal(8, new RandomLookAroundGoal(this)); targetSelector.addGoal(1, new HurtByTargetGoal(this)); targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true)); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(PHASE, 1); b.define(SEALS, 0); b.define(ANIMATION, "idle"); }
    public BlockPos origin() { return origin; } public String challengeKey() { return challengeKey; } public int phase() { return entityData.get(PHASE); } public int sealsBroken() { return entityData.get(SEALS); } public String animationState() { return entityData.get(ANIMATION); }
    public void configure(BlockPos origin, String key) { this.origin = origin; this.challengeKey = key; setCustomName(Component.translatable("boss.guandi.name")); setCustomNameVisible(true); }
    public void triggerAnimation(String state) { entityData.set(ANIMATION, state); }
    public CompoundTag participants() { return getPersistentData().getCompound("Participants").copy(); }
    public void addParticipant(Player p, double amount) { CompoundTag t = getPersistentData().getCompound("Participants"); String id = p.getStringUUID(); t.putDouble(id, t.getDouble(id) + Math.max(0, amount)); getPersistentData().put("Participants", t); }
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) { if (phase() == 2 && source.getEntity() instanceof Player) amount *= .15f; boolean hit = super.hurt(source, amount); if (level() instanceof ServerLevel) refreshPhase(); return hit; }
    public void refreshPhase() { int next = getHealth() <= getMaxHealth() / 3 ? 3 : getHealth() <= getMaxHealth() * 2 / 3 ? 2 : 1; if (next != phase()) { entityData.set(PHASE, next); triggerAnimation(next == 2 ? "seal_awakening" : next == 3 ? "final_resonance" : "idle"); announce(next); if (next == 2) spawnSealNodes(); } }
    @Override protected void customServerAiStep() { super.customServerAiStep(); refreshPhase(); if (skillCooldown > 0) skillCooldown--; if (level() instanceof ServerLevel level) { BossBalance.tick(this, level, 300); if (phase() == 1 && tickCount % 70 == 0) shockwave(level); if (phase() == 3 && tickCount % 55 == 0) combo(level); syncBar(level); } }
    private void announce(int p) { for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(36))) player.displayClientMessage(Component.translatable("boss.qingshi.phase." + p), true); }
    private void warn(String key) { for (Player p : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(14))) p.displayClientMessage(Component.translatable(key), true); }
    private void shockwave(ServerLevel level) { triggerAnimation("shockwave"); warn("boss.qingshi.warn.shockwave"); BossSkillEffects.azureCrescent(level, position()); level.sendParticles(ParticleTypes.ENCHANT, getX(), getY() + 1, getZ(), 40, 3, .2, 3, .05); level.playSound(null, blockPosition(), SoundEvents.IRON_GOLEM_ATTACK, net.minecraft.sounds.SoundSource.HOSTILE, 1.0f, .8f); for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(4.5))) if (p.distanceTo(this) > 1.5 && p.hurt(level.damageSources().mobAttack(this), BossBalance.skill(p, 6))) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(com.example.examplemod.QinglongBladeItem.ARMOR_REND, 60, 0)); }
    private void combo(ServerLevel level) { triggerAnimation("guard_combo"); warn("boss.qingshi.warn.combo"); BossSkillEffects.azureCrescent(level, position()); for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(6))) { p.hurt(level.damageSources().mobAttack(this), BossBalance.skill(p, 5)); if (p.distanceTo(this) > 3) p.push((p.getX()-getX())*.25, .25, (p.getZ()-getZ())*.25); } }
    private void syncBar(ServerLevel level) { var viewers = level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(48), p -> p.isAlive() && !p.isSpectator()); for (ServerPlayer p : List.copyOf(bossBar.getPlayers())) if (!viewers.contains(p)) bossBar.removePlayer(p); viewers.forEach(bossBar::addPlayer); bossBar.setProgress(Math.max(0, getHealth()/getMaxHealth())); }
    private void spawnSealNodes() { if (!(level() instanceof ServerLevel level)) return; for (int i=0;i<3;i++) { double a = i * Math.PI * 2 / 3; QingShiSealNode n = NODE_TYPE.get().create(level); if (n != null) { n.configure(getUUID(), challengeKey, i, origin.offset((int)Math.round(Math.cos(a)*6), 0, (int)Math.round(Math.sin(a)*6))); n.moveTo(getX()+Math.cos(a)*6, getY(), getZ()+Math.sin(a)*6); level.addFreshEntity(n); } } }
    public boolean activateSeal(Player player, int index) { if (level().isClientSide() || phase()!=2 || index<0 || index>2 || (sealsBroken() & (1<<index)) != 0) return false; entityData.set(SEALS, sealsBroken() | (1<<index)); player.displayClientMessage(Component.translatable("boss.qingshi.seal", index+1), true); triggerAnimation("seal_break"); if (sealsBroken()==7) { entityData.set(PHASE, 3); triggerAnimation("final_resonance"); announce(3); } return true; }
    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bossBar.addPlayer(p); } @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bossBar.removePlayer(p); }
    @Override public void die(net.minecraft.world.damagesource.DamageSource source) { if (!level().isClientSide() && !completionHandled) { completionHandled=true; BossFramework.complete(this); } super.die(source); bossBar.removeAllPlayers(); }
    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); t.putLong("Origin", origin.asLong()); t.putString("ChallengeKey", challengeKey); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); if (t.contains("Origin")) origin=BlockPos.of(t.getLong("Origin")); challengeKey=t.getString("ChallengeKey"); setCustomName(Component.translatable("boss.guandi.name")); setCustomNameVisible(true); }

    public static final class QingShiSealNode extends Mob {
        private java.util.UUID bossId; private String key=""; private int index;
        private QingShiSealNode(EntityType<? extends Mob> type, Level level) { super(type, level); setPersistenceRequired(); }
        void configure(java.util.UUID bossId, String key, int index, BlockPos ignored) { this.bossId=bossId; this.key=key; this.index=index; setGlowingTag(true); setCustomName(Component.translatable("entity." + MODID + ".qing_shi_seal_node")); setCustomNameVisible(true); }
        @Override protected void registerGoals() {}
        @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); }
        @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) { if (hand != InteractionHand.MAIN_HAND || !(player instanceof ServerPlayer server) || !(level() instanceof ServerLevel level)) return InteractionResult.PASS; if (!(level.getEntity(bossId) instanceof QingShiBoss boss) || !key.equals(boss.challengeKey())) return InteractionResult.FAIL; return boss.activateSeal(server, index) ? InteractionResult.SUCCESS : InteractionResult.CONSUME; }
        @Override public void tick() { super.tick(); if (level() instanceof ServerLevel level && (!(level.getEntity(bossId) instanceof QingShiBoss boss) || !boss.isAlive() || boss.phase()!=2)) discard(); }
        @Override public boolean isPushable() { return false; }
        @Override public boolean canBeCollidedWith() { return false; }
        @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); if (bossId!=null)t.putUUID("Boss",bossId); t.putString("Key",key); t.putInt("Index",index); }
        @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); if(t.hasUUID("Boss"))bossId=t.getUUID("Boss"); key=t.getString("Key"); index=t.getInt("Index"); }
    }
}
