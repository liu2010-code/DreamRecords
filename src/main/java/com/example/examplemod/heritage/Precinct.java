package com.example.examplemod.heritage;

import net.minecraft.core.BlockPos;

public interface Precinct extends com.example.examplemod.cloudcompass.CompassFootprint {
    Landmark landmark();

    BlockPos blueprintOrigin();

    boolean originalSize();

    default BlockPos point(int index) {
        return blueprintOrigin().offset(landmark().point(originalSize(), index));
    }

    default boolean interior(BlockPos feet) {
        return landmark().inside(feet.subtract(blueprintOrigin()), originalSize());
    }
}
