package com.example.examplemod.boss;

import static com.example.examplemod.DreamRecords.MODID;

import com.example.examplemod.heritage.Landmark;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Shared, deliberately skill-light entity used by all four artifact-spirit encounters. */
public final class ArtifactSpiritBoss extends PathfinderMob {
    public static final DeferredRegister<EntityType<?>> TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<ArtifactSpiritBoss>> TYPE =
            TYPES.register("artifact_spirit_boss", () -> EntityType.Builder
                    .of(ArtifactSpiritBoss::new, MobCategory.MONSTER)
                    .sized(.85f, 2.4f)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build(MODID + ":artifact_spirit_boss"));

    private static final EntityDataAccessor<Integer> PHASE =
            SynchedEntityData.defineId(ArtifactSpiritBoss.class, EntityDataSerializers.INT);
    private static final String SITE = "BossSite";
    private static final String ORIGIN = "BossOrigin";
    private static final String KEY = "BossKey";
    private static final String PARTICIPANTS = "Participants";

    private final ServerBossEvent bossBar = new ServerBossEvent(
            Component.translatable("entity." + MODID + ".artifact_spirit_boss"),
            BossEvent.BossBarColor.PURPLE,
            BossEvent.BossBarOverlay.PROGRESS);
    private Landmark site = Landmark.GUANDI;
    private BlockPos origin = BlockPos.ZERO;
    private String challengeKey = "";
    private boolean completionHandled;

    private ArtifactSpiritBoss(EntityType<? extends ArtifactSpiritBoss> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        bossBar.setCreateWorldFog(false);
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) ->
                event.put(TYPE.get(), Mob.createMobAttributes()
                        .add(Attributes.MAX_HEALTH, 240)
                        .add(Attributes.MOVEMENT_SPEED, .28)
                        .add(Attributes.ATTACK_DAMAGE, 12)
                        .add(Attributes.KNOCKBACK_RESISTANCE, .8)
                        .add(Attributes.FOLLOW_RANGE, 32)
                        .build()));
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05, true));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, .7));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PHASE, 1);
    }

    public Landmark site() { return site; }
    public BlockPos origin() { return origin; }
    public String challengeKey() { return challengeKey; }
    public int phase() { return entityData.get(PHASE); }

    public void configure(Landmark site, BlockPos origin, String key) {
        this.site = site;
        this.origin = origin;
        this.challengeKey = key;
        setCustomName(Component.translatable("boss." + site.site().path + ".name"));
        setCustomNameVisible(true);
        getPersistentData().putString(SITE, site.name());
        getPersistentData().putLong(ORIGIN, origin.asLong());
        getPersistentData().putString(KEY, key);
    }

    @Override
    public void startSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossBar.removePlayer(player);
    }

    public void addParticipant(Player player, double contribution) {
        CompoundTag participants = getPersistentData().getCompound(PARTICIPANTS);
        String id = player.getStringUUID();
        participants.putDouble(id, participants.getDouble(id) + Math.max(0, contribution));
        getPersistentData().put(PARTICIPANTS, participants);
    }

    public CompoundTag participants() {
        return getPersistentData().getCompound(PARTICIPANTS).copy();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        int next = getHealth() <= getMaxHealth() / 3 ? 3 : getHealth() <= getMaxHealth() * 2 / 3 ? 2 : 1;
        if (next != phase()) {
            entityData.set(PHASE, next);
            if (level() instanceof ServerLevel level)
                level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(32)).forEach(player ->
                        player.displayClientMessage(Component.translatable("boss.phase", next), true));
        }
        if (tickCount % 5 != 0 || !(level() instanceof ServerLevel level)) return;
        syncBossBar(level);
    }

    private void syncBossBar(ServerLevel level) {
        var viewers = level.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class,
                getBoundingBox().inflate(48), player -> player.isAlive() && !player.isSpectator());
        for (var player : java.util.List.copyOf(bossBar.getPlayers()))
            if (!viewers.contains(player)) bossBar.removePlayer(player);
        viewers.forEach(bossBar::addPlayer);
        bossBar.setProgress(Math.max(0, getHealth() / getMaxHealth()));
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        if (!level().isClientSide() && !completionHandled) {
            completionHandled = true;
            BossFramework.complete(this);
        }
        super.die(source);
        bossBar.removeAllPlayers();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(SITE, site.name());
        tag.putLong(ORIGIN, origin.asLong());
        tag.putString(KEY, challengeKey);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        try { site = Landmark.valueOf(tag.getString(SITE)); } catch (IllegalArgumentException ignored) {}
        if (tag.contains(ORIGIN)) origin = BlockPos.of(tag.getLong(ORIGIN));
        challengeKey = tag.getString(KEY);
        if (challengeKey.isEmpty() && !origin.equals(BlockPos.ZERO) && level() instanceof ServerLevel serverLevel)
            challengeKey = BossFramework.key(serverLevel, site, origin);
        setCustomName(Component.translatable("boss." + site.site().path + ".name"));
        setCustomNameVisible(true);
    }
}
