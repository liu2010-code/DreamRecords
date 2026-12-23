package com.example.examplemod.technique;

import static com.example.examplemod.DreamRecords.MODID;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.gametest.GameTestPlayers;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class TechniqueGameTests {
    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "techniques")
    public static void dreamChestManuals(GameTestHelper h) {
        var level = h.getLevel();
        var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.ZERO)
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        for (var folder : java.util.List.of("expeditions", "underground")) {
            for (var site : java.util.List.of("cloud", "grove", "snow", "ruins", "sky", "abyss")) {
                var key = Techniques.id("chests/" + folder + "/" + site);
                var table = level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(
                        net.minecraft.core.registries.Registries.LOOT_TABLE, key));
                var seen = new java.util.HashSet<net.minecraft.resources.ResourceLocation>();
                int medicines = 0;
                for (int seed = 1; seed <= 32; seed++) {
                    var loot = table.getRandomItems(params, seed);
                    for (var stack : loot) {
                        String path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
                        if (path.endsWith("_pill") || path.endsWith("_draught") || path.startsWith("advance_pill_")) medicines++;
                    }
                    var books = loot.stream()
                            .filter(s -> s.is(DreamRecords.TECHNIQUE_MANUAL.get())).toList();
                    h.assertTrue(books.size() == 1 && books.getFirst().getCount() == 1, "Manual count " + key);
                    var id = TechniqueManual.technique(books.getFirst());
                    h.assertTrue(id != null && level.registryAccess().registryOrThrow(Techniques.KEY).containsKey(id), "Invalid manual " + key);
                    seen.add(id);
                }
                h.assertTrue(medicines > 0 && medicines < 32, "Medicine rolls " + key);
                h.assertTrue(seen.size() == 3, "Unexpected manual pool " + key);
            }
        }
        h.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "techniques")
    public static void starterEffects(GameTestHelper h) {
        var server = h.getLevel().getServer();
        var player = GameTestPlayers.dreamFixture(h);
        var zombie = EntityType.ZOMBIE.create(h.getLevel());
        try {
            Cultivation.awardExperience(player, 200);
            for (int i = 0; i < 2; i++) {
                Cultivation.restoreQi(player, Integer.MAX_VALUE);
                h.assertTrue(Cultivation.breakthrough(player) == Cultivation.Result.SUCCESS, "Starter rank setup failed");
            }
            var iron = Techniques.id("iron_frame");
            var wind = Techniques.id("wind_step");
            var circle = Techniques.id("restoring_circle");
            var thunder = Techniques.id("thunder_finger");
            for (var id : java.util.List.of(iron, wind, circle, thunder)) {
                h.assertTrue(Techniques.learn(player, id) == Techniques.Result.LEARNED, "Starter technique could not be learned");
                h.assertTrue(Techniques.equip(player, id, false) == Techniques.Result.EQUIPPED, "Starter technique could not be equipped");
            }
            Cultivation.restoreQi(player, Integer.MAX_VALUE);
            h.assertTrue(Techniques.cast(player, iron) == Techniques.Result.CAST && player.hasEffect(MobEffects.DAMAGE_RESISTANCE), "Iron Frame granted no resistance");
            h.assertTrue(Techniques.cast(player, wind) == Techniques.Result.CAST && player.hasEffect(MobEffects.MOVEMENT_SPEED), "Wind Step granted no speed");
            h.assertTrue(Techniques.cast(player, circle) == Techniques.Result.CAST && player.hasEffect(MobEffects.REGENERATION), "Restoring Circle granted no regeneration");
            h.assertTrue(Techniques.cast(player, thunder) == Techniques.Result.NEED_QI, "Cast without enough qi");
            Cultivation.restoreQi(player, Integer.MAX_VALUE);
            var blade = Techniques.id("listening_blade");
            Techniques.learn(player,blade);
            Techniques.equip(player,blade,false);
            player.setXRot(-90);
            int before = Cultivation.get(player).qi();
            var saved = Techniques.data(player);
            h.assertTrue(Techniques.cast(player,blade)==Techniques.Result.NO_EFFECT
                    && Cultivation.get(player).qi()==before && saved.equals(Techniques.data(player)),
                    "Miss changed qi, cooldown or mastery");
            var jade = Techniques.id("jade_breath");
            Techniques.learn(player,jade);
            Techniques.equip(player,jade,false);
            Techniques.equip(player,thunder,false);
            h.assertTrue(zombie != null, "Could not create a hostile target");
            player.setXRot(0F);
            player.setYRot(0F);
            Vec3 target = player.position().add(0, 0, 3);
            zombie.moveTo(target.x, target.y, target.z, 0, 0);
            zombie.setNoAi(true);
            h.getLevel().addFreshEntity(zombie);
            float health = zombie.getHealth();
            h.assertTrue(Techniques.cast(player, thunder) == Techniques.Result.CAST && zombie.getHealth() < health
                    && Cultivation.get(player).qi()==before-7 && Techniques.data(player).learned().get(thunder)==5
                    && Techniques.cast(player,thunder)==Techniques.Result.COOLDOWN,
                    "Thunder Finger failed to hit the hostile target");
            h.succeed();
        } finally {
            if (zombie != null) zombie.discard();
            server.getPlayerList().remove(player);
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "techniques")
    public static void manualsCastingAndPersistence(GameTestHelper h) {
        var server = h.getLevel().getServer();
        var players = server.getPlayerList();
        var player = GameTestPlayers.dreamFixture(h);
        var other = GameTestPlayers.join(h);
        try {
            player.setGameMode(GameType.SURVIVAL);
            var jade = Techniques.id("jade_breath");
            var thunder = Techniques.id("thunder_finger");
            var wind = Techniques.id("wind_step");
            var item = DreamRecords.TECHNIQUE_MANUAL.get();
            h.assertTrue(Techniques.catalog(player).size() >= 5, "Missing bundled definitions");
            h.assertTrue(Techniques.equip(player, jade, false) == Techniques.Result.NOT_LEARNED, "Equipped an unlearned technique");
            h.assertTrue(server.getRecipeManager().byKey(Techniques.id("technique/jade_breath")).isEmpty(),
                    "Overworld manual recipe still present");
            ItemStack manual = TechniqueManual.stack(item, jade, Techniques.find(player, jade));
            manual.setCount(2);
            player.setItemInHand(InteractionHand.MAIN_HAND, manual);
            item.use(player.level(), player, InteractionHand.MAIN_HAND);
            item.use(player.level(), player, InteractionHand.MAIN_HAND);
            h.assertTrue(manual.getCount() == 1 && Techniques.data(player).learned().get(jade) == 0,
                    "Learning must consume exactly one copy");
            var locked = TechniqueManual.stack(item, wind, Techniques.find(player, wind));
            player.setItemInHand(InteractionHand.MAIN_HAND, locked);
            item.use(player.level(), player, InteractionHand.MAIN_HAND);
            h.assertTrue(locked.getCount() == 1 && !Techniques.data(player).learned().containsKey(wind), "Rank gate failed");
            h.assertTrue(Techniques.favorite(player, jade) == Techniques.Result.FAVORITED, "Favorite failed");
            h.assertTrue(Techniques.cast(player, jade) == Techniques.Result.NOT_EQUIPPED, "Cast an unequipped technique");
            h.assertTrue(Techniques.equip(player, jade, false) == Techniques.Result.EQUIPPED, "Equip failed");
            var linked = Techniques.find(player, thunder);
            h.assertTrue(Techniques.stats(player, thunder, linked).qi() == linked.qi() - 2
                    && Techniques.stats(player, thunder, linked).power() == linked.power() + 2, "Equipped link did not apply");

            Cultivation.restoreQi(player, Integer.MAX_VALUE);
            int fullQi = Cultivation.get(player).qi();
            player.setHealth(player.getMaxHealth());
            h.assertTrue(Techniques.cast(player, jade) == Techniques.Result.NO_EFFECT
                    && Cultivation.get(player).qi() == fullQi && Techniques.data(player).learned().get(jade) == 0,
                    "A failed cast changed qi or mastery");
            player.setHealth(2);
            h.assertTrue(Techniques.cast(player, jade) == Techniques.Result.CAST && player.getHealth() > 2
                    && Cultivation.get(player).qi() == fullQi - Techniques.find(player, jade).qi()
                    && Techniques.data(player).learned().get(jade) == 5, "Successful cast did not update health, qi and mastery");
            h.assertTrue(Techniques.equip(player, jade, true) == Techniques.Result.UNEQUIPPED
                    && Techniques.stats(player, thunder, linked).qi() == linked.qi(), "Unequip did not remove link");
            Techniques.equip(player, jade, false);
            h.assertTrue(Techniques.cast(player, jade) == Techniques.Result.COOLDOWN, "Re-equipping bypassed cooldown");
            var expected = Techniques.data(player);
            player.kill();
            player = players.respawn(player, false, Entity.RemovalReason.KILLED);
            h.assertTrue(Techniques.data(player).equals(expected), "Death lost technique data");
            var profile = player.getGameProfile();
            players.remove(player);
            player = GameTestPlayers.join(h, profile);
            h.assertTrue(Techniques.data(player).equals(expected), "Reconnect lost technique data");
            h.assertTrue(Techniques.data(other).equals(TechniqueData.EMPTY), "Another player's technique data changed");
            h.succeed();
        } finally {
            players.remove(player);
            players.remove(other);
        }
    }
}
