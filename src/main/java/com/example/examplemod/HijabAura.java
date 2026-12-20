package com.example.examplemod;

import com.example.examplemod.cultivation.RealmRules;

import com.mojang.serialization.Codec;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@EventBusSubscriber(modid = DreamRecords.MODID)
public final class HijabAura {
    private static final int RADIUS = 10;
    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(
            NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DreamRecords.MODID);
    private static final Supplier<AttachmentType<Set<Mob>>> IN_RANGE = ATTACHMENTS.register("hijab_range",
            () -> AttachmentType.<Set<Mob>>builder(() -> new HashSet<>()).build());
    // Vanilla saves NoAI, so save ownership alongside it to allow recovery after a reload.
    private static final Supplier<AttachmentType<Boolean>> SUPPRESSED = ATTACHMENTS.register("hijab_suppressed",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).build());

    @SubscribeEvent
    public static void collectNearbyEnemies(LevelTickEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var affected = level.getData(IN_RANGE);
        affected.clear();
        for (var player : level.players()) {
            if (!player.isAlive() || player.isSpectator()) continue;
            if (!player.getItemBySlot(EquipmentSlot.HEAD).is(DreamRecords.TEAL_HIJAB.get())
                    && !WeaponCrystal.GREEN.heldBy(player)
                    && !(ModList.get().isLoaded("curios") && HijabCurios.isWorn(player))) continue;
            affected.addAll(level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(RADIUS),
                    mob -> mob instanceof Enemy && RealmRules.tier(mob) == 0 && mob.isAlive() && player.distanceToSqr(mob) <= RADIUS * RADIUS));
        }
    }

    @SubscribeEvent
    public static void updateEnemy(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof Mob mob && mob instanceof Enemy && mob.level() instanceof ServerLevel level)) return;
        if (level.getData(IN_RANGE).contains(mob)) {
            if (!mob.isNoAi()) {
                mob.getNavigation().stop();
                mob.setTarget(null);
                mob.setNoAi(true);
                mob.setData(SUPPRESSED, true);
            }
        } else if (mob.hasData(SUPPRESSED)) {
            mob.setNoAi(false);
            mob.removeData(SUPPRESSED);
        }
    }
}
