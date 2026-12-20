package com.example.examplemod.sect;

import com.example.examplemod.DreamGate;
import com.example.examplemod.technique.Techniques;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

public final class SectSites {
    // Local template origin and terrain shoulder. Coordinates are shared with the architectural drawings.
    public static final int HALF_WIDTH = 24, NORTH = 20, SOUTH = 32;
    private static final Sect[] SITES = Sect.values();

    public static Sect nearby(int x, int z) {
        for (Sect sect : SITES)
            if (Math.abs((long)x - sect.x) <= HALF_WIDTH + 32 && z >= sect.z - NORTH - 32 && z <= sect.z + SOUTH + 32)
                return sect;
        return null;
    }

    public static void decorate(WorldGenLevel level, ChunkPos chunk) {
        if (!level.getLevel().dimension().equals(DreamGate.DREAM)) return;
        var sect = nearby(chunk.getMiddleBlockX(), chunk.getMiddleBlockZ());
        if (sect == null) return;
        int x = chunk.getMinBlockX(), z = chunk.getMinBlockZ();
        if (x + 15 < sect.x - HALF_WIDTH || x > sect.x + HALF_WIDTH || z + 15 < sect.z - NORTH || z > sect.z + SOUTH) return;
        var origin = new BlockPos(sect.x - HALF_WIDTH, sect.floor, sect.z - NORTH);
        var box = new BoundingBox(x, sect.floor, z, x + 15, sect.floor + 24, z + 15);
        var template = level.getLevel().getStructureManager().get(Techniques.id("sects/" + sect.id)).orElseThrow();
        var settings = new StructurePlaceSettings().setBoundingBox(box).setIgnoreEntities(true).setKnownShape(true);
        template.placeInWorld(level, origin, origin, settings, level.getRandom(), 2);
        for (var office : Sect.Office.values()) {
            var pos = sect.position(office);
            if (chunk.equals(new ChunkPos(pos))) level.addFreshEntity(SectResident.atPost(level.getLevel(), sect, office));
        }
    }
}
