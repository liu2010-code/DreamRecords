package com.example.examplemod.exploration;

import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;
import com.example.examplemod.DreamGate;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.cultivation.BreakthroughRitual;
import com.example.examplemod.cultivation.Rank;
import com.example.examplemod.heritage.Journal;
import com.example.examplemod.gametest.GameTestPlayers;
import com.example.examplemod.storage.StorageRings;
import com.example.examplemod.technique.Techniques;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.Direction;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Run in a disposable dedicated-server world. Run again against the same save to verify player persistence. */
@EventBusSubscriber(modid = MODID)
public final class ExpeditionAudit {
    static void check(boolean condition, String why) {
        if (!condition) throw new AssertionError(why);
    }

    private static final boolean mineSupply = java.nio.file.Files.exists(java.nio.file.Path.of("mine-ritual-supply"));
    private static final BlockPos QUARRY = new BlockPos(Sanctuary.CLOUD.x + 32, Sanctuary.CLOUD.floor, Sanctuary.CLOUD.z);
    private static int waiting;
    private static boolean ran;

    @SubscribeEvent public static void run(ServerStartedEvent event) {
        if (!mineSupply) {
            run(event.getServer());
            return;
        }
        var chunk = new net.minecraft.world.level.ChunkPos(QUARRY.offset(8,0,8));
        event.getServer().getLevel(DreamGate.DREAM).getChunkSource().addRegionTicket(
                net.minecraft.server.level.TicketType.FORCED, chunk, 3, chunk);
    }

    @SubscribeEvent public static void waitForQuarry(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) {
        if (!mineSupply || ran) return;
        var level=e.getServer().getLevel(DreamGate.DREAM);
        if (!level.isPositionEntityTicking(QUARRY) || !level.isPositionEntityTicking(QUARRY.offset(15,0,15))) {
            if (++waiting >= 1000) {
                LOGGER.error("EXPEDITION_QA FAIL quarry never started ticking");
                e.getServer().halt(false);
            }
            return;
        }
        ran=true;
        run(e.getServer());
    }

    private static void run(net.minecraft.server.MinecraftServer server) {
        var level = server.getLevel(DreamGate.DREAM);
        ServerPlayer p = null;
        try {
            boolean continuing = java.nio.file.Files.exists(java.nio.file.Path.of("continue-voyage"));
            var profile = continuing ? new GameProfile(UUID.nameUUIDFromBytes("VoyageC".getBytes(java.nio.charset.StandardCharsets.UTF_8)), "VoyageC")
                    : new GameProfile(UUID.fromString("da67e0fb-8409-4ab5-928a-12aa63c82206"), "ExpeditionQA");
            p = GameTestPlayers.join(server.overworld(), profile);
            p.setGameMode(GameType.SURVIVAL);
            if (continuing) check("done".equals(Journal.pages(p).getCompound("DreamVoyage").getString("M15")), "Missing signed story");
            if (Expeditions.cleared(p, Sanctuary.ABYSS)) {
                for (var site : Sanctuary.values()) check(Expeditions.cleared(p, site), "Lost seal " + site);
                check(p.getInventory().countItem(StorageRings.TIDE_RING.get()) == 1, "Lost ring");
                SpecialQuestAudit.restart(p);
                LOGGER.info("EXPEDITION_QA PASS restart");
                return;
            }
            check(!Expeditions.eligible(p, Sanctuary.SNOW), "Missing rank gate");
            if (mineSupply) mineRitualSupply(p);
            cultivate(p, Sanctuary.ABYSS.rank);
            var supply = p.getMainHandItem();
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            int manualsBefore = p.getInventory().countItem(TECHNIQUE_MANUAL.get());
            int relicsBefore = p.getInventory().countItem(RELIC_VESSEL.get());
            check(!Expeditions.eligible(p, Sanctuary.ABYSS), "Premature five-seal unlock");
            for (var site : Sanctuary.values()) {
                var center = new BlockPos(site.x, site.floor, site.z);
                for (int x = site.x - 12 >> 4; x <= site.x + 12 >> 4; x++)
                    for (int z = site.z - 12 >> 4; z <= site.z + 12 >> 4; z++) level.getChunk(x,z);
                var pos = center.above();
                p.teleportTo(level, site.x + .5, site.floor + 1, site.z + 2.5, 180, 0);
                check(Sanctuary.ofBiome(level.getBiome(pos).unwrapKey().orElseThrow().location().getPath()) == site, "Wrong biome " + site);
                check(level.getBlockState(pos).is(Blocks.LODESTONE), "Missing altar " + site);
                var cache = (BarrelBlockEntity)level.getBlockEntity(center.offset(6,-2,-6));
                check(cache != null && cache.getLootTable() != null, "Hidden loot " + site);
                check(!cache.isEmpty(), "Empty cache " + site);
                var herb = ExpeditionItems.plant(site);
                check(level.getBlockState(center.offset(-8,1,6)).is(herb), "Missing herb " + site);
                var stack = new ItemStack(herb, 3);
                p.setItemInHand(InteractionHand.MAIN_HAND, stack);
                var hit = new BlockHitResult(pos.getCenter(),Direction.UP,pos,false);
                var result = p.gameMode.useItemOn(p,level,stack,InteractionHand.MAIN_HAND,hit);
                check(stack.getCount()==2, "Summon " + site + " result=" + result + " count=" + stack.getCount()
                        + " rank=" + Cultivation.get(p).rank() + " dimension=" + p.level().dimension() + " difficulty=" + level.getDifficulty());
                p.gameMode.useItemOn(p,level,stack,InteractionHand.MAIN_HAND,hit);
                check(stack.getCount()==2, "Duplicate summoning cost " + site);
                var boss = level.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(10),
                        m -> m.getPersistentData().contains("ExpeditionAltar")).getFirst();
                check(boss.getHealth()==site.health, "Wrong guardian health " + site);
                boolean damaged = boss.hurt(p.damageSources().playerAttack(p), 2000);
                check(Expeditions.cleared(p,site), "Missing first-clear seal " + site + " damaged=" + damaged
                        + " hp=" + boss.getHealth() + " near=" + p.distanceToSqr(boss) + " alive=" + p.isAlive());
                LOGGER.info("EXPEDITION_QA verified {}", site);
                // Keep the ring and manuals; release the selected slot for the next offering.
                p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            }
            SpecialQuestAudit.run(p);
            p.setItemInHand(InteractionHand.MAIN_HAND, supply);
            cultivate(p, Sanctuary.ABYSS.rank + 1);
            SpecialQuestAudit.afterAscension(p);
            Expeditions.reward(p,Sanctuary.ABYSS);
            check(p.getInventory().countItem(StorageRings.TIDE_RING.get())==1, "Repeat granted another ring");
            check(p.getInventory().countItem(TECHNIQUE_MANUAL.get())==manualsBefore+6, "Missing manuals or duplicate inheritance");
            check(p.getInventory().countItem(RELIC_VESSEL.get())==relicsBefore+2, "Missing relics");
            LOGGER.info("EXPEDITION_QA PASS all six");
        } catch (Throwable t) {
            LOGGER.error("EXPEDITION_QA FAIL", t);
        } finally {
            if (p != null) server.getPlayerList().remove(p);
            server.halt(false);
        }
    }

    // Isolate the actual drop-to-ritual chain. Travel, tool and worksite are supplied by the fixture.
    private static void mineRitualSupply(ServerPlayer p) {
        var world = p.server.getLevel(DreamGate.DREAM);
        var column = QUARRY;
        var pick = Items.DIAMOND_PICKAXE.getDefaultInstance();
        p.setItemInHand(InteractionHand.MAIN_HAND, pick);
        var prior = p.getInventory().countItem(RAW_LING_STONE_ITEM.get());
        check(prior == 0, "unexpected starting ritual supplies");
        int broken = 0;
        for (int x=column.getX(); x<column.getX()+16 && broken<63; x++)
            for (int z=column.getZ(); z<column.getZ()+16 && broken<63; z++) {
                world.getChunk(x >> 4, z >> 4);
                int top=world.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,x,z);
                for (int y=top; y>=32 && broken<63; y--) {
                    var pos=new BlockPos(x,y,z);
                    if (!world.getBlockState(pos).is(LING_STONE.get())) continue;
                    p.teleportTo(world,x+.5,y+1,z+.5,java.util.Set.of(),0,70);
                    check(p.hasCorrectToolForDrops(world.getBlockState(pos))
                            && p.gameMode.destroyBlock(pos), "natural stone could not be mined");
                    for (var drop : world.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                            new AABB(pos).inflate(2), it -> it.getItem().is(RAW_LING_STONE_ITEM.get()))) {
                        drop.setNoPickUpDelay();
                        drop.playerTouch(p);
                    }
                    broken++;
                }
            }
        check(broken==63 && p.getInventory().countItem(RAW_LING_STONE_ITEM.get())==63,"natural supply harvest "+broken+"/"+p.getInventory().countItem(RAW_LING_STONE_ITEM.get()));
        LOGGER.info("RITUAL_SUPPLY_QA harvested 63 raw ling stone in {} using diamond pick",column);
        int slot=p.getInventory().findSlotMatchingItem(RAW_LING_STONE_ITEM.get().getDefaultInstance());
        var supply=p.getInventory().removeItemNoUpdate(slot);
        p.setItemInHand(InteractionHand.MAIN_HAND,supply);
    }

    // Compress elapsed time while using the regular meditation and altar handlers.
    private static void cultivate(ServerPlayer player, int target) {
        var altar = player.blockPosition().below();
        player.serverLevel().setBlockAndUpdate(altar, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        player.setOnGround(true);
        var tick = new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player);
        while (Cultivation.get(player).rank().index() < target) {
            var rank = Cultivation.get(player).rank();
            player.setShiftKeyDown(true);
            player.tickCount -= Math.floorMod(player.tickCount, 20);
            int seconds = 0;
            while (true) {
                var data = Cultivation.get(player);
                if (data.experience() >= data.stats().breakthroughXp() && data.qi() >= data.stats().breakthroughQi()) break;
                check(++seconds <= 86400, "Meditation stalled at " + rank);
                player.tickCount += 20;
                Cultivation.tick(tick);
            }
            if (!mineSupply)
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(RAW_LING_STONE_ITEM.get(), BreakthroughRitual.materials(rank)));
            check(BreakthroughRitual.start(player) == 1, "Unable to start ritual at " + rank);
            player.setXRot(-70);
            for (int i=1; i<=80; i++) {
                player.tickCount++;
                player.setShiftKeyDown(i > 40);
                BreakthroughRitual.tick(tick);
            }
            check(Cultivation.get(player).rank().index() == rank.index()+1, "Ritual failed at " + rank);
        }
        player.setShiftKeyDown(false);
        if (target == Sanctuary.ABYSS.rank) return;
        if (mineSupply) {
            check(player.getInventory().countItem(RAW_LING_STONE_ITEM.get())==0,"altar material balance");
            LOGGER.info("RITUAL_SUPPLY_QA PASS 63 mined, 18 rituals, zero remaining");
        }
        LOGGER.info("EXPEDITION_QA reached ascension by meditation and altar rituals");
    }
}

