package com.example.examplemod.cultivation;

import java.util.UUID;
import net.minecraft.util.Mth;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SwordFlight extends Entity {
    private static final EntityDataAccessor<Boolean> SEATED = SynchedEntityData.defineId(SwordFlight.class, EntityDataSerializers.BOOLEAN);
    private static final double[] SPEED = {0, .31, .45, .56, .70, .82, .96};
    private UUID owner;
    private Vec3 velocity = Vec3.ZERO;
    private boolean landing;
    private int burst;
    private int movingTicks;
    private int blockedTicks;
    private static final int BLOCKED_LIMIT = 40;

    public SwordFlight(EntityType<? extends SwordFlight> type, Level level) { super(type, level); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { builder.define(SEATED, false); }
    @Override public boolean shouldRiderSit() { return entityData.get(SEATED); }

    @Override public Vec3 getPassengerRidingPosition(Entity passenger) {
        if (shouldRiderSit()) return super.getPassengerRidingPosition(passenger);
        // Vanilla subtracts the passenger's vehicle attachment when positioning its feet.
        return position().add(0, .10, 0).add(passenger.getVehicleAttachmentPoint(this));
    }

    @Override public boolean isPickable() { return isAlive(); }
    @Override public boolean canRiderInteract() { return true; }
    @Override public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.getVehicle() != this) return InteractionResult.PASS;
        if (player instanceof ServerPlayer rider && !togglePosture(rider)) return InteractionResult.FAIL;
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    private boolean togglePosture(ServerPlayer rider) {
        if (landing || !rider.getUUID().equals(owner) || !rider.isAlive() || rider.isSpectator()) return false;
        entityData.set(SEATED, !shouldRiderSit());
        return true;
    }

    public static int land(ServerPlayer rider) {
        if (!(rider.getVehicle() instanceof SwordFlight sword) || !rider.getUUID().equals(sword.owner)) return 0;
        sword.landing = true;
        return 1;
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override protected boolean canAddPassenger(Entity entity) {
        return getPassengers().isEmpty() && entity.getUUID().equals(owner);
    }

    private static int tier(ServerPlayer player) { return Cultivation.get(player).rank().realm().ordinal(); }

    public static boolean toggle(ServerPlayer p) {
        if (p.getVehicle() instanceof SwordFlight sword) return sword.togglePosture(p);
        if (tier(p) == 0 || !p.onGround() || p.isPassenger() || !p.isAlive() || p.isSpectator()
                || !p.isHolding(RealmCombat.FLYING_SWORD.get())
                || p.level().noCollision(p,p.getBoundingBox().move(0,-.08,0))) return message(p, "flight.unavailable");
        var sword = RealmCombat.FLIGHT.get().create(p.level());
        if (sword == null) return false;
        sword.owner = p.getUUID();
        sword.moveTo(p.getX(), p.getY() + .12, p.getZ(), p.getYRot(), 0);
        if (!sword.clear(p, new Vec3(0,.25,0))) return message(p, "flight.obstacle");
        if (!Cultivation.spendQi(p, 3)) return message(p, "technique.result.need_qi");
        if (!p.level().addFreshEntity(sword) || !p.startRiding(sword)) {
            sword.discard();
            Cultivation.restoreQi(p, 3);
            return false;
        }
        p.displayClientMessage(Component.translatable("flight.controls"), true);
        return true;
    }

    private static boolean message(ServerPlayer p, String key) {
        p.displayClientMessage(Component.translatable(key), true);
        return false;
    }

    public static int dash(ServerPlayer p) {
        int tier = tier(p);
        if (!(p.getVehicle() instanceof SwordFlight sword) || !p.getUUID().equals(sword.owner)
                || tier < 3 || sword.landing || !p.isAlive() || p.isSpectator() || !p.isHolding(RealmCombat.FLYING_SWORD.get())
                || p.server.overworld().getGameTime() < p.getData(RealmCombat.DASH_READY)
                || !sword.clear(p, p.getLookAngle().scale(.22))
                || !Cultivation.spendQi(p, tier >= 5 ? 9 : 5)) {
            message(p, "flight.dash_unavailable");
            return 0;
        }
        sword.burst = tier >= 5 ? 12 + 3 * (tier - 5) : 5;
        p.setData(RealmCombat.DASH_READY, p.server.overworld().getGameTime() + (tier == 6 ? 45 : 70));
        return 1;
    }

    private boolean clear(ServerPlayer rider, Vec3 step) {
        var body = getBoundingBox();
        var above = new AABB(body.minX, body.minY, body.minZ, body.maxX, body.maxY + rider.getBbHeight() + .1, body.maxZ);
        var swept = above.expandTowards(step);
        var border = level().getWorldBorder();
        return swept.minX >= border.getMinX() && swept.maxX <= border.getMaxX()
                && swept.minZ >= border.getMinZ() && swept.maxZ <= border.getMaxZ() && swept.minY >= level().getMinBuildHeight()
                && (rider.isCreative() || swept.maxY < level().getMaxBuildHeight())
                // The 3D overload rejects boxes entirely above build height, even in loaded chunks.
                && level().hasChunksAt(Mth.floor(swept.minX), Mth.floor(swept.minZ), Mth.floor(swept.maxX), Mth.floor(swept.maxZ))
                && level().noCollision(this, swept);
    }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (!(getFirstPassenger() instanceof ServerPlayer p) || !p.getUUID().equals(owner) || !p.isAlive()) {
            discard();
            return;
        }
        int tier = tier(p);
        int cost = 2 + tier / 3;
        if (!p.isHolding(RealmCombat.FLYING_SWORD.get()) || tier == 0 || p.isSpectator()
                || movingTicks == 9 && Cultivation.get(p).qi() < cost) landing = true;
        Vec3 target = tickCount <= 6 ? new Vec3(0,.12,0) : p.getLookAngle().scale(SPEED[tier]);
        if (burst > 0 && !landing) {
            target = p.getLookAngle().scale(tier >= 5 ? 1.7 + (tier - 5) * .45 : 1.05);
            burst--;
        }
        velocity = landing ? new Vec3(0,-.18,0) : velocity.lerp(target, .16 + tier * .09);
        setYRot(p.getYRot());
        p.fallDistance = 0;
        // Short swept segments cover both blade and rider, including sword-escape bursts.
        int segments = Math.max(1, (int)Math.ceil(velocity.length() / .22));
        Vec3 step = velocity.scale(1.0 / segments);
        Vec3 before = position();
        for (int i = 0; i < segments; i++) {
            if (!clear(p, step)) {
                if (landing) discard();
                velocity = Vec3.ZERO;
                burst = 0;
                break;
            }
            move(MoverType.SELF, step);
        }
        if (isRemoved()) return;
        if (!landing) {
            if (position().distanceToSqr(before) > 1.0E-8) {
                blockedTicks = 0;
                if (++movingTicks == 10) {
                    movingTicks = 0;
                    if (!Cultivation.spendQi(p, cost)) landing = true;
                }
            } else {
                if (++blockedTicks == 1) message(p, "flight.blocked");
                if (blockedTicks >= BLOCKED_LIMIT) {
                    landing = true;
                    message(p, "flight.auto_land");
                }
            }
        }
        if (tickCount % 4 == 0) p.serverLevel().sendParticles(RealmCombat.RITUAL_SPARK.get(), getX(), getY(), getZ(), 2, .12, .02, .12, .01);
    }

    @Override protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (passenger instanceof ServerPlayer p && p.isAlive()) {
            p.fallDistance = 0;
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, false, false));
        }
    }
}
