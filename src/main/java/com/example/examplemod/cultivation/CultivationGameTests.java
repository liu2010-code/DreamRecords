package com.example.examplemod.cultivation;

import static com.example.examplemod.DreamRecords.MODID;

import com.example.examplemod.gametest.GameTestPlayers;
import java.util.Set;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class CultivationGameTests {
    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "mortal_start")
    public static void mortalStart(GameTestHelper h) {
        var p = GameTestPlayers.join(h);
        try {
            var before = Cultivation.get(p);
            p.setShiftKeyDown(true);
            p.setOnGround(true);
            p.tickCount = 20;
            Cultivation.tick(new PlayerTickEvent.Post(p));
            Cultivation.awardExperience(p, 999);
            h.assertTrue(!Cultivation.inDream(p) && Cultivation.get(p).experience() == before.experience()
                    && Cultivation.pillBreakthrough(p) == Cultivation.Result.INACTIVE
                    && Cultivation.breakthrough(p) == Cultivation.Result.INACTIVE, "Overworld progression");
            h.assertTrue(com.example.examplemod.technique.Techniques.learn(p,
                    com.example.examplemod.technique.Techniques.id("jade_breath"))
                    == com.example.examplemod.technique.Techniques.Result.INACTIVE, "Overworld learning");
            h.assertTrue(!com.example.examplemod.quest.StoryJournal.compassReady(p), "Missing compass gate");
            p.awardStat(net.minecraft.stats.Stats.ITEM_CRAFTED.get(com.example.examplemod.DreamRecords.CLOUD_COMPASS.get()));
            h.assertTrue(com.example.examplemod.quest.StoryJournal.compassReady(p), "Compass craft ignored");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "cultivation")
    public static void progression(GameTestHelper h) {
        var p = GameTestPlayers.dreamFixture(h);
        try {
            var start = Cultivation.get(p);
            h.assertTrue(Cultivation.breakthrough(p) == Cultivation.Result.NEED_XP, "Premature breakthrough");
            h.assertTrue(Cultivation.use(p, CultivationAbility.MEND) == Cultivation.Result.LOCKED, "Early ability unlock");
            Cultivation.spendQi(p, start.qi());
            p.setShiftKeyDown(true);
            p.setOnGround(true);
            p.tickCount = 20;
            Cultivation.tick(new PlayerTickEvent.Post(p));
            h.assertTrue(Cultivation.get(p).qi() == start.stats().regenPerSecond(), "Qi regeneration");
            h.assertTrue(Cultivation.get(p).experience() == start.experience() + start.stats().practicePerSecond(), "Grounded practice");
            var heart = com.example.examplemod.technique.Techniques.id("jade_breath");
            com.example.examplemod.technique.Techniques.learn(p, heart);
            com.example.examplemod.technique.Techniques.equip(p, heart, false);
            long first = Cultivation.get(p).experience();
            p.tickCount += 20;
            Cultivation.tick(new PlayerTickEvent.Post(p));
            h.assertTrue(Cultivation.get(p).experience() == first + start.stats().practicePerSecond() + 1,
                    "Equipped heart technique did not increase practice");
            Cultivation.spendQi(p, Cultivation.get(p).qi());
            Cultivation.awardExperience(p, Long.MAX_VALUE);
            var before = Cultivation.get(p);
            h.assertTrue(Cultivation.breakthrough(p) == Cultivation.Result.NEED_QI && before.equals(Cultivation.get(p)), "Failed attempt changed state");
            for (Rank rank : Rank.ORDER) {
                Cultivation.restoreQi(p, Integer.MAX_VALUE);
                var data = Cultivation.get(p);
                h.assertTrue(data.rank().equals(rank) && data.qi() == data.stats().maxQi(), "Incorrect stage or cap");
                h.assertTrue(Math.abs(p.getMaxHealth() - RealmPower.health(rank)) < .001
                        && Math.abs(p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)
                        - RealmPower.attack(rank)) < .001
                        && Math.abs(p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR)
                        - RealmPower.armor(rank)) < .001, "Rank attributes " + rank);
                if (rank.equals(CultivationAbility.MEND.unlockRank())) {
                    p.setHealth(1);
                    h.assertTrue(Cultivation.use(p, CultivationAbility.MEND) == Cultivation.Result.SUCCESS && p.getHealth() > 1
                            && Cultivation.get(p).qi() == data.qi() - CultivationAbility.MEND.cost(), "Mend did not heal and charge");
                    Cultivation.restoreQi(p, Integer.MAX_VALUE);
                }
                if (rank.isLast()) {
                    h.assertTrue(Cultivation.breakthrough(p) == Cultivation.Result.FINAL_RANK && Cultivation.get(p).equals(data), "Final rank overflow");
                } else {
                    if (rank.entersAscension()) {
                        var pages = com.example.examplemod.heritage.Journal.pages(p);
                        GameTestPlayers.ascensionRecords(p);
                        for (var key : java.util.List.of("special.guard.witness", "FirstAscension", "special.yuhua.claimed")) {
                            pages.remove(key);
                            h.assertTrue(Cultivation.breakthrough(p) == Cultivation.Result.LOCKED && Cultivation.get(p).equals(data),
                                    "Missing ascension requirement accepted: " + key);
                            pages.putBoolean(key, true);
                        }
                    }
                    float ratio = p.getHealth() / p.getMaxHealth();
                    h.assertTrue(Cultivation.breakthrough(p) == Cultivation.Result.SUCCESS, "Eligible breakthrough failed");
                    h.assertTrue(Math.abs(p.getHealth() / p.getMaxHealth() - ratio) < .0001, "Breakthrough changed health ratio");
                    h.assertTrue(Cultivation.get(p).experience() == data.experience() - data.stats().breakthroughXp()
                            && Cultivation.get(p).qi() == data.qi() - data.stats().breakthroughQi(), "Wrong breakthrough costs");
                }
            }
            h.succeed();
        } finally { h.getLevel().getServer().getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "cultivation")
    public static void playerLifecycle(GameTestHelper h) {
        var server = h.getLevel().getServer();
        var players = server.getPlayerList();
        ServerPlayer player = GameTestPlayers.dreamFixture(h);
        var other = GameTestPlayers.join(h);
        try {
            var otherData = Cultivation.get(other);
            Cultivation.awardExperience(player, 1000);
            h.assertTrue(Cultivation.breakthrough(player) == Cultivation.Result.SUCCESS, "Initial breakthrough");
            var expected = Cultivation.get(player);
            float maxHealth = player.getMaxHealth();
            h.assertTrue(maxHealth > other.getMaxHealth() && Cultivation.get(other).equals(otherData), "Player isolation");
            var nether = server.getLevel(Level.NETHER);
            h.assertTrue(player.teleportTo(nether, 0.5, 80, 0.5, Set.of(), 0, 0), "Dimension change failed");
            h.assertTrue(Cultivation.get(player).equals(expected) && player.getMaxHealth() == maxHealth, "Dimension travel changed data");
            player.kill();
            player = players.respawn(player, false, Entity.RemovalReason.KILLED);
            h.assertTrue(Cultivation.get(player).equals(expected) && player.getMaxHealth() == maxHealth, "Death clone lost data or stacked attributes");
            var profile = player.getGameProfile();
            players.remove(player);
            player = GameTestPlayers.join(h, profile);
            h.assertTrue(Cultivation.get(player).equals(expected) && player.getMaxHealth() == maxHealth, "Logout/login persistence");
            h.assertTrue(Cultivation.get(other).equals(otherData), "Other player's data changed");
            h.succeed();
        } finally {
            players.remove(player);
            players.remove(other);
        }
    }
}
