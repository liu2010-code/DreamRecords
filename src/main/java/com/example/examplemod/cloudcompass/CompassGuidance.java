package com.example.examplemod.cloudcompass;

import static com.example.examplemod.DreamRecords.*;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.component.CustomData;

final class CompassGuidance {
    static int sector(double dx, double dz) {
        return Math.floorMod((int) Math.round(Math.atan2(dx, -dz) * 4 / Math.PI), 8);
    }

    static void update(ServerPlayer p, CompassData data) {
        var site = data.selected(p.getUUID());
        var target = data.target(p.getUUID(), site);
        if (target != null) {
            var level = p.serverLevel();
            var chunk = level.getChunkSource().getChunkNow(target.x, target.z);
            var structure =
                    level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(site.key);
            if (structure == null
                    || chunk != null
                            && (chunk.getStartForStructure(structure) == null
                                    || !chunk.getStartForStructure(structure).isValid())) {
                data.search.invalidate(site, target);
                data.target(p.getUUID(), site, null);
                target = null;
                if (p.containerMenu instanceof CompassMenu menu) menu.notice("invalid");
                else p.displayClientMessage(CloudCompassItem.text("invalid"), true);
            }
        }
        for (var stack : p.getHandSlots()) {
            if (!stack.is(CLOUD_COMPASS.get())) continue;
            var stored = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            if (target == null) {
                if (stored.contains("CloudBearing"))
                    CustomData.update(
                            DataComponents.CUSTOM_DATA, stack, t -> t.remove("CloudBearing"));
                continue;
            }
            var center = target.getMiddleBlockPosition(0);
            double dx = center.getX() - p.getX(), dz = center.getZ() - p.getZ();
            int bearing = sector(dx, dz);
            if (!stored.contains("CloudBearing") || stored.getInt("CloudBearing") != bearing)
                CustomData.update(
                        DataComponents.CUSTOM_DATA, stack, t -> t.putInt("CloudBearing", bearing));
            if (Math.hypot(dx, dz) < CompassConfig.NEAR.get()
                    && !(p.containerMenu instanceof CompassMenu))
                p.displayClientMessage(
                        CloudCompassItem.text(
                                "close",
                                CloudCompassItem.text(site.path),
                                CloudCompassItem.text("dir" + bearing)),
                        true);
        }
    }
}
