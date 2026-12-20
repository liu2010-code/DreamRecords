package com.example.examplemod.sect;

import com.example.examplemod.technique.Techniques;
import com.example.examplemod.cultivation.Rank;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum Sect {
    TAIXU("taixu", 0, 108, -240, "listening_blade", Items.STRING, Items.IRON_SWORD),
    DANXIA("danxia", 400, 102, 176, "warming_breath", Items.POPPY, Items.GOLDEN_CARROT),
    XUANWU("xuanwu", -400, 118, -240, "tide_anchor", Items.COBBLESTONE, Items.SHIELD),
    TIANYAN("tianyan", 400, 110, -240, "star_alignment", Items.COPPER_INGOT, Items.SPYGLASS),
    YOUXU("youxu", -400, 96, 176, "echo_record", Items.PAPER, Items.EXPERIENCE_BOTTLE);

    public final String id;
    public final int x, floor, z;
    final String art;
    final Item supply, goods;

    Sect(String id, int x, int floor, int z, String art, Item supply, Item goods) {
        this.id = id;
        this.x = x;
        this.floor = floor;
        this.z = z;
        this.art = art;
        this.supply = supply;
        this.goods = goods;
    }

    // DreamGate first lands at (0,0). These absolute sites must never follow the folded biome atlas.
    public boolean headquarters() { return this == TAIXU; }

    public Rank rank(Office office) {
        int branch = switch (office) {
            case DISCIPLE -> 1;
            case ALCHEMIST -> 3;
            case KEEPER -> 4;
            case ELDER -> 5;
            case MASTER -> 7;
        };
        return Rank.ORDER.get(branch + (headquarters() ? 3 : 0));
    }

    public Component nameText() { return Component.translatable("sect." + id); }
    public Component location() { return Component.translatable("sect." + id + ".location"); }
    boolean joinable() { return this != YOUXU; }
    public ResourceLocation technique() { return Techniques.id(art); }
    java.util.List<String> library() {
        return switch (this) {
            case TAIXU -> java.util.List.of(art, "wind_step", "star_lance");
            case DANXIA -> java.util.List.of(art, "restoring_circle", "glacier_ward");
            case XUANWU -> java.util.List.of(art, "glacier_ward", "returning_tide");
            case TIANYAN -> java.util.List.of(art, "wind_step", "star_lance");
            case YOUXU -> java.util.List.of(art, "restoring_circle", "returning_tide");
        };
    }

    Component artName() { return Component.translatable(technique().toLanguageKey("technique")); }

    public BlockPos position(Office office) {
        return new BlockPos(x + office.x, floor + 1, z + office.z);
    }

    public enum Office {
        MASTER("master", 0, -71), ELDER("elder", -80, -62), KEEPER("keeper", 80, -62),
        ALCHEMIST("alchemist", -80, 24), DISCIPLE("disciple", 80, 24);
        public final String id;
        final int x, z;
        Office(String id, int x, int z) { this.id = id; this.x = x; this.z = z; }
        Component hall() { return Component.translatable("sect.hall." + id); }
    }
}
