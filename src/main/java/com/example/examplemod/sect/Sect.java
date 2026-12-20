package com.example.examplemod.sect;

import com.example.examplemod.technique.Techniques;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum Sect {
    TAIXU("taixu", -416, 122, 224, "listening_blade", Items.STRING, Items.IRON_SWORD),
    DANXIA("danxia", 128, 102, 736, "warming_breath", Items.POPPY, Items.GOLDEN_CARROT),
    XUANWU("xuanwu", 96, 128, -352, "tide_anchor", Items.COBBLESTONE, Items.SHIELD),
    TIANYAN("tianyan", 608, 101, 176, "star_alignment", Items.COPPER_INGOT, Items.SPYGLASS),
    YOUXU("youxu", 1392, 75, 276, "echo_record", Items.PAPER, Items.EXPERIENCE_BOTTLE);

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

    public Component nameText() { return Component.translatable("sect." + id); }
    public Component location() { return Component.translatable("sect." + id + ".location"); }
    boolean joinable() { return this != YOUXU; }
    public ResourceLocation technique() { return Techniques.id(art); }
    Component artName() { return Component.translatable(technique().toLanguageKey("technique")); }

    public BlockPos position(Office office) {
        return new BlockPos(x + office.x, floor + 1, z + office.z);
    }

    public enum Office {
        MASTER("master", 0, -13), ELDER("elder", -15, -8), KEEPER("keeper", 15, -8),
        ALCHEMIST("alchemist", -15, 9), DISCIPLE("disciple", 13, 8);
        public final String id;
        final int x, z;
        Office(String id, int x, int z) { this.id = id; this.x = x; this.z = z; }
        Component hall() { return Component.translatable("sect.hall." + id); }
    }
}
