package com.example.examplemod.cloudcompass;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class CompassConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    public static final ModConfigSpec.IntValue SCAN = value("scanCooldownSeconds", 30, 1, 3600);
    public static final ModConfigSpec.IntValue LEAP = value("leapCooldownSeconds", 75, 1, 3600);
    public static final ModConfigSpec.IntValue RECALL = value("recallCooldownSeconds", 30, 1, 3600);
    public static final ModConfigSpec.IntValue RANGE = value("scanPlacementRings", 12, 1, 32);
    public static final ModConfigSpec.IntValue CAOAN_RANGE = value("caoanStoryMaxRings", 48, 1, 64);
    public static final ModConfigSpec.IntValue STEP = value("maxLeapBlocks", 2500, 16, 16000);
    public static final ModConfigSpec.IntValue KEEP = value("remainingTrailBlocks", 400, 300, 2000);
    public static final ModConfigSpec.IntValue LEAP_RATE =
            value("leapBlocksPerStone", 500, 1, 16000);
    public static final ModConfigSpec.IntValue RECALL_RATE =
            value("recallBlocksPerStone", 1000, 1, 16000);
    public static final ModConfigSpec.IntValue NEAR = value("nearBlocks", 100, 16, 250);
    public static final ModConfigSpec.IntValue MID = value("middleBlocks", 500, 251, 1000);
    public static final ModConfigSpec.IntValue FAR = value("farBlocks", 2000, 1001, 10000);
    public static final ModConfigSpec SPEC = B.build();

    private static ModConfigSpec.IntValue value(String name, int initial, int min, int max) {
        return B.defineInRange(name, initial, min, max);
    }
}
