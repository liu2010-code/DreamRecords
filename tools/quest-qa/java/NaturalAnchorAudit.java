package com.example.examplemod.quest;

import com.example.examplemod.DreamGate;
import com.example.examplemod.heritage.GuideMenu;
import com.example.examplemod.heritage.Precinct;
import com.example.examplemod.heritage.SiteGuide;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;

/** Fixed-seed integration of natural structure generation, guide interaction and first passage. */
@EventBusSubscriber(modid=MODID)
public final class NaturalAnchorAudit {
    private static final List<Place> sites = List.of(Place.GUARD, Place.MONK, Place.MERCHANT, Place.WATCHER);
    private static final int[][] origins = {{2720,3120},{-1184,-2064},{2144,688},{3031,-10633}};
    private static final boolean enabled = Files.exists(Path.of("natural-anchors"));
    private static int index, waiting;
    private static ServerPlayer visitor;
    private static ChunkPos approach;
    private static java.util.UUID deadGuide;
    private static SiteGuide previousGuide;
    private static int shutdownTicks;
    private static final Path restartMarker = Path.of("restart-at-guide-death");
    private static final Path deadGuideId = Path.of("dead-guide-id");
    static boolean enabled() { return enabled; }

    @SubscribeEvent public static void beforeTick(ServerTickEvent.Pre event) {
        if (enabled && visitor != null) visitor.setOnGround(true);
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        if (!enabled) return;
        if (index >= sites.size()) {
            if (++shutdownTicks == 100) event.getServer().halt(false);
            return;
        }
        var server = event.getServer();
        var level = server.overworld();
        var site = sites.get(index);
        try {
            if (visitor == null) {
                var structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(site.anchor.site().key);
                var origin = new BlockPos(origins[index][0],80,origins[index][1]);
                var found = level.getChunkSource().getGenerator().findNearestMapStructure(level,HolderSet.direct(structure),origin,16,false);
                VoyageAudit.check(found != null,"missing natural " + site);
                var chunk = new ChunkPos(found.getFirst());
                var start = level.getChunk(chunk.x,chunk.z).getStartForStructure(structure.value());
                var precinct = (Precinct)start.getPieces().getFirst();
                var home = precinct.point(0);
                level.getChunk(home);
                LOGGER.info("Anchor {} home {} floor={} feet={} head={} inside={}", site, home,
                        level.getBlockState(home.below()),level.getBlockState(home),level.getBlockState(home.above()),precinct.containsCompassVisitor(home.north()));
                visitor = VoyageAudit.join(server,"Anchor" + index);
                var stand = StoryTravel.landing(visitor,level,home.north());
                VoyageAudit.check(stand != null,"no approach " + site);
                approach = new ChunkPos(BlockPos.containing(stand));
                level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.FORCED,approach,2,approach);
                visitor.teleportTo(level,stand.x,stand.y,stand.z,Set.of(),0,0);
                visitor.setOnGround(true);
                waiting = 0;
                if (index == 0 && Files.exists(restartMarker) && Files.exists(deadGuideId)) {
                    deadGuide = java.util.UUID.fromString(Files.readString(deadGuideId));
                    VoyageAudit.check("rubbing".equals(Ledger.of(visitor).tag.getString("M01")), "restart lost M01");
                }
            }
            visitor.setOnGround(true);
            if (deadGuide != null) {
                var entity = level.getEntity(deadGuide);
                if (!(entity instanceof SiteGuide replacement) || replacement == previousGuide || !replacement.isAlive()) {
                    VoyageAudit.check(++waiting < 200, "guide did not respawn " + site + " at " + visitor.blockPosition());
                    return;
                }
                LOGGER.info("GUIDE_DEATH_QA restored {} at {}", site, replacement.blockPosition());
                var landing = StoryTravel.landing(visitor, level, replacement.blockPosition());
                VoyageAudit.check(landing != null, "no safe approach to replacement");
                visitor.teleportTo(level, landing.x, landing.y, landing.z, Set.of(), 0, 0);
                VoyageAudit.check(site.near(visitor), "cannot speak to replacement");
                VoyageAudit.act(visitor, "M01", "rubbing", "tail");
                deadGuide = null;
                previousGuide = null;
            } else {
                if (!site.near(visitor)) {
                    if (waiting == 190) LOGGER.info("Anchor {} arrived={} nearbyGuides={}",site,
                            com.example.examplemod.heritage.Journal.has(visitor,site.anchor,"arrived"),
                            level.getEntitiesOfClass(SiteGuide.class,visitor.getBoundingBox().inflate(32)).stream().map(g -> g.blockPosition().toString()).toList());
                    VoyageAudit.check(++waiting < 200, "guide unavailable at " + site + " " + visitor.blockPosition());
                    return;
                }
                var guide = level.getEntitiesOfClass(SiteGuide.class,visitor.getBoundingBox().inflate(6),g -> g.site == site.anchor).getFirst();
                visitor.interactOn(guide,InteractionHand.MAIN_HAND);
                VoyageAudit.check(visitor.containerMenu instanceof GuideMenu && visitor.containerMenu.clickMenuButton(visitor,6),"guide menu " + site);
                VoyageAudit.act(visitor,"M01","turn","do");
                deadGuide = guide.getUUID();
                previousGuide = guide;
                guide.kill();
                VoyageAudit.check(!guide.isAlive(), "guide survived");
                waiting = 0;
                if (index == 0 && Files.exists(restartMarker) && !Files.exists(deadGuideId)) {
                    Files.writeString(deadGuideId, deadGuide.toString());
                    LOGGER.info("GUIDE_DEATH_QA stopping with M01 rubbing pending");
                    server.halt(false);
                }
                return;
            }
            VoyageAudit.travel(visitor);
            VoyageAudit.check(visitor.level().dimension() == DreamGate.DREAM,"passage " + site);
            LOGGER.info("NATURAL_ANCHOR_QA entered from {}",site);
            server.getPlayerList().remove(visitor);
            level.getChunkSource().removeRegionTicket(net.minecraft.server.level.TicketType.FORCED,approach,2,approach);
            visitor=null;
            if (++index == sites.size()) {
                LOGGER.info("NATURAL_ANCHOR_QA PASS all four");
                LOGGER.info("GUIDE_DEATH_QA PASS all four replacements and M01 submissions");
                if (Files.exists(Path.of("stop-immediately"))) server.halt(false);
            }
        } catch (Throwable error) {
            LOGGER.error("NATURAL_ANCHOR_QA FAIL",error);
            index=sites.size();
            server.halt(false);
        }
    }
}
