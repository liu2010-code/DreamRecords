package com.example.examplemod.relic;

import static com.example.examplemod.DreamRecords.MODID;
import static com.example.examplemod.DreamRecords.RAW_LING_STONE_ITEM;
import static com.example.examplemod.DreamRecords.RELIC_VESSEL;
import static com.example.examplemod.relic.Relics.Action.*;
import static com.example.examplemod.technique.Techniques.id;

import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.gametest.GameTestPlayers;
import com.example.examplemod.technique.Techniques;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class RelicGameTests {
    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "journal_relic")
    public static void bindCarriedVessel(GameTestHelper h) {
        var owner = GameTestPlayers.join(h);
        var other = GameTestPlayers.join(h);
        try {
            owner.setGameMode(GameType.SURVIVAL);
            var id = id("tide_needle");
            var vessel = RelicVessel.stack(RELIC_VESSEL.get(), id, Relics.find(owner, id));
            owner.getInventory().setItem(17, vessel);
            h.assertTrue(Relics.act(other, id, BIND) == Relics.Result.NEED_VESSEL, "Another player's vessel was used");
            h.assertTrue(Relics.act(owner, id, BIND) == Relics.Result.BOUND && vessel.isEmpty(), "Bind did not consume the correct item");
            var duplicate = RelicVessel.stack(RELIC_VESSEL.get(), id, Relics.find(owner, id));
            owner.setItemInHand(InteractionHand.OFF_HAND, duplicate);
            h.assertTrue(Relics.act(owner, id, BIND) == Relics.Result.ALREADY_BOUND && !duplicate.isEmpty(), "Repeat lost a vessel");
            var site = com.example.examplemod.heritage.Landmark.CAOAN;
            com.example.examplemod.heritage.Journal.mark(owner, site, "history");
            var heard = com.example.examplemod.heritage.DaoJournal.Entry.HISTORY;
            h.assertTrue(com.example.examplemod.heritage.DaoJournal.has(owner, site, heard)
                    && !com.example.examplemod.heritage.DaoJournal.has(other, site, heard), "Journal progress crossed players");
            h.succeed();
        } finally {
            owner.server.getPlayerList().remove(owner);
            other.server.getPlayerList().remove(other);
        }
    }


    @GameTest(templateNamespace="minecraft", template="empty", batch="arts")
    public static void refineAndInscribe(GameTestHelper h) {
        var p = GameTestPlayers.dreamFixture(h);
        try {
            p.setGameMode(GameType.SURVIVAL);
            var key = id("tide_needle");
            Relics.bind(p, key);
            var r = Relics.find(p,key);
            Techniques.learn(p, id("thunder_finger"));
            Techniques.equip(p, id("thunder_finger"), false);
            p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(com.example.examplemod.arts.Arts.mineral("ember_crystal"), 8));
            int qiBefore = Cultivation.get(p).qi();
            h.assertTrue(Relics.act(p,key,REFINE) == Relics.Result.LOCKED && p.getOffhandItem().getCount() == 8
                    && Cultivation.get(p).qi() == qiBefore, "Cross-realm crystal refinement");
            reach(p, 3);
            h.assertTrue(Relics.act(p,key,REFINE) == Relics.Result.TRAINED && Relics.data(p).collection().get(key).growth() == 6, "Linked refinement");
            while (Relics.data(p).collection().get(key).level() < 5) {
                Cultivation.restoreQi(p, 30);
                h.assertTrue(Relics.act(p,key,REFINE) == Relics.Result.TRAINED, "Refinement stalled");
            }
            p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(com.example.examplemod.arts.Arts.mineral("moon_jade")));
            h.assertTrue(Relics.act(p,key,INSCRIBE) == Relics.Result.NEED_MATERIAL && !p.getOffhandItem().isEmpty(), "Lost jade on failure");
            p.getInventory().add(new ItemStack(RAW_LING_STONE_ITEM.get(),2));
            h.assertTrue(Relics.act(p,key,INSCRIBE) == Relics.Result.ADVANCED && p.getOffhandItem().isEmpty(), "Inscription failed");
            var bond = Relics.data(p).collection().get(key);
            h.assertTrue(bond.inscriptions() == 1 && Relics.stats(p,r,bond).power() == Relics.stats(p,r,RelicState.Bond.NEW.advance()).power()+2, "Inscription power missing");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft", template="empty", batch="arts")
    public static void equippedArtsBonuses(GameTestHelper h) {
        var p = GameTestPlayers.dreamFixture(h);
        try {
            var key = id("tide_needle");
            var heart = id("warming_breath");
            var category = com.example.examplemod.technique.Technique.Category.HEART;
            Techniques.learn(p, heart);
            Relics.bind(p, key);
            h.assertTrue(com.example.examplemod.arts.Arts.affinity(p, category) == 0, "Unequipped bonuses");
            Techniques.equip(p, heart, false);
            Relics.act(p,key,EQUIP);
            h.assertTrue(com.example.examplemod.arts.Arts.affinity(p, category) == 2, "Bonuses did not combine");
            var r = Relics.find(p,key);
            p.setData(Relics.DATA, Relics.data(p).put(key, new RelicState.Bond(1,0,0,r.durability(),0)));
            h.assertTrue(com.example.examplemod.arts.Arts.affinity(p, category) == 1, "Exhausted relic still assists");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ore_quality")
    public static void craftedPurityAndGrowth(GameTestHelper h) {
        var p = GameTestPlayers.dreamFixture(h);
        try {
            var key = id("lotus_lamp");
            var relic = Relics.find(p, key);
            reach(p, relic.rank().index());
            var jade = com.example.examplemod.mineral.OreQuality.mark(new ItemStack(com.example.examplemod.arts.Arts.mineral("wood_jade")), 3, true);
            var input = net.minecraft.world.item.crafting.CraftingInput.of(3, 1, java.util.List.of(
                    new ItemStack(RAW_LING_STONE_ITEM.get()), jade, new ItemStack(net.minecraft.world.item.Items.GLOW_BERRIES)));
            var vessel = p.level().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, p.level())
                    .orElseThrow().value().assemble(input, p.registryAccess());
            h.assertTrue(RelicVessel.bindStack(p, vessel) == Relics.Result.BOUND, "Crafted vessel did not bind");
            var bond = Relics.data(p).collection().get(key);
            h.assertTrue(bond.orePurity() == 3 && relic.capacity(bond) == 45 && relic.durability() == 36, "Bound durability");
            p.setItemInHand(InteractionHand.OFF_HAND, com.example.examplemod.mineral.OreQuality.mark(
                    new ItemStack(com.example.examplemod.arts.Arts.mineral("ember_crystal")), 3, false));
            h.assertTrue(Relics.act(p, key, REFINE) == Relics.Result.TRAINED, "Refinement rejected");
            bond = Relics.data(p).collection().get(key);
            h.assertTrue(bond.level() == 2 && bond.growth() == 6 && relic.capacity(bond) == 45, "Exceptional ember failed to add 10 growth");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    private static void reach(ServerPlayer p, int rank) {
        Cultivation.awardExperience(p, 1000000);
        if (rank >= 18) GameTestPlayers.ascensionRecords(p);
        while (Cultivation.get(p).rank().index() < rank) {
            Cultivation.restoreQi(p, Integer.MAX_VALUE);
            if (Cultivation.breakthrough(p) != Cultivation.Result.SUCCESS) throw new AssertionError("Rank setup failed");
        }
        Cultivation.restoreQi(p, Integer.MAX_VALUE);
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "relics")
    public static void craftTrainAdvanceAndPersist(GameTestHelper h) {
        var p = GameTestPlayers.dreamFixture(h);
        var players = p.server.getPlayerList();
        var needle = id("tide_needle");
        try {
            p.setGameMode(GameType.SURVIVAL);
            h.assertTrue(Relics.bind(p, id("crane_crown")) == Relics.Result.LOCKED, "Bound a high-realm relic");
            var recipe = p.server.getRecipeManager().byKey(id("relic/tide_needle")).orElseThrow();
            var stack = recipe.value().getResultItem(p.registryAccess()).copy();
            h.assertTrue(needle.equals(RelicVessel.id(stack)), "Recipe did not produce the correct relic");
            p.setItemInHand(InteractionHand.MAIN_HAND, stack);
            RELIC_VESSEL.get().use(p.level(), p, InteractionHand.MAIN_HAND);
            h.assertTrue(stack.isEmpty() && Relics.data(p).collection().containsKey(needle), "Binding failed");
            h.assertTrue(Relics.bind(p, needle) == Relics.Result.ALREADY_BOUND, "Duplicate bind");
            double base = p.getAttributeValue(Attributes.ATTACK_DAMAGE);
            Relics.act(p, needle, FAVORITE);
            Relics.act(p, needle, EQUIP);
            h.assertTrue(p.getAttributeValue(Attributes.ATTACK_DAMAGE) == base + 1, "Passive missing");
            Techniques.learn(p, id("thunder_finger"));
            Techniques.equip(p, id("thunder_finger"), false);
            var linked = Relics.stats(p, Relics.find(p, needle), RelicState.Bond.NEW);
            h.assertTrue(linked.qi() == 3 && linked.power() == 7, "Equipped technique synergy failed");
            p.setItemInHand(InteractionHand.OFF_HAND,RAW_LING_STONE_ITEM.toStack());
            var beforeTraining = Relics.data(p);
            h.assertTrue(Relics.rawStones(p)==0 && Relics.act(p, needle, TRAIN) == Relics.Result.NEED_MATERIAL
                    && Relics.data(p).equals(beforeTraining) && p.getOffhandItem().getCount()==1, "Free training or wrong inventory");
            p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
            p.getInventory().add(new ItemStack(RAW_LING_STONE_ITEM.get(), 12));
            h.assertTrue(Relics.rawStones(p)==12 && Relics.act(p, needle, TRAIN)==Relics.Result.TRAINED
                    && Relics.rawStones(p)==11 && Relics.data(p).collection().get(needle).level()==2,
                    "Training did not consume one stone for four growth");
            for (int i = 1; i < 10; i++) Relics.act(p, needle, TRAIN);
            h.assertTrue(Relics.data(p).collection().get(needle).level() == 5, "Did not level up");
            h.assertTrue(Relics.act(p, needle, ADVANCE) == Relics.Result.LOCKED, "Advanced before next realm");
            reach(p, 3);
            h.assertTrue(Relics.act(p, needle, ADVANCE) == Relics.Result.ADVANCED
                    && Relics.data(p).collection().get(needle).promotions() == 1
                    && p.getInventory().countItem(RAW_LING_STONE_ITEM.get()) == 0, "Advance cost or result incorrect");
            Relics.act(p, needle, UNEQUIP);
            h.assertTrue(p.getAttribute(Attributes.ATTACK_DAMAGE).getModifier(id("equipped_relic")) == null, "Passive survived unequip");
            Relics.act(p, needle, EQUIP);
            var expected = Relics.data(p);
            p.kill();
            p = players.respawn(p, false, Entity.RemovalReason.KILLED);
            h.assertTrue(expected.equals(Relics.data(p)), "Death lost relic collection");
            var profile = p.getGameProfile();
            players.remove(p);
            p = GameTestPlayers.join(h, profile);
            h.assertTrue(expected.equals(Relics.data(p)), "Relog lost favorite, slot or progression");
            h.succeed();
        } finally { players.remove(p); }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "relics")
    public static void allSevenSkills(GameTestHelper h) {
        var p = GameTestPlayers.dreamFixture(h);
        var target = EntityType.ZOMBIE.create(h.getLevel());
        try {
            reach(p, 18);
            var pos = h.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1));
            p.moveTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5, 0, 0);
            p.setXRot(0);
            p.setYRot(0);
            target.moveTo(p.getX(), p.getY(), p.getZ() + 3, 0, 0);
            target.setNoAi(true);
            h.getLevel().addFreshEntity(target);
            var names = java.util.List.of("tide_needle", "tortoise_mirror", "lotus_lamp", "tide_bell", "storm_fan", "sun_dial", "crane_crown");
            for (var name : names) {
                var key = id(name);
                h.assertTrue(Relics.bind(p, key) == Relics.Result.BOUND, "Binding failed " + name);
                Relics.act(p, key, EQUIP);
                Cultivation.restoreQi(p, Integer.MAX_VALUE);
                p.setHealth(8);
                target.invulnerableTime = 0;
                target.setHealth(target.getMaxHealth());
                int qi = Cultivation.get(p).qi();
                h.assertTrue(Relics.act(p, key, CAST) == Relics.Result.CAST, "No cast " + name);
                boolean applied = switch (name) {
                    case "tide_needle", "storm_fan" -> target.getHealth() < target.getMaxHealth();
                    case "tortoise_mirror" -> p.hasEffect(MobEffects.DAMAGE_RESISTANCE);
                    case "lotus_lamp" -> p.getHealth() > 8;
                    case "tide_bell" -> target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
                    case "sun_dial" -> p.hasEffect(MobEffects.DAMAGE_BOOST);
                    default -> p.hasEffect(MobEffects.LEVITATION) && p.hasEffect(MobEffects.SLOW_FALLING);
                };
                h.assertTrue(applied && Cultivation.get(p).qi() == qi - Relics.find(p, key).qi()
                        && Relics.data(p).collection().get(key).wear() == 1, "Cast outcome incorrect " + name);
                Relics.act(p, key, UNEQUIP);
                Relics.act(p, key, EQUIP);
                h.assertTrue(Relics.act(p, key, CAST) == Relics.Result.COOLDOWN, "Reequip reset cooldown");
            }
            var key = id("tide_needle");
            var r = Relics.find(p, key);
            p.setData(Relics.DATA, Relics.data(p).put(key, new RelicState.Bond(1, 0, 0, r.durability() - 1, 0)));
            Relics.act(p, key, EQUIP);
            p.setYRot(180);
            int qi = Cultivation.get(p).qi();
            h.assertTrue(Relics.act(p, key, CAST) == Relics.Result.NO_EFFECT && Cultivation.get(p).qi() == qi
                    && Relics.data(p).collection().get(key).wear() == r.durability() - 1, "Miss spent qi or durability");
            p.setYRot(0);
            target.invulnerableTime = 0;
            h.assertTrue(Relics.act(p, key, CAST) == Relics.Result.CAST && Relics.act(p, key, CAST) == Relics.Result.EXHAUSTED,
                    "Last use did not exhaust relic");
            h.assertTrue(p.getAttribute(Attributes.ATTACK_DAMAGE).getModifier(id("equipped_relic")) == null, "Broken relic still buffs player");
            p.getInventory().add(new ItemStack(RAW_LING_STONE_ITEM.get()));
            h.assertTrue(Relics.act(p, key, REPAIR) == Relics.Result.REPAIRED && Relics.act(p, key, CAST) == Relics.Result.COOLDOWN,
                    "Repair failed or reset cooldown");
            h.succeed();
        } finally {
            if (target != null) target.discard();
            p.server.getPlayerList().remove(p);
        }
    }
}
