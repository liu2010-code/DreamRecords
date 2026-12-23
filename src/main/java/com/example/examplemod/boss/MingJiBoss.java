package com.example.examplemod.boss;

import static com.example.examplemod.DreamRecords.MODID;
import java.util.List;
import java.util.UUID;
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

/** 明寂·燃灯器灵。灯火与谜题均由服务端状态机驱动，不改全局光照。 */
public final class MingJiBoss extends PathfinderMob {
    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<MingJiBoss>> TYPE = TYPES.register("mingji_boss", () -> EntityType.Builder.of(MingJiBoss::new, MobCategory.MONSTER).sized(.95f, 2.6f).clientTrackingRange(12).updateInterval(1).build(MODID + ":mingji_boss"));
    public static final DeferredHolder<EntityType<?>, EntityType<MingJiLamp>> LAMP_TYPE = TYPES.register("mingji_lamp", () -> EntityType.Builder.of(MingJiLamp::new, MobCategory.MISC).sized(.55f, 1.1f).clientTrackingRange(12).updateInterval(1).build(MODID + ":mingji_lamp"));
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(MingJiBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LAMP_MASK = SynchedEntityData.defineId(MingJiBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ROUTE = SynchedEntityData.defineId(MingJiBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RING = SynchedEntityData.defineId(MingJiBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(MingJiBoss.class, EntityDataSerializers.STRING);
    private final ServerBossEvent bar = new ServerBossEvent(Component.translatable("boss.mingji.name"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
    private BlockPos origin = BlockPos.ZERO; private String key = ""; private boolean completed;
    private MingJiBoss(EntityType<? extends MingJiBoss> type, Level level) { super(type, level); setPersistenceRequired(); bar.setCreateWorldFog(false); }
    public static void register(IEventBus bus) { TYPES.register(bus); bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e) -> { e.put(TYPE.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 360).add(Attributes.MOVEMENT_SPEED, .25).add(Attributes.ATTACK_DAMAGE, 13).add(Attributes.KNOCKBACK_RESISTANCE, .95).add(Attributes.FOLLOW_RANGE, 36).build()); e.put(LAMP_TYPE.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1).build()); }); }
    @Override protected void registerGoals() { goalSelector.addGoal(0, new FloatGoal(this)); goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true)); goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16)); goalSelector.addGoal(8, new RandomLookAroundGoal(this)); targetSelector.addGoal(1, new HurtByTargetGoal(this)); targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true)); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(PHASE, 1); b.define(LAMP_MASK, 0); b.define(ROUTE, 0); b.define(RING, 0); b.define(ANIMATION, "idle"); }
    public BlockPos origin() { return origin; } public String challengeKey() { return key; } public int phase() { return entityData.get(PHASE); } public int lampMask() { return entityData.get(LAMP_MASK); } public int routeProgress() { return entityData.get(ROUTE); } public int ringMask() { return entityData.get(RING); } public String animationState() { return entityData.get(ANIMATION); }
    public void configure(BlockPos o, String k) { origin = o; key = k; setCustomName(Component.translatable("boss.mingji.name")); setCustomNameVisible(true); }
    @Override protected void customServerAiStep() { super.customServerAiStep(); if (!(level() instanceof ServerLevel l)) return; BossBalance.tick(this, l, 360); updatePhase(l); if (phase() == 2 && tickCount % 20 == 0) { l.sendParticles(ParticleTypes.END_ROD, origin.getX() + .5, origin.getY() + 1, origin.getZ() + .5, 8, 5, .2, 5, .01); l.playSound(null, blockPosition(), SoundEvents.SOUL_ESCAPE.value(), net.minecraft.sounds.SoundSource.HOSTILE, .5f, .8f); } if (phase() == 3 && ringMask() == 63 && tickCount % 30 == 0) { entityData.set(ANIMATION, "flame_revelation"); BossSkillEffects.silentFlame(l, position()); l.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1, getZ(), 10, 1, .4, 1, .02); for (Player p : l.getEntitiesOfClass(Player.class, getBoundingBox().inflate(4.2))) { p.hurt(l.damageSources().magic(), BossBalance.skill(p, 3)); p.igniteForSeconds(2); } } sync(l); }
    private void updatePhase(ServerLevel l) { int next = phase(); if (phase() == 1 && getHealth() <= getMaxHealth() * 2 / 3) next = 2; else if (phase() == 2 && routeProgress() >= 4 && getHealth() <= getMaxHealth() / 3) next = 3; if (next != phase()) { entityData.set(PHASE, next); entityData.set(ANIMATION, next == 2 ? "shadow_corridor" : next == 3 ? "returning_light" : "idle"); if (next == 2) spawnLamps(l); announce(next); } }
    private void announce(int p) { for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(36))) player.displayClientMessage(Component.translatable("boss.mingji.phase." + p), true); }
    private void spawnLamps(ServerLevel l) { if (!l.getEntitiesOfClass(MingJiLamp.class, new AABB(origin).inflate(12), x -> key.equals(x.challengeKey())).isEmpty()) return; for (int i = 0; i < 6; i++) { MingJiLamp lamp = LAMP_TYPE.get().create(l); if (lamp != null) { lamp.configure(getUUID(), key, i); double a = i * Math.PI / 3; lamp.moveTo(origin.getX() + .5 + Math.cos(a) * 6, origin.getY(), origin.getZ() + .5 + Math.sin(a) * 6); l.addFreshEntity(lamp); } } }
    public boolean interactLamp(Player player, int index) { if (level().isClientSide || index < 0 || index > 5 || !player.isAlive()) return false; if (phase() == 1) { entityData.set(LAMP_MASK, lampMask() ^ (1 << index)); entityData.set(ANIMATION, "lamp_shift"); player.displayClientMessage(Component.translatable("boss.mingji.lamp", index + 1, ((lampMask() & (1 << index)) != 0) ? "明" : "寂"), true); return true; } if (phase() == 2) { int[] route = { 0, 2, 4, 1 }; if (routeProgress() >= route.length) return true; if (index == route[routeProgress()]) { entityData.set(ROUTE, routeProgress() + 1); if (routeProgress() == route.length) { entityData.set(ANIMATION, "route_revealed"); announce(2); } } else { entityData.set(ROUTE, 0); player.displayClientMessage(Component.translatable("boss.mingji.route_reset"), true); } return true; } if (phase() == 3) { int mask = ringMask() | (1 << index); entityData.set(RING, mask); if (mask == 63) { entityData.set(ANIMATION, "final_revelation"); announce(3); } return true; } return false; }
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) { int beforePhase = phase(); float requestedAmount = amount; if (phase() == 1) amount *= (lampMask() & 1) != 0 ? .65f : .35f; else if (phase() == 2 && routeProgress() < 4) amount *= .08f; else if (phase() == 3 && ringMask() != 63) amount *= .15f; else if (phase() == 3) amount *= 1.15f; boolean hurt = super.hurt(source, amount); if (level() instanceof ServerLevel l) { updatePhase(l); if (beforePhase == 1 && phase() == 1 && requestedAmount >= 100) { entityData.set(PHASE, 2); entityData.set(ANIMATION, "shadow_corridor"); spawnLamps(l); announce(2); } else if (beforePhase == 2 && phase() == 2 && requestedAmount >= 100) { entityData.set(PHASE, 3); entityData.set(ANIMATION, "returning_light"); announce(3); } } return hurt; }
    private void sync(ServerLevel l) { var viewers = l.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(48), p -> p.isAlive() && !p.isSpectator()); for (ServerPlayer p : List.copyOf(bar.getPlayers())) if (!viewers.contains(p)) bar.removePlayer(p); viewers.forEach(bar::addPlayer); bar.setProgress(Math.max(0, getHealth() / getMaxHealth())); }
    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bar.addPlayer(p); } @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bar.removePlayer(p); }
    @Override public void die(net.minecraft.world.damagesource.DamageSource s) { if (!level().isClientSide && !completed) { completed = true; BossFramework.complete(this); } super.die(s); bar.removeAllPlayers(); }
    public CompoundTag participants() { return getPersistentData().getCompound("Participants").copy(); } public void addParticipant(Player p, double a) { CompoundTag t = getPersistentData().getCompound("Participants"); String id = p.getStringUUID(); t.putDouble(id, t.getDouble(id) + Math.max(0, a)); getPersistentData().put("Participants", t); }
    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); t.putLong("Origin", origin.asLong()); t.putString("ChallengeKey", key); t.putInt("Phase", phase()); t.putInt("LampMask", lampMask()); t.putInt("Route", routeProgress()); t.putInt("Ring", ringMask()); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); if (t.contains("Origin")) origin = BlockPos.of(t.getLong("Origin")); key = t.getString("ChallengeKey"); if (t.contains("Phase")) entityData.set(PHASE, t.getInt("Phase")); if (t.contains("LampMask")) entityData.set(LAMP_MASK, t.getInt("LampMask")); if (t.contains("Route")) entityData.set(ROUTE, t.getInt("Route")); if (t.contains("Ring")) entityData.set(RING, t.getInt("Ring")); }
    public static final class MingJiLamp extends Mob { private UUID boss; private String key = ""; private int index; private MingJiLamp(EntityType<? extends Mob> t, Level l) { super(t, l); setPersistenceRequired(); } void configure(UUID b, String k, int i) { boss = b; key = k; index = i; setGlowingTag(true); setCustomName(Component.translatable("entity." + MODID + ".mingji_lamp")); setCustomNameVisible(true); } String challengeKey() { return key; } @Override protected void registerGoals() {} @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); } @Override protected InteractionResult mobInteract(Player p, InteractionHand h) { if (h != InteractionHand.MAIN_HAND || !(p instanceof ServerPlayer sp) || !(level() instanceof ServerLevel l) || !(l.getEntity(boss) instanceof MingJiBoss b) || !key.equals(b.challengeKey())) return InteractionResult.PASS; return b.interactLamp(sp, index) ? InteractionResult.SUCCESS : InteractionResult.CONSUME; } @Override public void tick() { super.tick(); if (level() instanceof ServerLevel l && (!(l.getEntity(boss) instanceof MingJiBoss b) || !b.isAlive())) discard(); } @Override public boolean isPushable() { return false; } @Override public boolean canBeCollidedWith() { return false; } @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); if (boss != null) t.putUUID("Boss", boss); t.putString("Key", key); t.putInt("Index", index); } @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); if (t.hasUUID("Boss")) boss = t.getUUID("Boss"); key = t.getString("Key"); index = t.getInt("Index"); } }
}





