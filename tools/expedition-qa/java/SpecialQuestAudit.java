package com.example.examplemod.exploration;

import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;
import static com.example.examplemod.exploration.ExpeditionAudit.check;
import static com.example.examplemod.exploration.Sanctuary.ABYSS;
import static com.example.examplemod.arts.Arts.mineral;
import static net.minecraft.world.InteractionHand.MAIN_HAND;

import com.example.examplemod.DreamGate;
import com.example.examplemod.cultivation.*;
import com.example.examplemod.gametest.GameTestPlayers;
import com.example.examplemod.heritage.Journal;
import com.example.examplemod.quest.SpecialQuests;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Disposable dedicated server. Exercise real interaction events and the actual chat confirmation links. */
final class SpecialQuestAudit {
    private static final BlockPos A = ABYSS.center(ABYSS.x, ABYSS.z).above();
    private static final BlockPos EAST = A.below().east(5);
    private static final BlockPos NORTH = A.below().north(5);
    private static final String START = "specialquest guard start";
    private static final String OFFER = "specialquest yuhua start";
    private static final GameProfile OTHER = new GameProfile(UUID.fromString("72efbc58-1c6f-4f98-bdac-f8ac3ba2ef94"), "DutyQA");
    private static CompoundTag duty(ServerPlayer p) { return Journal.pages(p).getCompound("special.duty"); }
    private static int cores(ServerPlayer p) { return p.getInventory().countItem(mineral("abyss_core")); }
    private static void stand(ServerPlayer p, BlockPos floor) {
        var level = p.server.getLevel(DreamGate.DREAM);
        level.getChunk(floor);
        p.teleportTo(level, floor.getX()+.5, floor.getY()+1, floor.getZ()+.5, 0, 80);
        p.setOnGround(true);
    }
    private static void hand(ServerPlayer p, String id, int count) { p.setItemInHand(MAIN_HAND, new ItemStack(mineral(id), count)); }
    private static void click(ServerPlayer p, BlockPos pos) {
        boolean sneak = p.isShiftKeyDown();
        stand(p, pos);
        p.setShiftKeyDown(sneak);
        var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
        p.gameMode.useItemOn(p, p.serverLevel(), p.getMainHandItem(), MAIN_HAND, hit);
    }
    private static int cmd(ServerPlayer p, String text) {
        try { return p.server.getCommands().getDispatcher().execute(text, p.createCommandSourceStack()); }
        catch (Exception ex) { throw new AssertionError(text, ex); }
    }
    private static String prompt(ServerPlayer p) {
        var channel = (EmbeddedChannel)p.connection.getConnection().channel();
        channel.outboundMessages().clear();
        click(p, A);
        for (Object packet : channel.outboundMessages()) {
            if (packet instanceof ClientboundSystemChatPacket msg) for (var part : msg.content().toFlatList()) {
                var event = part.getStyle().getClickEvent();
                if (event != null && event.getValue().startsWith("/specialquest confirm ")) return event.getValue().substring(1);
            }
        }
        throw new AssertionError("Missing confirmation " + p.getMainHandItem() + " " + duty(p));
    }
    private static void waitInField(ServerPlayer p, int n) {
        var tick = new PlayerTickEvent.Post(p);
        for (int i=0; i<n; ++i) { p.tickCount++; SpecialQuests.tick(tick); }
    }
    private static void useSeal(ServerPlayer p) {
        var input = CraftingInput.of(3, 2, List.of(new ItemStack(mineral("sidereal_seal")), new ItemStack(mineral("abyss_core")),
                new ItemStack(mineral("abyss_core")), new ItemStack(mineral("thunderstone")), new ItemStack(mineral("yin_stone")), ItemStack.EMPTY));
        var recipe = p.level().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, p.level()).orElseThrow();
        var seal = recipe.value().assemble(input, p.registryAccess());
        check(seal.is(mineral("ascension_seal")), "seal recipe");
        int slot = p.getInventory().findSlotMatchingItem(new ItemStack(mineral("abyss_core")));
        check(slot >= 0 && p.getInventory().removeItem(slot, 2).getCount() == 2, "two cores from ABYSS");
        p.setItemInHand(MAIN_HAND, seal);
        seal.use(p.level(), p, MAIN_HAND);
        check(Journal.pages(p).getBoolean("FirstAscension"), "seal mark");
    }
    private static void ritual(ServerPlayer p, boolean expectStart) {
        var site = A.east(15);
        var level = p.serverLevel();
        level.setBlockAndUpdate(site, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        stand(p, site);
        var data = Cultivation.get(p);
        Cultivation.awardExperience(p, data.stats().breakthroughXp());
        Cultivation.restoreQi(p, 1000);
        p.setItemInHand(MAIN_HAND, new ItemStack(RAW_LING_STONE_ITEM.get(), 6));
        check(BreakthroughRitual.start(p) == (expectStart ? 1 : 0), "ritual admission");
        check(p.getMainHandItem().getCount() == (expectStart ? 0 : 6), "ritual material loss");
        if (expectStart) {
            stand(p, A);
            BreakthroughRitual.tick(new PlayerTickEvent.Post(p));
            check(Cultivation.get(p).rank().equals(ABYSS.requiredRank()) && Journal.pages(p).getBoolean("special.yuhua.claimed"), "interrupted ritual");
        }
    }
    static void run(ServerPlayer p) {
        var story = Journal.pages(p).getCompound("DreamVoyage").copy();
        var other = GameTestPlayers.join(p.server.overworld(), OTHER);
        try {
            other.setGameMode(GameType.SURVIVAL);
            stand(other, A);
            hand(other, "ward_array", 1);
            check(cmd(other, START) == 0, "newcomer accepted");
            Cultivation.awardExperience(other, 1000000);
            while (Cultivation.get(other).rank().index() < 17) {
                Cultivation.restoreQi(other, 999);
                check(Cultivation.breakthrough(other) == Cultivation.Result.SUCCESS, "second player");
            }
            check(cmd(other, START) == 0, "no seal");
            var legacy = Journal.pages(other);
            legacy.putBoolean("expedition.seal.abyss", true);
            legacy.putBoolean("special.guard.started", true);
            legacy.putInt("special.guard.round", 1);
            check(cmd(other, START) == 1 && duty(other).getInt("signal") == 1, "legacy migration");
            ritual(p, false);
            hand(p, "ward_array", 1);
            stand(p, A);
            check(cmd(p, OFFER) == 1 && cmd(p, START) == 1 && cmd(p, START) == 0, "start");
            check(cmd(p, "zhen guard") == 1, "guard");
            click(p, NORTH);
            check(duty(p).getInt("signal") == 0, "early signal");
            waitInField(p, 200);
            stand(p, A.east(20));
            waitInField(p, 100);
            check(duty(p).getInt("ticks") == 200, "left guard field");
            stand(p, A);
            waitInField(other, 600);
            check(duty(other).getInt("ticks") == 0, "borrowed guard");
            var secondAltar = A.east(11200);
            stand(other, secondAltar);
            check(other.level().getBlockState(secondAltar).is(Blocks.LODESTONE), "periodic sanctuary");
            click(other, secondAltar.below().east(5));
            check(duty(other).getInt("inspected") == 0 && cmd(other,START) == 0, "foreign altar");
            click(other, EAST);
            check(duty(other).getInt("inspected") == 1, "original altar");
            var players = p.server.getPlayerList();
            players.remove(other);
            other = GameTestPlayers.join(p.server.overworld(), OTHER);
            check(duty(other).getInt("inspected") == 1 && duty(other).getInt("signal") == 1, "relogin progress");
            other.kill();
            other = players.respawn(other, false, net.minecraft.world.entity.Entity.RemovalReason.KILLED);
            other.connection.player = other;
            check(duty(other).getInt("inspected") == 1 && duty(other).getInt("signal") == 1, "death progress");
            legacy = Journal.pages(other);
            stand(other, A);
            LOGGER.info("SPECIAL_QA PASS second altar isolation, logout/login and death clone");
            waitInField(p, 400);
            click(p, NORTH);
            click(p, EAST);
            click(p, A.below().west(5));
            check(duty(p).getInt("signal") == 1 && duty(p).getInt("inspected") == 2, "first marker / repair");
            hand(p, "yin_stone", 1);
            check(cmd(p, prompt(p)) == 0 && p.getMainHandItem().getCount() == 1, "insufficient material");
            hand(p, "yin_stone", 2);
            var repair = prompt(p);
            check(cmd(other, repair) == 0 && cmd(p, repair) == 1 && cmd(p, repair) == 0 && p.getMainHandItem().isEmpty(), "repair replay");
            hand(p, "ward_array", 1);
            waitInField(p, 600);
            click(p, EAST);
            waitInField(p, 600);
            click(p, A.below().south(5));
            check(Journal.pages(p).getBoolean("special.guard.witness") && !legacy.getBoolean("special.guard.witness"), "witness ownership");
            hand(p, "tide_bloom", 2);
            p.setShiftKeyDown(true);
            for (int x : new int[]{2440,2408,2408,2417,2440,2440}) click(p, new BlockPos(x,48,907));
            p.setShiftKeyDown(false);
            check(duty(p).getInt("route") == 3 && p.getMainHandItem().getCount() == 1, "pier consumption");
            hand(p, "ward_array", 1);
            var bag = p.getInventory();
            var snapshot = bag.items.stream().map(ItemStack::copy).toList();
            for (int i=0; i<bag.items.size(); ++i) if (i != bag.selected) bag.setItem(i, new ItemStack(Items.STONE, 64));
            check(cmd(p, prompt(p)) == 0 && duty(p).getInt("claimed") == 0, "full inventory");
            for (int i=0; i<snapshot.size(); ++i) bag.setItem(i, snapshot.get(i));
            int before = cores(p);
            var claim = prompt(p);
            check(cmd(p, claim) == 1 && cmd(p, claim) == 0 && cores(p) == before + 1, "one core per round");
            check(cmd(p, START) == 1 && cmd(p, claim) == 0 && duty(p).getInt("signal") == 0, "old round replay");
            useSeal(p);
            int slot = bag.findSlotMatchingItem(new ItemStack(mineral("abyss_core")));
            check(slot >= 0, "missing remaining core");
            var core = bag.removeItem(slot, 1);
            p.setItemInHand(MAIN_HAND, core);
            p.setShiftKeyDown(true);
            var cancel = prompt(p);
            check(cmd(p, "specialquest cancel") == 1 && cmd(p, cancel) == 0, "cancel");
            var invalid = prompt(p);
            p.setItemInHand(MAIN_HAND, new ItemStack(mineral("raw_abyss_core")));
            check(cmd(p, invalid) == 0 && core.getCount() == 1, "swap");
            p.setItemInHand(MAIN_HAND, core);
            check(cmd(p, invalid) == 0, "swapped confirmation revived");
            var away = prompt(p);
            stand(p, A.west(20));
            waitInField(p,1);
            stand(p,A);
            check(cmd(p,away) == 0 && core.getCount() == 1, "left altar");
            p.setShiftKeyDown(true);
            var offer = prompt(p);
            p.setShiftKeyDown(false);
            Cultivation.spendQi(p, 20);
            var data = Cultivation.get(p);
            check(cmd(other, offer) == 0 && cmd(p, offer) == 1 && cmd(p, offer) == 0 && cmd(p, OFFER) == 0, "offer replay");
            check(core.isEmpty() && Cultivation.get(p).experience() == data.experience()+1200 && Cultivation.get(p).qi() == data.qi()+12, "offer amounts");
            check(duty(other).getInt("signal") == 1 && !duty(other).getBoolean("repaired"), "crossed progress");
            ritual(p, true);
            stand(p, A.east(15)); // Retry on ritual bricks, never replace the sanctuary lodestone.
            story.putString("arts.FORMATION", "done");
            check(story.equals(Journal.pages(p).getCompound("DreamVoyage")), "story changed");
            LOGGER.info("SPECIAL_QA PASS six seals, guard timing, personal witness, route, repair, full bag, claim, seal recipe, offer, interrupted ritual");
        } finally { p.server.getPlayerList().remove(other); }
    }
    static void afterAscension(ServerPlayer p) {
        hand(p, "ward_array", 1);
        stand(p, A);
        check(cmd(p, "zhen guard") == 1, "resume guard");
        waitInField(p, 173);
        check(duty(p).getInt("ticks") == 173, "save mid-round");
    }
    private static void legacy(ServerPlayer p) {
        var rank = Cultivation.get(p).rank();
        var pages = Journal.pages(p);
        check(rank.realm() == Rank.Realm.ASCENSION && cores(p) >= 3 && !pages.getBoolean("special.yuhua.claimed"), "legacy baseline");
        var signed = pages.getCompound("DreamVoyage").getString("signature");
        int before = cores(p);
        hand(p, "ward_array", 1);
        stand(p, A);
        check(cmd(p, START) == 1 && cmd(p, OFFER) == 1 && cmd(p,"zhen guard") == 1, "legacy start");
        for (var marker : List.of(NORTH, EAST, A.below().south(5))) {
            waitInField(p,600);
            click(p,marker);
        }
        useSeal(p);
        int slot = p.getInventory().findSlotMatchingItem(new ItemStack(mineral("abyss_core")));
        p.setItemInHand(MAIN_HAND,p.getInventory().removeItem(slot,1));
        p.setShiftKeyDown(true);
        String offer = prompt(p);
        check(cmd(p,offer) == 1 && cmd(p,offer) == 0 && cores(p) == before - 3, "legacy core consumption");
        check(rank.equals(Cultivation.get(p).rank()) && !signed.isBlank() && signed.equals(pages.getCompound("DreamVoyage").getString("signature")), "legacy rank/signature");
        LOGGER.info("SPECIAL_QA PASS legacy ascension backfill, rank and signature preserved");
    }
    static void restart(ServerPlayer p) {
        if (duty(p).isEmpty()) { legacy(p); return; }
        if (duty(p).getInt("round") == 1) {
            stand(p,A);
            check(Journal.pages(p).getBoolean("special.yuhua.claimed") && cmd(p, OFFER) == 0 && cmd(p, START) == 0
                    && duty(p).getInt("signal") == 3 && !duty(p).getBoolean("repaired"), "legacy restart");
            LOGGER.info("SPECIAL_QA PASS legacy restart, no duplicate");
            return;
        }
        check(Cultivation.get(p).rank().realm() == Rank.Realm.ASCENSION && Journal.pages(p).getBoolean("special.yuhua.claimed"), "ascension restart");
        check(duty(p).getInt("claimed") == 1 && duty(p).getInt("round") == 2, "round restart");
        if (duty(p).getInt("signal") == 1) {
            check(duty(p).getInt("ticks") == 0, "resumed round checkpoint");
            LOGGER.info("SPECIAL_QA PASS repeat restart");
            return;
        }
        check(duty(p).getInt("ticks") == 173, "round timer restart");
        stand(p,A);
        check(cmd(p, OFFER) == 0 && cmd(p, START) == 0, "restart replay");
        check(cmd(p, "zhen guard") == 1, "restart field");
        waitInField(p, 427);
        click(p,NORTH);
        check(duty(p).getInt("signal") == 1, "restart resume");
        LOGGER.info("SPECIAL_QA PASS restart and resume second round");
    }
}
