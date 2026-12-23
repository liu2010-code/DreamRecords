package com.example.examplemod;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import javax.annotation.Nullable;

import static com.example.examplemod.DreamRecords.*;

@EventBusSubscriber(modid = MODID)
public final class DreamGate extends Entity {
    public static final ResourceKey<Level> DREAM = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(MODID, "citong_dream"));
    static final int DOWNSWING = 8, IMPACT = 11, OPENING = 16, OPEN_TIME = 200;
    static final float WIDTH = 1.68F, HEIGHT = 2.65F;
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    static final Supplier<EntityType<DreamGate>> TYPE = ENTITIES.register("dream_gate", () -> EntityType.Builder.<DreamGate>of(DreamGate::new, MobCategory.MISC)
            .sized(WIDTH, HEIGHT).noSave().noSummon().fireImmune().clientTrackingRange(8).build("dream_gate"));
    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);
    static final Supplier<AttachmentType<Long>> AXE_STRIKE = ATTACHMENTS.register("gate_axe_strike", () ->
            AttachmentType.builder(() -> -1L).sync(net.minecraft.network.codec.ByteBufCodecs.VAR_LONG).build());
    private static final Supplier<AttachmentType<Vec3>> OVERWORLD_EXIT = exitPoint("overworld_exit");
    private static final Supplier<AttachmentType<Vec3>> DREAM_EXIT = exitPoint("dream_exit");
    private static final EntityDataAccessor<Long> CREATED = SynchedEntityData.defineId(DreamGate.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> NORMAL_X = SynchedEntityData.defineId(DreamGate.class, EntityDataSerializers.BOOLEAN);
    private BlockPos statueRoot;
    private Direction statueFacing;
    private boolean struck;
    private final Set<UUID> touching = new HashSet<>();

    private DreamGate(EntityType<DreamGate> type, Level level) { super(type, level); noPhysics = true; }
    private static Supplier<AttachmentType<Vec3>> exitPoint(String id) {
        return ATTACHMENTS.register(id, () -> AttachmentType.builder(() -> Vec3.ZERO).serialize(Vec3.CODEC).copyOnDeath().build());
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { builder.define(CREATED, 0L).define(NORMAL_X, false); }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override public boolean isAttackable() { return false; }
    @Override public AABB getBoundingBoxForCulling() {
        long age = age();
        return age >= IMPACT - 2 && age < IMPACT + 6 ? getBoundingBox().inflate(12, 0, 12).expandTowards(0, 54, 0) : getBoundingBox();
    }
    boolean normalX() { return entityData.get(NORMAL_X); }
    long age() { return level().getGameTime() - entityData.get(CREATED); }

    // Every gate is placed within the interaction range of its source carving.
    static void closeAt(ServerLevel level, BlockPos root) {
        for (var gate : level.getEntitiesOfClass(DreamGate.class, new AABB(root).inflate(16), gate -> root.equals(gate.statueRoot))) gate.discard();
    }

    static void open(ServerPlayer player, BlockPos clicked, Vec3 hit) {
        var level = player.serverLevel();
        if (level.getServer().getLevel(level.dimension() == DREAM ? Level.OVERWORLD : DREAM) == null) {
            player.displayClientMessage(Component.translatable("message.dreamrecords.dream_unavailable"), true);
            return;
        }
        var part = level.getBlockState(clicked);
        BlockPos root = LaojunyanBlock.rootOf(clicked, part);
        Direction facing = part.getValue(LaojunyanBlock.FACING);
        if (level.getBlockState(root) != part.setValue(LaojunyanBlock.PART, 0)) return;
        if (!level.getEntitiesOfClass(DreamGate.class, new AABB(root).inflate(16), g -> root.equals(g.statueRoot)).isEmpty()) return;
        Vec3 offset = new Vec3(hit.x - player.getX(), 0, hit.z - player.getZ());
        Vec3 approach = offset.horizontalDistanceSqr() < 0.01 ? Vec3.atLowerCornerOf(player.getDirection().getNormal()) : offset.normalize();
        Vec3 feet = player.position().add(approach.scale(Math.max(0, offset.length() - .85)));
        var gate = new DreamGate(TYPE.get(), level);
        gate.statueRoot = root;
        gate.statueFacing = facing;
        gate.setPos(feet);
        gate.entityData.set(CREATED, level.getGameTime());
        gate.entityData.set(NORMAL_X, Math.abs(approach.x) > Math.abs(approach.z));
        if (level.addFreshEntity(gate)) {
            player.setData(AXE_STRIKE, level.getGameTime());
            level.playSound(null, gate.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, .55F, .65F);
        }
    }

    @Override public void tick() {
        if (!(level() instanceof ServerLevel source)) return;
        var rootState = source.getBlockState(statueRoot);
        if (!rootState.is(LAOJUNYAN.get()) || rootState.getValue(LaojunyanBlock.PART) != 0 || rootState.getValue(LaojunyanBlock.FACING) != statueFacing) {
            discard();
            return;
        }
        long age = age();
        if (age >= OPENING + OPEN_TIME) { discard(); return; }
        if (age == DOWNSWING) source.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, .9F, .65F);
        if (!struck && age >= IMPACT) {
            struck = true;
            if (age < OPENING) {
                source.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.4F, .76F);
                source.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 2.5F, .82F);
                source.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.2, getZ(), 8, .18, .38, .18, .14);
            }
        }
        var slab = getBoundingBox().deflate(normalX() ? WIDTH/2 - .09 : 0, 0, normalX() ? 0 : WIDTH/2 - .09);
        for (var player : List.copyOf(source.players())) {
            UUID id = player.getUUID();
            if (!player.isAlive() || player.isSpectator() || !slab.intersects(player.getBoundingBox())) {
                touching.remove(id);
            } else if (touching.add(id) && age >= OPENING && enter(player, source)) {
                discard();
                return;
            }
        }
    }

    @SubscribeEvent public static void rememberDeparture(EntityTravelToDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var from = player.level().dimension();
        if (from != event.getDimension() && (from == DREAM || from == Level.OVERWORLD)) {
            player.setData(from == DREAM ? DREAM_EXIT : OVERWORLD_EXIT, player.position());
        }
    }

    private boolean enter(ServerPlayer player, ServerLevel source) {
        boolean returning = source.dimension() == DREAM;
        if (!returning && !com.example.examplemod.quest.StoryJournal.compassReady(player)) {
            player.displayClientMessage(Component.literal("请先合成八方云界盘，再入梦。"), true);
            return false;
        }
        var target = source.getServer().getLevel(returning ? Level.OVERWORLD : DREAM);
        if (target == null) return false;
        var memory = returning ? OVERWORLD_EXIT : DREAM_EXIT;
        Vec3 remembered = player.hasData(memory) ? player.getData(memory) : null;
        Vec3 landing = findLanding(target, player, remembered, returning ? target.getSharedSpawnPos() : BlockPos.ZERO);
        if (landing == null) {
            player.displayClientMessage(Component.translatable("message.dreamrecords.dream_unavailable"), true);
            return false;
        }
        var inventory = player.getInventory();
        int slot = inventory.getFreeSlot();
        ItemEntity displaced = null;
        if (slot < 0) {
            slot = player.getRandom().nextInt(inventory.items.size() - 1);
            if (slot >= inventory.selected) slot++;
            displaced = new ItemEntity(source, player.getX(), player.getY() + 0.5, player.getZ(), inventory.getItem(slot).copy());
            displaced.setDefaultPickUpDelay();
            if (!source.addFreshEntity(displaced)) return false;
        }
        player.stopRiding();
        var transition = new DimensionTransition(target, landing, Vec3.ZERO, player.getYRot(), player.getXRot(), DimensionTransition.PLACE_PORTAL_TICKET);
        if (player.changeDimension(transition) == null) {
            if (displaced != null) displaced.discard();
            return false;
        }
        player.fallDistance = 0;
        // Removing the root dismantles exactly this multiblock, with no loot roll.
        if (!isRemoved() && source.removeBlock(statueRoot, false)) {
            inventory.setItem(slot, LAOJUNYAN_ITEM.toStack());
            inventory.setChanged();
        } else if (displaced != null) {
            displaced.discard();
        }
        player.displayClientMessage(Component.translatable(returning ? "message.dreamrecords.return_overworld" : "dimension.dreamrecords.citong_dream"), true);
        return true;
    }

    @Nullable private static Vec3 findLanding(ServerLevel level, ServerPlayer player, @Nullable Vec3 saved, BlockPos fallback) {
        if (saved != null) {
            var pos = BlockPos.containing(saved);
            if (!level.isOutsideBuildHeight(pos) && !level.isOutsideBuildHeight(pos.above()) && level.getWorldBorder().isWithinBounds(pos)) {
                level.getChunk(pos);
                var box = player.getBoundingBox().move(saved.subtract(player.position()));
                if (level.noCollision(player, box) && !level.containsAnyLiquid(box)) return saved;
            }
        }
        var origin = saved == null ? fallback : BlockPos.containing(saved);
        BlockPos center = level.getWorldBorder().clampToBounds(origin.getX(), 0, origin.getZ());
        for (BlockPos column : BlockPos.spiralAround(center, 8, Direction.EAST, Direction.SOUTH)) {
            if (!level.getWorldBorder().isWithinBounds(column)) continue;
            int surface = level.getChunk(column).getHeight(Heightmap.Types.MOTION_BLOCKING, column.getX(), column.getZ());
            BlockPos floor = column.atY(surface), feet = floor.above();
            if (!level.isOutsideBuildHeight(floor) && !level.isOutsideBuildHeight(feet.above()) && level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)
                    && level.isEmptyBlock(feet) && level.isEmptyBlock(feet.above())) return Vec3.atBottomCenterOf(feet);
        }
        return null;
    }
}
