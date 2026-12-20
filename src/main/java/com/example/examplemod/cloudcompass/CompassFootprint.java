package com.example.examplemod.cloudcompass;

import net.minecraft.core.BlockPos;

/** Tests the walkable architectural footprint in the saved piece's own scale and grade. */
public interface CompassFootprint {
    boolean containsCompassVisitor(BlockPos feet);
}
