package com.example.examplemod.technique;

import com.example.examplemod.cultivation.RealmPower;

import com.example.examplemod.cultivation.RealmRules;

import static com.example.examplemod.DreamRecords.MODID;

import com.example.examplemod.cultivation.Cultivation;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class Techniques {
    public static final ResourceKey<Registry<Technique>> KEY = ResourceKey.createRegistryKey(id("technique"));
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);
    private static final Supplier<AttachmentType<TechniqueData>> DATA = ATTACHMENTS.register("techniques", () ->
            AttachmentType.builder(() -> TechniqueData.EMPTY).serialize(TechniqueData.CODEC).copyOnDeath()
                    .sync((holder, recipient) -> holder == recipient, ByteBufCodecs.fromCodec(TechniqueData.CODEC)).build());

    public enum Result {
        LEARNED, FAVORITED, UNFAVORITED, EQUIPPED, UNEQUIPPED, CAST,
        UNKNOWN, LOCKED, ALREADY_LEARNED, NOT_LEARNED, NOT_EQUIPPED, COOLDOWN, NEED_QI, NO_EFFECT, INACTIVE
    }

    public record CastStats(int qi, int power) {}

    private Techniques() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static void register(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(KEY, Technique.CODEC, Technique.CODEC);
    }

    public static TechniqueData data(net.minecraft.world.entity.player.Player player) {
        return player.getData(DATA);
    }

    public static Technique find(Entity entity, ResourceLocation id) {
        return entity.registryAccess().registry(KEY).map(registry -> registry.get(id)).orElse(null);
    }

    static List<Map.Entry<ResourceKey<Technique>, Technique>> catalog(Entity entity) {
        return entity.registryAccess().registryOrThrow(KEY).entrySet().stream()
                .sorted(Comparator.comparing((Map.Entry<ResourceKey<Technique>, Technique> e) -> e.getValue().category())
                        .thenComparing(e -> e.getKey().location())).toList();
    }

    public static boolean meets(net.minecraft.world.entity.player.Player player, Technique technique) {
        return Cultivation.get(player).rank().index() >= technique.rank().index();
    }

    static boolean active(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator();
    }

    public static Result learn(ServerPlayer player, ResourceLocation id) {
        if (!Cultivation.inDream(player)) return Result.INACTIVE;
        if (!active(player)) return Result.INACTIVE;
        Technique technique = find(player, id);
        if (technique == null) return Result.UNKNOWN;
        var data = data(player);
        if (data.learned().containsKey(id)) return Result.ALREADY_LEARNED;
        if (!meets(player, technique)) return Result.LOCKED;
        player.setData(DATA, data.learn(id));
        return Result.LEARNED;
    }

    public static Result favorite(ServerPlayer player, ResourceLocation id) {
        if (find(player, id) == null) return Result.UNKNOWN;
        var data = data(player);
        player.setData(DATA, data.favorite(id));
        return data.favorites().contains(id) ? Result.UNFAVORITED : Result.FAVORITED;
    }

    public static Result equip(ServerPlayer player, ResourceLocation id, boolean remove) {
        var data = data(player);
        if (remove) {
            // A removed or reclassified datapack entry can still be cleared by its saved ID.
            var slot = data.equipped().entrySet().stream().filter(e -> e.getValue().equals(id)).findFirst();
            if (slot.isEmpty()) return Result.NOT_EQUIPPED;
            player.setData(DATA, data.equip(slot.get().getKey(), id, true));
            return Result.UNEQUIPPED;
        }
        Technique technique = find(player, id);
        if (technique == null) return Result.UNKNOWN;
        if (!data.learned().containsKey(id)) return Result.NOT_LEARNED;
        if (!meets(player, technique)) return Result.LOCKED;
        var next = data;
        for (var entry : data.equipped().entrySet()) {
            if (entry.getValue().equals(id)) next = next.equip(entry.getKey(), id, true);
        }
        player.setData(DATA, next.equip(technique.category(), id, false));
        return Result.EQUIPPED;
    }

    static boolean linked(net.minecraft.world.entity.player.Player player, ResourceLocation id, Technique.Link link) {
        if (link.with().equals(id)) return false;
        var data = data(player);
        Technique partner = find(player, link.with());
        return partner != null && link.with().equals(data.equipped().get(partner.category()))
                && meets(player, partner) && data.learned().containsKey(link.with());
    }

    static CastStats stats(net.minecraft.world.entity.player.Player player, ResourceLocation id, Technique technique) {
        var data = data(player);
        int cost = technique.qi();
        int power = technique.power() + data.learned().getOrDefault(id, 0) / 25;
        for (var link : technique.links()) {
            if (linked(player, id, link)) {
                cost -= link.qiDiscount();
                power += link.powerBonus();
            }
        }
        return new CastStats(Math.max(1, cost), power);
    }

    public static Result cast(ServerPlayer player, ResourceLocation id) {
        if (!active(player)) return Result.INACTIVE;
        Technique technique = find(player, id);
        if (technique == null) return Result.UNKNOWN;
        var data = data(player);
        if (!data.learned().containsKey(id)) return Result.NOT_LEARNED;
        if (!id.equals(data.equipped().get(technique.category()))) return Result.NOT_EQUIPPED;
        if (!meets(player, technique)) return Result.LOCKED;
        long now = player.server.overworld().getGameTime();
        if (data.remaining(id, now) > 0) return Result.COOLDOWN;
        var stats = stats(player, id, technique);
        if (!Cultivation.spendQi(player, stats.qi())) return Result.NEED_QI;
        if (!apply(player, technique, stats.power())) {
            Cultivation.restoreQi(player, stats.qi());
            return Result.NO_EFFECT;
        }
        player.setData(DATA, data.cast(id, now, technique.cooldown(), Cultivation.inDream(player)));
        return Result.CAST;
    }

    private static boolean apply(ServerPlayer player, Technique technique, int power) {
        int duration = technique.duration();
        return switch (technique.effect()) {
            case MEND -> {
                if (player.getHealth() >= player.getMaxHealth()) yield false;
                player.heal(RealmPower.power(player, power));
                TechniqueVisuals.ring(player, 1.15);
                yield true;
            }
            case BOLT -> {
                var start = player.getEyePosition();
                var end = start.add(player.getLookAngle().scale(12));
                end = player.level().clip(new net.minecraft.world.level.ClipContext(start, end,
                        net.minecraft.world.level.ClipContext.Block.COLLIDER,
                        net.minecraft.world.level.ClipContext.Fluid.NONE, player)).getLocation();
                var hit = ProjectileUtil.getEntityHitResult(player, start, end,
                        player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1),
                        target -> target instanceof Enemy && target.isAlive() && !player.isAlliedTo(target),
                        start.distanceToSqr(end));
                if (hit == null || RealmRules.tier(hit.getEntity()) > RealmRules.tier(player)
                        || !hit.getEntity().hurt(player.damageSources().indirectMagic(player, player), RealmPower.power(player, power))) yield false;
                TechniqueVisuals.bolt(player, start, hit.getLocation());
                yield true;
            }
            case GUARD -> {
                if (!RealmRules.guard(player, duration + 10 * power, RealmRules.tier(player))) yield false;
                player.serverLevel().sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1, player.getZ(), 20, .45, .55, .45, .1);
                yield true;
            }
            case WIND -> {
                if (!player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration + 10 * power, 1))) yield false;
                player.serverLevel().sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(), 16, .45, .15, .45, .05);
                yield true;
            }
            case ALIGN -> {
                var hostiles = player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
                        player.getBoundingBox().inflate(8 + power), mob -> mob instanceof Enemy && mob.isAlive() && RealmRules.tier(mob) <= RealmRules.tier(player));
                boolean marked = false;
                for (var mob : hostiles) marked |= mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, duration, 0), player);
                if (marked) player.serverLevel().sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1,
                        player.getZ(), 12, .6, .4, .6, .04);
                yield marked;
            }
            case RECALL -> player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, duration + 10 * power, 0));
            case SANCTUARY -> {
                boolean changed = false;
                for (var ally : player.serverLevel().getPlayers(p -> p.isAlive() && !p.isSpectator()
                        && p.distanceToSqr(player) <= 25 && (p == player || player.isAlliedTo(p)))) {
                    int amplifier = Math.min(3, Cultivation.get(ally).rank().realm().ordinal() / 2);
                    changed |= ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, duration + 10 * power, amplifier));
                }
                if (changed) TechniqueVisuals.ring(player, 5);
                yield changed;
            }
        };
    }
}
