package com.example.examplemod.gametest;

import com.example.examplemod.DreamGate;
import java.lang.management.ManagementFactory;
import java.util.Arrays;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;

@EventBusSubscriber(modid=MODID)
public final class SoakProbe {
    private static final int LANES = 4, INTERVAL = 20, WINDOW = 600;
    private static final int duration = Integer.getInteger("qa.soakTicks", 2400);
    private static final ChunkPos[] targets = new ChunkPos[LANES];
    private static final long[] samples = new long[WINDOW];
    private static int ticks, requested, ready;
    private static long drainStarted;

    @SubscribeEvent public static void sample(ServerTickEvent.Post event) {
        var server = event.getServer();
        var level = server.getLevel(DreamGate.DREAM);
        var chunks = level.getChunkSource();
        if (ticks == 0 && Boolean.getBoolean("qa.sprint"))
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "tick sprint " + duration);
        int tick = ticks++;
        samples[tick % WINDOW] = server.getTickTimesNanos()[Math.floorMod(server.getTickCount()-1,100)];
        if (tick % INTERVAL == 0 && tick < duration) {
            for (int lane=0; lane<LANES; lane++) {
                var target = targets[lane];
                if (target != null) {
                    if (chunks.getChunkNow(target.x,target.z) == null) continue;
                    ready++;
                    chunks.removeRegionTicket(TicketType.FORCED,target,2,target);
                }
                target = new ChunkPos(target == null ? 640 : target.x + 1, 360 + lane * 32);
                targets[lane] = target;
                chunks.addRegionTicket(TicketType.FORCED,target,2,target);
                requested++;
            }
        }
        if ((tick+1) % WINDOW == 0) {
            var sorted = samples.clone();
            Arrays.sort(sorted);
            var heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
            LOGGER.info("SOAK_QA ticks={} scheduled={} loaded={} p95_ms={} peak_ms={} over50={} heap_used_mib={} heap_committed_mib={}",
                    ticks, requested, ready, sorted[569]/1e6, sorted[599]/1e6,
                    Arrays.stream(sorted).filter(n -> n > 50_000_000).count(),heap.getUsed() >> 20,heap.getCommitted() >> 20);
        }
        if (ticks >= duration) {
            if (ticks == duration) drainStarted = System.nanoTime();
            for (int lane=0; lane<LANES; lane++) {
                var target = targets[lane];
                if (target == null || chunks.getChunkNow(target.x,target.z) == null) continue;
                ready++;
                chunks.removeRegionTicket(TicketType.FORCED,target,2,target);
                targets[lane]=null;
            }
            if (ticks == duration) LOGGER.info("SOAK_QA end of schedule loaded={}/{}", ready, requested);
            if (ready != requested && System.nanoTime()-drainStarted < 60_000_000_000L) return;
            LOGGER.info("SOAK_QA {} final loaded={}/{} drain_ticks={}", ready==requested ? "PASS" : "FAIL", ready, requested, ticks-duration);
            server.halt(false);
        }
    }
}
