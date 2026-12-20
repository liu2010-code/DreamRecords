package com.example.examplemod.heritage;

import static com.example.examplemod.DreamRecords.MODID;

import com.example.examplemod.boss.BossFramework;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.*;

import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.UUID;
import java.util.function.Supplier;

public class SiteGuide extends PathfinderMob {
    private static final DeferredRegister<EntityType<?>> TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final EnumMap<Landmark, Supplier<EntityType<SiteGuide>>> GUIDES =
            new EnumMap<>(Landmark.class);

    static {
        define(Landmark.GUANDI, "shrine_guard");
        define(Landmark.KAIYUAN, "guest_monk");
        define(Landmark.QINGJING, "maritime_merchant");
        define(Landmark.CAOAN, "ruins_watcher");
    }

    private static void define(Landmark s, String name) {
        GUIDES.put(
                s,
                TYPES.register(
                        name,
                        () ->
                                EntityType.Builder.<SiteGuide>of(
                                                (type, level) -> new SiteGuide(type, level, s),
                                                MobCategory.CREATURE)
                                        .sized(.6f, 1.95f)
                                        .build(MODID + ":" + name)));
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        bus.addListener(
                (EntityAttributeCreationEvent e) ->
                        GUIDES.values()
                                .forEach(
                                        t ->
                                                e.put(
                                                        t.get(),
                                                        Mob.createMobAttributes()
                                                                .add(Attributes.MAX_HEALTH, 32)
                                                                .add(Attributes.MOVEMENT_SPEED, .26)
                                                                .add(Attributes.ATTACK_DAMAGE, 3)
                                                                .build())));
    }

    public final Landmark site;
    private BlockPos home;

    public BlockPos home() {
        return home;
    }

    SiteGuide(EntityType<? extends SiteGuide> type, Level level, Landmark s) {
        super(type, level);
        site = s;
        setPersistenceRequired();
        if (s == Landmark.GUANDI) {
            goalSelector.addGoal(2, new MeleeAttackGoal(this, 1, false));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
        }
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MoveTowardsRestrictionGoal(this, 1));
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, .7));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    static boolean place(ServerLevel level, Precinct precinct) {
        var pos = precinct.point(0);
        UUID id =
                UUID.nameUUIDFromBytes(
                        (MODID + "/" + precinct.landmark() + "/" + pos.asLong())
                                .getBytes(StandardCharsets.UTF_8));
        if (level.getEntity(id) instanceof SiteGuide existing) {
            if (existing.isAlive()) return true;
            // A tracked but non-ticking chunk can retain a corpse past its normal removal time.
            // Release the old UUID before a later visit attempts to replace it.
            existing.remove(RemovalReason.KILLED);
            return false;
        }
        // Terrain can be available before the entity section becomes visible by UUID.
        // Leave placement to the next visit check until the saved entities have loaded.
        if (!level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(pos))) return false;
        if (!SiteCaches.clear(level, pos)) return false;
        var guide = GUIDES.get(precinct.landmark()).get().create(level);
        if (guide == null) return false;
        guide.setUUID(id);
        guide.home = pos;
        guide.restrictTo(pos, 8);
        double surface =
                level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                        ? 0
                        : level.getBlockState(pos)
                                .getCollisionShape(level, pos)
                                .max(net.minecraft.core.Direction.Axis.Y);
        guide.moveTo(pos.getX() + .5, pos.getY() + surface, pos.getZ() + .5, 180, 0);
        if (guide.site == Landmark.CAOAN) {
            guide.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.BOOK));
            guide.setDropChance(EquipmentSlot.OFFHAND, 0);
        }
        return level.addFreshEntity(guide);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (home == null || tickCount % 20 != 0) return;
        if (!isWithinRestriction()) {
            setTarget(null);
            getNavigation().moveTo(home.getX() + .5, home.getY(), home.getZ() + .5, 1);
        }
        if (site == Landmark.GUANDI && getTarget() == null) {
            for (var p : ((ServerLevel) level()).players()) {
                if (!p.isSpectator()
                        && distanceToSqr(p) < 36
                        && hasLineOfSight(p)
                        && Journal.mark(p, site, "greeted")) {
                    getLookControl().setLookAt(p);
                    p.displayClientMessage(
                            Component.translatable("heritage.guard.greeting"), false);
                }
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (p instanceof ServerPlayer player) {
            if (p.isShiftKeyDown() && p.getItemInHand(hand).isEmpty()) {
                BossFramework.tryStart(player, this);
                return InteractionResult.CONSUME;
            }
            getLookControl().setLookAt(player);
            getNavigation().stop();
            player.openMenu(
                    new SimpleMenuProvider(
                            (id, inv, user) -> new GuideMenu(id, inv, this), getDisplayName()));
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (home != null) tag.putLong("GuideHome", home.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("GuideHome")) {
            home = BlockPos.of(tag.getLong("GuideHome"));
            restrictTo(home, 8);
        }
    }
}
