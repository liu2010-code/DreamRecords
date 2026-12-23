package com.example.examplemod.cultivation;

import static com.example.examplemod.DreamRecords.MODID;

import com.example.examplemod.quest.SpecialQuests;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@EventBusSubscriber(modid = MODID)
public final class Cultivation {
    public enum Result { SUCCESS, INACTIVE, FINAL_RANK, NEED_XP, NEED_QI, LOCKED, NO_EFFECT }
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);
    private static final Supplier<AttachmentType<CultivationData>> DATA = ATTACHMENTS.register("cultivation", () ->
            AttachmentType.builder(CultivationData::initial).serialize(CultivationData.CODEC).copyOnDeath()
                    .sync((holder, recipient) -> holder == recipient, ByteBufCodecs.fromCodec(CultivationData.CODEC)).build());
    private static final ResourceLocation BONUS = ResourceLocation.fromNamespaceAndPath(MODID, "cultivation_rank");

    private Cultivation() {}
    public static CultivationData get(Player player) { return player.getData(DATA); }

    public static boolean inDream(Player player) {
        return player.level().dimension().equals(com.example.examplemod.DreamGate.DREAM)
                || player instanceof ServerPlayer p && com.example.examplemod.gametest.GameTestPlayers.simulatedDream(p);
    }

    private static boolean active(ServerPlayer player) { return player.isAlive() && !player.isSpectator(); }

    private static void update(ServerPlayer player, CultivationData next) {
        if (!next.equals(get(player))) player.setData(DATA, next);
    }

    /** Call on the server thread when a quest, consumable or other activity awards practice. */
    public static void awardExperience(ServerPlayer player, long amount) {
        if (amount < 0) throw new IllegalArgumentException("Experience award must be nonnegative");
        if (inDream(player)) update(player, get(player).gain(amount, 0));
    }

    public static void restoreQi(ServerPlayer player, int amount) {
        if (amount < 0) throw new IllegalArgumentException("Qi recovery must be nonnegative");
        update(player, get(player).gain(0, amount));
    }

    public static boolean spendQi(ServerPlayer player, int amount) {
        if (amount < 0) throw new IllegalArgumentException("Qi cost must be nonnegative");
        var data = get(player).gain(0, 0);
        if (!active(player) || data.qi() < amount) return false;
        update(player, new CultivationData(data.rank(), data.experience(), data.qi() - amount));
        return true;
    }

    public static Result breakthrough(ServerPlayer player) {
        return breakthrough(player, false);
    }

    public static Result pillBreakthrough(ServerPlayer player) {
        return breakthrough(player, true);
    }

    private static Result breakthrough(ServerPlayer player, boolean pill) {
        if (!active(player) || !inDream(player)) return Result.INACTIVE;
        var data = get(player).gain(0, 0);
        if (data.rank().isLast()) return Result.FINAL_RANK;
        if (!SpecialQuests.canAdvance(player, data.rank(), false)) return Result.LOCKED;
        var stats = data.stats();
        if (!pill && data.experience() < stats.breakthroughXp()) return Result.NEED_XP;
        if (data.qi() < stats.breakthroughQi()) return Result.NEED_QI;
        Rank next = Rank.ORDER.get(data.rank().index() + 1);
        int remaining = Math.min(data.qi() - stats.breakthroughQi(), CultivationConfig.stats(next).maxQi());
        update(player, new CultivationData(next, pill ? data.experience() : data.experience() - stats.breakthroughXp(), remaining));
        applyAttributes(player, CultivationConfig.stats(next));
        return Result.SUCCESS;
    }

    public static Result use(ServerPlayer player, CultivationAbility ability) {
        if (!active(player)) return Result.INACTIVE;
        var data = get(player).gain(0, 0);
        if (!ability.unlocked(data.rank())) return Result.LOCKED;
        int cost = ability.cost();
        if (!spendQi(player, cost)) return Result.NEED_QI;
        if (!ability.apply(player)) {
            restoreQi(player, cost);
            return Result.NO_EFFECT;
        }
        return Result.SUCCESS;
    }

    private static void bonus(ServerPlayer player, Holder<Attribute> type, double amount) {
        var attribute = player.getAttribute(type);
        var existing = attribute.getModifier(BONUS);
        if (existing != null && existing.amount() == amount) return;
        if (existing != null) attribute.removeModifier(BONUS);
        if (amount != 0) attribute.addPermanentModifier(new AttributeModifier(BONUS, amount, AttributeModifier.Operation.ADD_VALUE));
    }

    private static void applyAttributes(ServerPlayer player, CultivationConfig.Stats stats) {
        var rank = get(player).rank();
        float previous = player.getMaxHealth();
        bonus(player, Attributes.ARMOR, RealmPower.armor(rank));
        bonus(player, Attributes.ARMOR_TOUGHNESS, RealmPower.toughness(rank));
        bonus(player, Attributes.MAX_HEALTH, stats.bonusHealth());
        bonus(player, Attributes.ATTACK_DAMAGE, stats.bonusDamage());
        if (previous != player.getMaxHealth() && previous > 0)
            player.setHealth(player.getHealth() / previous * player.getMaxHealth());
    }

    private static void refresh(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            var data = get(player).gain(0, 0);
            update(serverPlayer, data);
            applyAttributes(serverPlayer, data.stats());
            serverPlayer.syncData(DATA);
        }
    }

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) { refresh(event.getEntity()); }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent event) { refresh(event.getEntity()); }
    @SubscribeEvent public static void travel(PlayerEvent.PlayerChangedDimensionEvent event) { refresh(event.getEntity()); }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0 || !active(player)) return;
        var data = get(player);
        var stats = data.stats();
        applyAttributes(player, stats);
        int practice = inDream(player) && player.isShiftKeyDown() && player.onGround() ? stats.practicePerSecond() : 0;
        long earned = practice;
        if (practice > 0) {
            earned += com.example.examplemod.arts.Arts.affinity(player,
                    com.example.examplemod.technique.Technique.Category.HEART);
            if (com.example.examplemod.sect.SectSites.meditating(player)) earned += 2;
            earned += com.example.examplemod.arts.Abodes.practice(player);
            earned += com.example.examplemod.arts.VeinPractice.bonus(player, practice);
        }
        update(player, data.gain(earned, stats.regenPerSecond()));
    }
}
