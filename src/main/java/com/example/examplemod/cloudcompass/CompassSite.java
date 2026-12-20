package com.example.examplemod.cloudcompass;

import com.example.examplemod.DreamRecords;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Ordinals are menu indices only. Saves always use the stable registry path. */
public enum CompassSite {
    GUANDI("guandi_temple"),
    KAIYUAN("kaiyuan_temple"),
    QINGJING("qingjing_mosque"),
    CAOAN("caoan");
    public static final CompassSite[] ALL = values();
    public final String path;
    public final ResourceKey<Structure> key;

    CompassSite(String path) {
        this.path = path;
        key =
                ResourceKey.create(
                        Registries.STRUCTURE,
                        ResourceLocation.fromNamespaceAndPath(
                                DreamRecords.MODID, path));
    }

    public String nameKey() {
        return "compass.dreamrecords." + path;
    }
}
