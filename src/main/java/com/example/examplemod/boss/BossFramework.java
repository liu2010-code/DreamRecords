package com.example.examplemod.boss;

import static com.example.examplemod.DreamRecords.*;

import com.example.examplemod.heritage.Journal;
import com.example.examplemod.heritage.Landmark;
import com.example.examplemod.heritage.SiteGuide;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Shared server-side lifecycle for all four artifact-spirit encounters. */
@EventBusSubscriber(modid = MODID)
public final class BossFramework {
    private static final String REWARD_PREFIX = "boss.rewarded.";

    private BossFramework() {}

    public static String key(ServerLevel level, Landmark site, BlockPos origin) {
        return level.dimension().location() + "|" + origin.asLong() + "|" + site.name();
    }

    public static boolean tryStart(ServerPlayer player, SiteGuide guide) {
        BlockPos origin = guide.home();
        return origin != null && tryStart(player, guide.site, origin);
    }

    public static boolean tryStart(ServerPlayer player, Landmark site, BlockPos origin) {
        ServerLevel level = player.serverLevel();
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            player.displayClientMessage(Component.translatable("boss.peaceful"), true);
            return false;
        }
        String challengeKey = key(level, site, origin);
        BossChallengeData data = BossChallengeData.get(level);
        // SavedData is the authoritative lock. The entity check covers a narrow save-order
        // window in which a persistent entity has loaded before its world index is read.
        if (data.active(challengeKey)
                || !level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(origin).inflate(32),
                        boss -> boss.isAlive() && ((boss instanceof ArtifactSpiritBoss a && challengeKey.equals(a.challengeKey()))
                                || (boss instanceof QingShiBoss q && challengeKey.equals(q.challengeKey()))
                                || (boss instanceof KaiyuanBoss k && challengeKey.equals(k.challengeKey())) || (boss instanceof QingHuiBoss h && challengeKey.equals(h.challengeKey())) || (boss instanceof MingJiBoss m && challengeKey.equals(m.challengeKey())))).isEmpty()) {
            player.displayClientMessage(Component.translatable("boss.active"), true);
            return false;
        }
        if (site == Landmark.GUANDI) return tryStartQingShi(player, site, origin, challengeKey, data);
        if (site == Landmark.QINGJING) return tryStartQingHui(player, site, origin, challengeKey, data);
        if (site == Landmark.KAIYUAN) return tryStartKaiyuan(player, site, origin, challengeKey, data);
        if (site == Landmark.CAOAN) return tryStartMingJi(player, site, origin, challengeKey, data);
        var boss = ArtifactSpiritBoss.TYPE.get().create(level);
        if (boss == null) return false;
        BlockPos spawn = findSpawn(level, boss, origin);
        if (spawn == null) {
            player.displayClientMessage(Component.translatable("boss.blocked"), true);
            return false;
        }
        boss.moveTo(spawn.getX() + .5, spawn.getY(), spawn.getZ() + .5, player.getYRot() + 180, 0);
        boss.configure(site, origin, challengeKey);
        boss.restrictTo(origin, 32);
        boss.setTarget(player);
        data.start(challengeKey, level.dimension().location().toString(), origin.asLong(), site, boss.getUUID());
        if (!level.addFreshEntity(boss)) {
            data.finish(challengeKey);
            return false;
        }
        player.displayClientMessage(Component.translatable("boss.started", boss.getDisplayName()), true);
        return true;
    }

    private static boolean tryStartMingJi(ServerPlayer player, Landmark site, BlockPos origin, String challengeKey, BossChallengeData data) {
        ServerLevel level = player.serverLevel();
        var boss = MingJiBoss.TYPE.get().create(level);
        if (boss == null) return false;
        BlockPos spawn = findSpawn(level, boss, origin);
        if (spawn == null) { player.displayClientMessage(Component.translatable("boss.blocked"), true); return false; }
        boss.moveTo(spawn.getX() + .5, spawn.getY(), spawn.getZ() + .5, player.getYRot() + 180, 0);
        boss.configure(origin, challengeKey); boss.restrictTo(origin, 32); boss.setTarget(player);
        data.start(challengeKey, level.dimension().location().toString(), origin.asLong(), site, boss.getUUID());
        if (!level.addFreshEntity(boss)) { data.finish(challengeKey); return false; }
        player.displayClientMessage(Component.translatable("boss.started", boss.getDisplayName()), true); return true;
    }

    private static boolean tryStartQingShi(ServerPlayer player, Landmark site, BlockPos origin, String challengeKey, BossChallengeData data) {
        ServerLevel level = player.serverLevel();
        var boss = QingShiBoss.TYPE.get().create(level);
        if (boss == null) return false;
        BlockPos spawn = findSpawn(level, boss, origin);
        if (spawn == null) { player.displayClientMessage(Component.translatable("boss.blocked"), true); return false; }
        boss.moveTo(spawn.getX() + .5, spawn.getY(), spawn.getZ() + .5, player.getYRot() + 180, 0);
        boss.configure(origin, challengeKey);
        boss.restrictTo(origin, 32);
        boss.setTarget(player);
        data.start(challengeKey, level.dimension().location().toString(), origin.asLong(), site, boss.getUUID());
        if (!level.addFreshEntity(boss)) { data.finish(challengeKey); return false; }
        player.displayClientMessage(Component.translatable("boss.started", boss.getDisplayName()), true);
        return true;
    }

    private static boolean tryStartQingHui(ServerPlayer player, Landmark site, BlockPos origin, String challengeKey, BossChallengeData data) {
        ServerLevel level = player.serverLevel(); var boss = QingHuiBoss.TYPE.get().create(level); if (boss == null) return false;
        BlockPos spawn = findSpawn(level, boss, origin); if (spawn == null) { player.displayClientMessage(Component.translatable("boss.blocked"), true); return false; }
        boss.moveTo(spawn.getX()+.5, spawn.getY(), spawn.getZ()+.5, player.getYRot()+180, 0); boss.configure(origin, challengeKey); boss.restrictTo(origin, 32); boss.setTarget(player);
        data.start(challengeKey, level.dimension().location().toString(), origin.asLong(), site, boss.getUUID());
        if (!level.addFreshEntity(boss)) { data.finish(challengeKey); return false; }
        player.displayClientMessage(Component.translatable("boss.started", boss.getDisplayName()), true); return true;
    }
    private static boolean tryStartKaiyuan(ServerPlayer player, Landmark site, BlockPos origin, String challengeKey, BossChallengeData data) {
        ServerLevel level = player.serverLevel();
        var boss = KaiyuanBoss.TYPE.get().create(level);
        if (boss == null) return false;
        BlockPos spawn = findSpawn(level, boss, origin);
        if (spawn == null) { player.displayClientMessage(Component.translatable("boss.blocked"), true); return false; }
        boss.moveTo(spawn.getX()+.5, spawn.getY(), spawn.getZ()+.5, player.getYRot()+180, 0);
        boss.configure(origin, challengeKey); boss.restrictTo(origin, 32); boss.setTarget(player);
        data.start(challengeKey, level.dimension().location().toString(), origin.asLong(), site, boss.getUUID());
        if (!level.addFreshEntity(boss)) { data.finish(challengeKey); return false; }
        player.displayClientMessage(Component.translatable("boss.started", boss.getDisplayName()), true); return true;
    }
    private static BlockPos findSpawn(ServerLevel level, net.minecraft.world.entity.Entity boss, BlockPos origin) {
        List<BlockPos> candidates = List.of(
                origin.offset(2, 0, 0), origin.offset(-2, 0, 0),
                origin.offset(0, 0, 2), origin.offset(0, 0, -2),
                origin.offset(2, 0, 2), origin.offset(-2, 0, -2));
        for (BlockPos candidate : candidates) {
            AABB box = new AABB(candidate).inflate(.45, 1.2, .45);
            if (level.noCollision(boss, box)) return candidate;
        }
        return null;
    }

    @SubscribeEvent
    public static void damage(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof QingHuiBoss hui) { if (event.getNewDamage() > 0 && event.getSource().getEntity() instanceof ServerPlayer p) { hui.addParticipant(p, event.getNewDamage()); if (hui.getTarget()==null) hui.setTarget(p); } return; }
        if (event.getEntity() instanceof MingJiBoss ming) { if (event.getNewDamage() > 0 && event.getSource().getEntity() instanceof ServerPlayer p) { ming.addParticipant(p, event.getNewDamage()); if (ming.getTarget()==null) ming.setTarget(p); } return; }
        if (event.getEntity() instanceof KaiyuanBoss lotus) {
            if (event.getNewDamage() > 0 && event.getSource().getEntity() instanceof ServerPlayer p) { lotus.addParticipant(p, event.getNewDamage()); if (lotus.getTarget()==null) lotus.setTarget(p); }
            return;
        }
        if (!(event.getEntity() instanceof ArtifactSpiritBoss boss) || event.getNewDamage() <= 0) return;
        ServerPlayer player = null;
        if (event.getSource().getEntity() instanceof ServerPlayer direct) player = direct;
        else if (event.getSource().getDirectEntity() instanceof Projectile projectile
                && projectile.getOwner() instanceof ServerPlayer owner) player = owner;
        if (player == null) return;
        boss.addParticipant(player, event.getNewDamage());
        if (boss.getTarget() == null) boss.setTarget(player);
    }

    @SubscribeEvent
    public static void reconcile(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 40 != 0) return;
        BossChallengeData data = BossChallengeData.get(level);
        for (BossChallengeData.Instance instance : data.instances()) {
            if (!instance.dimension().equals(level.dimension().location().toString())) continue;
            BlockPos origin = BlockPos.of(instance.origin());
            // An unloaded origin is a valid suspended challenge. Only release a stale lock after
            // the origin chunk is loaded and the persisted entity is absent.
            if (level.hasChunkAt(origin) && level.getEntity(instance.boss()) == null) {
                data.finish(instance.key());
            }
        }
    }

    public static void complete(ArtifactSpiritBoss boss) {
        if (boss.level() instanceof ServerLevel level)
            completeEncounter(level, boss.challengeKey(), boss.getUUID(), boss.site(), boss.origin(), boss.participants());
    }

    public static void complete(KaiyuanBoss boss) {
        if (boss.level() instanceof ServerLevel level)
            completeEncounter(level, boss.challengeKey(), boss.getUUID(), Landmark.KAIYUAN, boss.origin(), boss.participants());
    }

    public static void complete(QingHuiBoss boss) {
        if (boss.level() instanceof ServerLevel level)
            completeEncounter(level, boss.challengeKey(), boss.getUUID(), Landmark.QINGJING, boss.origin(), boss.participants());
    }

    public static void complete(MingJiBoss boss) {
        if (boss.level() instanceof ServerLevel level)
            completeEncounter(level, boss.challengeKey(), boss.getUUID(), Landmark.CAOAN, boss.origin(), boss.participants());
    }

    public static void complete(QingShiBoss boss) {
        if (boss.level() instanceof ServerLevel level)
            completeEncounter(level, boss.challengeKey(), boss.getUUID(), Landmark.GUANDI, boss.origin(), boss.participants());
    }

    private static void completeEncounter(ServerLevel level, String challengeKey, UUID bossId, Landmark site,
            BlockPos origin, CompoundTag participants) {
        BossChallengeData data = BossChallengeData.get(level);
        data.finish(challengeKey);
        String rewardKey = challengeKey + "|" + bossId;
        if (data.rewardChestCreated(rewardKey)) return;
        BlockPos chestPos = spawnRewardChest(level, site, origin);
        if (chestPos == null) {
            level.getEntitiesOfClass(ServerPlayer.class, new AABB(origin).inflate(32))
                    .forEach(player -> player.displayClientMessage(Component.translatable("boss.reward_chest_blocked"), true));
            return;
        }
        data.recordRewardChest(rewardKey, chestPos.asLong());
        for (String uuidText : participants.getAllKeys()) {
            try {
                ServerPlayer player = level.getServer().getPlayerList().getPlayer(UUID.fromString(uuidText));
                if (player != null) player.displayClientMessage(
                        Component.translatable("boss.reward_chest", chestPos.getX(), chestPos.getY(), chestPos.getZ()), false);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    private static BlockPos spawnRewardChest(ServerLevel level, Landmark site, BlockPos origin) {
        for (BlockPos candidate : List.of(origin, origin.above(), origin.offset(2, 0, 0), origin.offset(-2, 0, 0), origin.offset(0, 0, 2), origin.offset(0, 0, -2))) {
            if (!level.isEmptyBlock(candidate) || !level.isEmptyBlock(candidate.above())
                    || !level.getBlockState(candidate.below()).isFaceSturdy(level, candidate.below(), Direction.UP)) continue;
            if (!level.setBlock(candidate, Blocks.CHEST.defaultBlockState(), 3)) continue;
            if (!(level.getBlockEntity(candidate) instanceof ChestBlockEntity chest)) continue;
            chest.setItem(13, new ItemStack(relic(site)));
            RandomSource random = level.random;
            if (random.nextFloat() < .60f) chest.setItem(11, new ItemStack(Items.EMERALD, 2 + random.nextInt(5)));
            if (random.nextFloat() < .25f) chest.setItem(15, new ItemStack(Items.GOLDEN_APPLE));
            chest.setChanged();
            return candidate;
        }
        return null;
    }

    /** Residual spirits no longer transfer the unique relic to personal inventories. */
    public static boolean claimResidual(ServerPlayer player, Landmark site) {
        player.displayClientMessage(Component.translatable("boss.reward_chest_hint"), true);
        return false;
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clearLegacyPending(player);
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clearLegacyPending(player);
    }

    private static void clearLegacyPending(ServerPlayer player) {
        BossChallengeData data = BossChallengeData.get(player.serverLevel());
        for (Landmark site : List.copyOf(data.pending(player.getUUID()))) data.clearPending(player.getUUID(), site);
    }
    private static net.minecraft.world.item.Item relic(Landmark site) {
        return switch (site) {
            case GUANDI -> QINGLONG_YANYUEDAO.get();
            case KAIYUAN -> KAIYUAN_PRAYER_BEAD.get();
            case QINGJING -> TEAL_HIJAB.get();
            case CAOAN -> WISP_TORCH.get();
        };
    }
}







