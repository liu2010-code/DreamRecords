package com.example.examplemod.relic;

import com.example.examplemod.cultivation.RealmPower;

import static com.example.examplemod.DreamRecords.MODID;
import static com.example.examplemod.DreamRecords.RAW_LING_STONE_ITEM;

import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.technique.Techniques;
import com.example.examplemod.mineral.OreQuality;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@EventBusSubscriber(modid = MODID)
public final class Relics {
    public static final ResourceKey<Registry<Relic>> KEY = ResourceKey.createRegistryKey(Techniques.id("relic"));
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);
    static final Supplier<AttachmentType<RelicState>> DATA = ATTACHMENTS.register("relic_collection", () ->
            AttachmentType.builder(() -> RelicState.EMPTY).serialize(RelicState.CODEC).copyOnDeath()
                    .sync((holder, recipient) -> holder == recipient, ByteBufCodecs.fromCodec(RelicState.CODEC)).build());
    private static final ResourceLocation MODIFIER = Techniques.id("equipped_relic");
    enum Action { BIND, FAVORITE, EQUIP, UNEQUIP, CAST, TRAIN, ADVANCE, REPAIR, REFINE, INSCRIBE }
    enum Result {
        BOUND, FAVORITED, UNFAVORITED, EQUIPPED, UNEQUIPPED, CAST, TRAINED, ADVANCED, REPAIRED,
        INACTIVE, UNKNOWN, LOCKED, ALREADY_BOUND, UNBOUND, NOT_EQUIPPED, EXHAUSTED, COOLDOWN,
        NEED_QI, NO_EFFECT, MAX_LEVEL, NEED_LEVEL, MAX_STAGE, NEED_MATERIAL, INTACT, NEED_VESSEL, NEED_EMBER, NEED_JADE
    }
    record Stats(int qi, int power, boolean linked) {}
    private Relics() {}

    public static void register(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(KEY, Relic.CODEC, Relic.CODEC);
    }
    static RelicState data(Player p) { return p.getData(DATA); }
    static Relic find(Player p, ResourceLocation id) { return p.registryAccess().registryOrThrow(KEY).get(id); }
    static List<ResourceLocation> catalog(Player p) {
        return p.registryAccess().registryOrThrow(KEY).entrySet().stream()
                .sorted(Comparator.comparingInt((Map.Entry<ResourceKey<Relic>, Relic> e) -> e.getValue().rank().index())
                        .thenComparing(e -> e.getKey().location()))
                .map(e -> e.getKey().location()).toList();
    }

    public static boolean hasActiveRelic(Player p) {
        var state = data(p);
        var id = state.equipped().orElse(null);
        if (id == null) return false;
        var relic = find(p, id);
        var bond = state.collection().get(id);
        return relic != null && bond != null && meets(p, relic, bond) && bond.wear() < relic.capacity(bond);
    }

    /** A bounded combat rating used by encounter balancing. It is intentionally not the raw relic power. */
    public static int combatRating(Player p) {
        try {
            var id = data(p).equipped().orElse(null);
            if (id == null) return 0;
            var relic = find(p, id);
            var bond = data(p).collection().get(id);
            if (relic == null || bond == null || !meets(p, relic, bond) || bond.wear() >= relic.capacity(bond)) return 0;
            return Math.max(0, Math.min(12, stats(p, relic, bond).power()));
        } catch (RuntimeException ignored) {
            return 0;
        }
    }

    static boolean meets(Player p, Relic r, RelicState.Bond bond) {
        var rank = Cultivation.get(p).rank();
        return rank.index() >= r.rank().index() && rank.realm().ordinal() >= r.stage(bond);
    }

    static Stats stats(Player p, Relic r, RelicState.Bond bond) {
        int qi = r.qi(), power = r.power() + bond.level() - 1 + bond.promotions() * 5 + 2 * bond.inscriptions();
        boolean linked = false;
        var techniques = Techniques.data(p);
        for (var link : r.links()) {
            var partner = Techniques.find(p, link.with());
            if (partner != null && techniques.learned().containsKey(link.with())
                    && link.with().equals(techniques.equipped().get(partner.category()))
                    && Cultivation.get(p).rank().index() >= partner.rank().index()) {
                linked = true;
                qi -= link.qiDiscount();
                power += link.powerBonus();
            }
        }
        return new Stats(Math.max(1, qi), power, linked);
    }

    static Result bind(ServerPlayer p, ResourceLocation id) {
        return bind(p, id, ItemStack.EMPTY);
    }

    static Result bind(ServerPlayer p, ResourceLocation id, ItemStack vessel) {
        if (!p.isAlive() || p.isSpectator()) return Result.INACTIVE;
        var r = find(p, id);
        if (r == null) return Result.UNKNOWN;
        if (data(p).collection().containsKey(id)) return Result.ALREADY_BOUND;
        if (!meets(p, r, RelicState.Bond.NEW)) return Result.LOCKED;
        int purity = OreQuality.grade(vessel);
        int bonus = OreQuality.effective(vessel, r.durability()) - r.durability();
        p.setData(DATA, data(p).put(id, new RelicState.Bond(1, 0, 0, 0, 0, 0, purity, bonus)));
        return Result.BOUND;
    }

    static Result act(ServerPlayer p, ResourceLocation id, Action action) {
        if (!p.isAlive() || p.isSpectator()) return Result.INACTIVE;
        var state = data(p);
        boolean equipped = state.equipped().filter(id::equals).isPresent();
        if (action == Action.UNEQUIP) {
            if (!equipped) return Result.NOT_EQUIPPED;
            update(p, state.equip(Optional.empty()));
            return Result.UNEQUIPPED;
        }
        var r = find(p, id);
        if (r == null) return Result.UNKNOWN;
        if (action == Action.BIND) {
            var vessel = RelicVessel.findCarried(p, id);
            if (vessel.isEmpty()) return Result.NEED_VESSEL;
            return RelicVessel.bindStack(p, vessel);
        }
        if (action == Action.FAVORITE) {
            p.setData(DATA, state.toggle(id));
            return state.favorites().contains(id) ? Result.UNFAVORITED : Result.FAVORITED;
        }
        var bond = state.collection().get(id);
        if (bond == null) return Result.UNBOUND;
        if (!meets(p, r, bond)) return Result.LOCKED;
        return switch (action) {
            case EQUIP -> {
                if (bond.wear() >= r.capacity(bond)) yield Result.EXHAUSTED;
                update(p, state.equip(Optional.of(id)));
                yield Result.EQUIPPED;
            }
            case CAST -> {
                if (!equipped) yield Result.NOT_EQUIPPED;
                if (bond.wear() >= r.capacity(bond)) yield Result.EXHAUSTED;
                long now = p.server.overworld().getGameTime();
                if (now < bond.readyAt()) yield Result.COOLDOWN;
                var stats = stats(p, r, bond);
                if (!Cultivation.spendQi(p, stats.qi())) yield Result.NEED_QI;
                if (!RelicSkills.cast(p, r, stats.power(), r.stage(bond))) {
                    Cultivation.restoreQi(p, stats.qi());
                    yield Result.NO_EFFECT;
                }
                update(p, state.put(id, bond.cast(now + r.cooldown())));
                yield Result.CAST;
            }
            case TRAIN -> {
                if (bond.level() >= RelicState.Bond.MAX_LEVEL) yield Result.MAX_LEVEL;
                if (!pay(p, 1)) yield Result.NEED_MATERIAL;
                update(p, state.put(id, bond.grow(4)));
                yield Result.TRAINED;
            }
            case REFINE -> {
                if (bond.level() >= RelicState.Bond.MAX_LEVEL) yield Result.MAX_LEVEL;
                var ember = p.getOffhandItem();
                if (!ember.is(com.example.examplemod.arts.Arts.mineral("ember_crystal"))) yield Result.NEED_EMBER;
                if (!OreQuality.canRefine(p, ember)) yield Result.LOCKED;
                if (!Cultivation.spendQi(p, 6)) yield Result.NEED_QI;
                int growth = OreQuality.scaled(p.registryAccess(), "relic_growth", OreQuality.grade(ember),
                        stats(p, r, bond).linked() ? 10 : 8);
                ember.consume(1, p);
                update(p, state.put(id, bond.grow(growth)));
                yield Result.TRAINED;
            }
            case ADVANCE, INSCRIBE -> {
                if (r.stage(bond) >= 6) yield Result.MAX_STAGE;
                if (bond.level() < RelicState.Bond.MAX_LEVEL) yield Result.NEED_LEVEL;
                if (!meets(p, r, bond.advance())) yield Result.LOCKED;
                boolean inscribe = action == Action.INSCRIBE;
                var jade = p.getOffhandItem();
                if (inscribe && !jade.is(com.example.examplemod.arts.Arts.mineral("moon_jade"))) yield Result.NEED_JADE;
                if (inscribe && !OreQuality.canRefine(p, jade)) yield Result.LOCKED;
                if (!pay(p, r.stage(bond) + 2)) yield Result.NEED_MATERIAL;
                if (inscribe) jade.consume(1, p);
                update(p, state.put(id, bond.advance(inscribe)));
                if (inscribe) com.example.examplemod.quest.ArtCommission.RELIC.complete(p);
                yield Result.ADVANCED;
            }
            case REPAIR -> {
                if (bond.wear() == 0) yield Result.INTACT;
                if (!pay(p, 1)) yield Result.NEED_MATERIAL;
                update(p, state.put(id, bond.repair()));
                yield Result.REPAIRED;
            }
            default -> throw new IllegalStateException(action.name());
        };
    }

    static int rawStones(Player player) {
        int available = 0;
        for (var stack : player.getInventory().items)
            if (stack.is(RAW_LING_STONE_ITEM.get())) available += stack.getCount();
        return available;
    }

    private static boolean pay(ServerPlayer p, int count) {
        var item = RAW_LING_STONE_ITEM.get();
        var inventory = p.getInventory();
        if (rawStones(p) < count) return false;
        for (ItemStack stack : inventory.items) {
            if (stack.is(item)) {
                int take = Math.min(stack.getCount(), count);
                stack.shrink(take);
                count -= take;
                if (count == 0) break;
            }
        }
        inventory.setChanged();
        return true;
    }

    private static void update(ServerPlayer p, RelicState state) {
        p.setData(DATA, state);
        applyPassive(p);
    }

    private static void applyPassive(ServerPlayer p) {
        var state = data(p);
        var id = state.equipped().orElse(null);
        var r = id == null ? null : find(p, id);
        var bond = id == null ? null : state.collection().get(id);
        boolean active = p.isAlive() && !p.isSpectator() && r != null && bond != null
                && bond.wear() < r.capacity(bond) && meets(p, r, bond);
        for (var passive : Relic.Passive.values()) {
            var attr = p.getAttribute(passive.attribute);
            if (attr == null) continue;
            double amount = active && r.passive() == passive ? r.passiveBonus(bond) : 0;
            if (passive == Relic.Passive.DAMAGE || passive == Relic.Passive.HEALTH)
                amount = RealmPower.power(p, amount);
            var old = attr.getModifier(MODIFIER);
            if (old != null && old.amount() == amount) continue;
            if (old != null) attr.removeModifier(MODIFIER);
            if (amount > 0) attr.addTransientModifier(new AttributeModifier(MODIFIER, amount, AttributeModifier.Operation.ADD_VALUE));
        }
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    @SubscribeEvent public static void tick(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p && p.tickCount % 20 == 0 && data(p).equipped().isPresent()) applyPassive(p);
    }
}
