package survivalqa;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod("survivalqa")
public class Timings {
    static volatile String phase = "startup";
    private long start, last;
    private String name;
    public Timings() {
        NeoForge.EVENT_BUS.addListener(this::pre);
        NeoForge.EVENT_BUS.addListener(this::post);
    }
    void pre(ServerTickEvent.Pre event) {
        last = start;
        start = System.nanoTime();
        name = phase;
    }
    void post(ServerTickEvent.Post event) {
        if (!name.equals("startup")) System.out.println("TIMING " + name + " " + (System.nanoTime()-start)/1000 + " " + (start-last)/1000);
    }
}
