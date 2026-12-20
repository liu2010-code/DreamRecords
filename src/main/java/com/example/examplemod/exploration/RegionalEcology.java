package com.example.examplemod.exploration;

import static com.example.examplemod.DreamRecords.MODID;
import com.example.examplemod.DreamGate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

@EventBusSubscriber(modid = MODID)
public final class RegionalEcology {
    @SubscribeEvent public static void wildSpawn(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL || !(event.getLevel() instanceof ServerLevel level)
                || level.dimension() != DreamGate.DREAM) return;
        var mob = event.getEntity();
        var region = level.getBiome(mob.blockPosition()).unwrapKey()
                .map(key -> Sanctuary.ofBiome(key.location().getPath())).orElse(null);
        if (region == null || mob.getRandom().nextInt(3) != 0) return;
        var species = switch (region) {
            case CLOUD -> EntityType.SPIDER;
            case GROVE -> EntityType.CAVE_SPIDER;
            case SNOW -> EntityType.STRAY;
            case RUINS -> EntityType.HUSK;
            case SKY -> EntityType.SKELETON;
            case ABYSS -> EntityType.WITHER_SKELETON;
        };
        if (mob.getType() != species) return;
        mob.setCustomName(region.label("enemy"));
        mob.getPersistentData().putString("ExpeditionForager", region.id);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(16 + region.rank * 2);
        mob.setHealth(mob.getMaxHealth());
    }

    @SubscribeEvent public static void drops(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer) || event.getEntity().getRandom().nextInt(3) != 0) return;
        var mob = event.getEntity();
        var id = mob.getPersistentData().getString("ExpeditionForager");
        if (id.isEmpty()) return;
        for (var region : Sanctuary.values()) if (id.equals(region.id))
            event.getDrops().add(new ItemEntity(mob.level(), mob.getX(), mob.getY(), mob.getZ(),
                    new ItemStack(ExpeditionItems.plant(region))));
    }
}

