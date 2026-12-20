package com.example.examplemod.exploration;

import com.example.examplemod.sect.Sect;
import com.example.examplemod.sect.SectResident;
import com.example.examplemod.technique.Techniques;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

public final class ExpeditionSites {
    public static void decorate(WorldGenLevel level, ChunkPos chunk) {
        var site = Sanctuary.nearby(chunk.getMiddleBlockX(), chunk.getMiddleBlockZ(), 22);
        if (site == null) {
            plantWildHerbs(level, chunk);
            return;
        }
        var center = site.center(chunk.getMiddleBlockX(), chunk.getMiddleBlockZ());
        var origin = center.offset(-12, -4, -12);
        int x = chunk.getMinBlockX(), z = chunk.getMinBlockZ();
        var bounds = new BoundingBox(x, origin.getY(), z, x + 15, center.getY() + 15, z + 15);
        if (!bounds.intersects(new BoundingBox(origin.getX(), origin.getY(), origin.getZ(),
                center.getX() + 12, center.getY() + 15, center.getZ() + 12))) return;
        var template = level.getLevel().getStructureManager().get(Techniques.id("expeditions/" + site.id)).orElseThrow();
        template.placeInWorld(level, origin, origin, new StructurePlaceSettings().setBoundingBox(bounds)
                .setIgnoreEntities(true).setKnownShape(true), level.getRandom(), 2);
        var pos = center.offset(-7, 1, 5);
        if (chunk.equals(new ChunkPos(pos))) {
            var mob = site.beast.create(level.getLevel());
            if (mob != null) {
                mob.moveTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5, 0, 0);
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null);
                if (mob instanceof Fox fox) fox.setVariant(Fox.Type.SNOW);
                mob.setCustomName(site.label("beast"));
                mob.getPersistentData().putString("ExpeditionBeast", site.id);
                mob.setPersistenceRequired();
                mob.restrictTo(pos, 8);
                level.addFreshEntity(mob);
            }
        }
        var post = center.offset(7, 1, 5);
        if (site.sect != null && chunk.equals(new ChunkPos(post)))
            level.addFreshEntity(SectResident.atOutpost(level.getLevel(), site.sect, Sect.Office.ELDER, post));
    }

    private static void plantWildHerbs(WorldGenLevel level, ChunkPos chunk) {
        var rng = RandomSource.create(level.getSeed() ^ (chunk.toLong() * 6364136223846793005L));
        if (rng.nextInt(12) != 0) return;
        for (int i = 0; i < 4; i++) {
            int x = chunk.getBlockX(5 + rng.nextInt(7)), z = chunk.getBlockZ(5 + rng.nextInt(7));
            var pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (!level.isEmptyBlock(pos) || !level.getFluidState(pos.below()).isEmpty()) continue;
            var site = level.getBiome(pos).unwrapKey().map(key -> Sanctuary.ofBiome(key.location().getPath())).orElse(null);
            if (site == null) continue;
            var state = ExpeditionItems.plant(site).defaultBlockState().setValue(MedicinePatch.RIPE, true);
            if (state.canSurvive(level, pos) && !level.getBlockState(pos.below()).is(Blocks.BEDROCK))
                level.setBlock(pos, state, 2);
        }
    }
}

