package com.example.examplemod.worldgen.dream;

import java.util.Set;

/** Continuous drainage and geological masks in block coordinates. Mirrored far watersheds meet at divides. */
record DreamAtlas(double x, double z, double bamboo, double snow, double ruins, double palace, double abyss,
                 double river, double creek, double rift, double tarn, double crypt, double icePass) {
    static final Set<String> BIOMES = Set.of("cloud_peaks", "mist_meadow", "pine_ridge", "jade_bamboo", "herbal_creek", "spirit_forest",
            "ancient_snowpeaks", "glacial_grotto", "sunken_port", "withered_woods", "deep_necropolis", "celestial_terrace", "star_tarn", "last_tide", "chaos_rift");

    static DreamAtlas at(int worldX, int worldZ) {
        double x = fold(worldX, -2300, 3300), z = fold(worldZ, -2200, 2100);
        double bamboo = hill(x, z, 180, 980, 1050, 850);
        double snow = hill(x, z, -900, -1100, 1200, 1050);
        double ruins = hill(x, z, 1480, 140, 1150, 850);
        double palace = hill(x, z, 1420, -740, 850, 670);
        double abyss = hill(x, z, 2430, 940, 1150, 840);
        double streamZ = 130 + 65 * Math.sin(x / 195) + 0.53 * Math.max(0, x - 1200) + 0.57 * Math.min(0, x + 130);
        double branchX = 1100 - 0.78 * z + 63 * Math.sin(z / 154);
        return new DreamAtlas(x, z, bamboo, snow, ruins, palace, abyss, Math.abs(z - streamZ), Math.abs(x - branchX),
                Math.abs(z - 940 - 0.36 * (x - 2420) - 27 * Math.sin((x - 2420) / 105)),
                radius(x,z,1420,-740,102,67), radius(x,z,1450,160,92,47), Math.abs(z + 1100 - 35 * Math.sin((x + 900) / 120)));
    }

    String biome(int y) {
        if (abyss > 0.16) return rift < 47 && abyss > 0.45 ? "chaos_rift" : "last_tide";
        if (palace > 0.22 && y >= 144) return tarn < 1.05 ? "star_tarn" : "celestial_terrace";
        if (ruins > 0.15) {
            if (y < 45 && crypt < 1.25) return "deep_necropolis";
            return z < 250 + 85 * Math.cos(x / 190) ? "sunken_port" : "withered_woods";
        }
        if (snow > 0.23) return y < 163 && y > 85 && icePass < 70 ? "glacial_grotto" : "ancient_snowpeaks";
        if (bamboo > 0.17) {
            if (creek < 69) return "herbal_creek";
            return z > 1080 + 75 * Math.sin(x / 180) ? "spirit_forest" : "jade_bamboo";
        }
        if (river < 83) return "mist_meadow";
        return z < -250 + 74 * Math.sin(x / 200) ? "pine_ridge" : "cloud_peaks";
    }

    private static double fold(int coordinate, int min, int max) {
        int width = max - min;
        return max - Math.abs(Math.floorMod(coordinate - min, 2 * width) - width);
    }
    static double radius(double x, double z, double cx, double cz, double rx, double rz) {
        return Math.hypot((x - cx) / rx, (z - cz) / rz);
    }
    static double hill(double x, double z, double cx, double cz, double rx, double rz) {
        return smooth(1 - radius(x,z,cx,cz,rx,rz));
    }
    static double smooth(double value) {
        double t = Math.clamp(value, 0, 1);
        return t * t * (3 - 2 * t);
    }
    static double mix(double from, double to, double amount) { return from + (to - from) * amount; }
}
