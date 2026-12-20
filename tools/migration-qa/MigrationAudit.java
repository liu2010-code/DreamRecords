package com.example.examplemod.quest;

import com.example.examplemod.DreamGate;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.gametest.GameTestPlayers;
import com.example.examplemod.heritage.Journal;
import com.example.examplemod.relic.Relics;
import com.example.examplemod.sect.SectRecords;
import com.example.examplemod.storage.RingItem;
import com.example.examplemod.storage.StorageRings;
import com.example.examplemod.technique.Techniques;
import com.mojang.authlib.GameProfile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;

/** Run against a copy of the signed-expedition VoyageC world, first on the old candidate, then the new one. */
@EventBusSubscriber(modid=MODID)
public final class MigrationAudit {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    @SubscribeEvent public static void run(ServerStartedEvent event) {
        var server = event.getServer();
        var expectedKey = Path.of("original-ring-id");
        try {
            var p = GameTestPlayers.join(server.overworld(), new GameProfile(
                    UUID.fromString("fbe42770-a0de-3d04-ab43-02eb5d64ffb7"), "VoyageC"));
            check(p.level().dimension() == DreamGate.DREAM && p.position().distanceToSqr(new Vec3(2328.5,41,1034.5)) < .01, "dream landing");
            check(Cultivation.get(p).rank().id().equals("ascension_early") && Cultivation.get(p).experience() == 1698, "cultivation");
            check("xuanwu".equals(SectRecords.school(p)) && !Techniques.data(p).learned().isEmpty(), "school or manuals");
            check(Ledger.of(p).done("M15") && "VoyageC".equals(Ledger.of(p).tag.getString("signature")), "signature");
            check(Journal.pages(p).getAllKeys().stream().filter(k -> k.startsWith("expedition.seal.") && Journal.pages(p).getBoolean(k)).count() == 6, "six seals");
            boolean prepare = Files.exists(Path.of("prepare-old"));
            if (prepare) {
                for (var action : new String[]{"bind", "equip"})
                    check(server.getCommands().getDispatcher().execute("relic " + action + " " + MODID + ":crane_crown", p.createCommandSourceStack()) == 1, action);
            }
            check(Relics.hasActiveRelic(p), "equipped relic");
            int slot = p.getInventory().findSlotMatchingItem(StorageRings.TIDE_RING.get().getDefaultInstance());
            // A bound ring carries a component and no longer matches a blank item stack.
            if (slot < 0) for (int i=0; i<36; i++) if (p.getInventory().getItem(i).is(StorageRings.TIDE_RING.get())) { slot=i; break; }
            check(slot >= 0 && RingItem.open(p,slot), "open six-seal vault");
            var key = p.getInventory().getItem(slot).get(StorageRings.KEY.get()).id().toString();
            if (prepare) {
                check(p.containerMenu.getSlot(3).getItem().isEmpty(), "old vault already populated");
                p.containerMenu.getSlot(3).set(new ItemStack(Items.EMERALD, 23));
                Files.writeString(expectedKey,key);
            } else check(key.equals(Files.readString(expectedKey)), "ring identity changed");
            var cargo = p.containerMenu.getSlot(3).getItem();
            check(cargo.is(Items.EMERALD) && cargo.getCount()==23, "vault cargo");
            if (Files.exists(Path.of("abrupt-stop-fixture"))) {
                check(!prepare && p.getInventory().countItem(Items.EMERALD) == 0, "unexpected starting balance");
                p.getInventory().placeItemBackInInventory(p.containerMenu.getSlot(3).remove(7));
                check(p.containerMenu.getSlot(3).getItem().getCount() == 16 && p.getInventory().countItem(Items.EMERALD) == 7, "withdrawal");
                LOGGER.info("MIGRATION_QA stopping disposable server before the next save");
                Runtime.getRuntime().halt(74);
            }
            check(p.getInventory().countItem(Items.EMERALD) == 0, "withdrawal survived only in inventory");
            p.closeContainer();
            LOGGER.info("MIGRATION_QA PASS {} VoyageC dream position, rank, school, manuals, relic, signed ending, six seals and 23 emeralds", prepare ? "old" : "upgrade");
        } catch (Throwable t) {
            LOGGER.error("MIGRATION_QA FAIL", t);
        } finally { server.halt(false); }
    }
}
