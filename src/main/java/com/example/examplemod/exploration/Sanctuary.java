package com.example.examplemod.exploration;

import com.example.examplemod.cultivation.Rank;
import com.example.examplemod.sect.Sect;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/** Each repeated watershed contains a complete set, including on the far side of old explored chunks. */
public enum Sanctuary {
    CLOUD(-56, 98, 8, 0, "mist_bell", "cloudstone", EntityType.FOX, EntityType.SPIDER, 24, 3, Sect.TAIXU),
    GROVE(256, 99, 992, 3, "seven_leaf", "wood_jade", EntityType.PANDA, EntityType.CAVE_SPIDER, 38, 4, Sect.DANXIA),
    SNOW(-872, 203, -1192, 6, "frost_lichen", "frost_marrow", EntityType.GOAT, EntityType.STRAY, 64, 6, Sect.XUANWU),
    RUINS(1512, 73, 248, 9, "pale_shelf", "voidstone", EntityType.CAT, EntityType.HUSK, 88, 8, Sect.YOUXU),
    SKY(1528, 228, -760, 12, "star_sedge", "stellar_iron", EntityType.ALLAY, EntityType.VINDICATOR, 124, 10, Sect.TIANYAN),
    ABYSS(2328, 40, 1032, 17, "tide_bloom", "abyss_core", EntityType.TURTLE, EntityType.DROWNED, 180, 12, null);

    public final String id = name().toLowerCase(Locale.ROOT);
    public final int x, floor, z, rank, health, damage;
    public final String herb, mineral;
    public final EntityType<? extends Mob> beast, guardian;
    public final Sect sect;

    Sanctuary(int x, int floor, int z, int rank, String herb, String mineral,
              EntityType<? extends Mob> beast, EntityType<? extends Mob> guardian, int health, int damage, Sect sect) {
        this.x = x;
        this.floor = floor;
        this.z = z;
        this.rank = rank;
        this.herb = herb;
        this.mineral = mineral;
        this.beast = beast;
        this.guardian = guardian;
        double scale = com.example.examplemod.cultivation.RealmPower.scale(Rank.ORDER.get(rank));
        this.health = Math.round((float) (health + 27 * (scale - 1)));
        this.damage = Math.round((float) (damage + 2.8 * (scale - 1)));
        this.sect = sect;
    }

    public Component label(String part) { return Component.translatable("expedition." + id + "." + part); }
    public Rank requiredRank() { return Rank.ORDER.get(rank); }

    // Repeats match DreamAtlas's full (unmirrored) terrain period on each axis.
    public int dx(int worldX) { return Math.floorMod(worldX - x + 5600, 11200) - 5600; }
    public int dz(int worldZ) { return Math.floorMod(worldZ - z + 4300, 8600) - 4300; }
    public BlockPos center(int worldX, int worldZ) { return new BlockPos(worldX - dx(worldX), floor, worldZ - dz(worldZ)); }

    private static final Sanctuary[] ALL = values();
    public static Sanctuary nearby(int x, int z, int radius) {
        for (var site : ALL) if (Math.abs(site.dx(x)) <= radius && Math.abs(site.dz(z)) <= radius) return site;
        return null;
    }

    public static Sanctuary ofBiome(String path) {
        return switch (path) {
            case "cloud_peaks", "mist_meadow", "pine_ridge" -> CLOUD;
            case "jade_bamboo", "herbal_creek", "spirit_forest" -> GROVE;
            case "ancient_snowpeaks", "glacial_grotto" -> SNOW;
            case "sunken_port", "withered_woods", "deep_necropolis" -> RUINS;
            case "celestial_terrace", "star_tarn" -> SKY;
            case "last_tide", "chaos_rift" -> ABYSS;
            default -> null;
        };
    }
}

