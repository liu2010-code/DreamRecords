package com.example.examplemod.cultivation;

import com.example.examplemod.sect.SectResident;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import static com.example.examplemod.DreamRecords.MODID;

/** Admission uses exact ranks. Suppression compares major realms only. */
@EventBusSubscriber(modid = MODID)
public final class RealmRules {
    private RealmRules() {}
    public static void register() { /* Initialize ward attachment before registry freeze. */ }

    public static int tier(Entity entity) {
        if (entity instanceof Player p) return Cultivation.get(p).rank().realm().ordinal();
        if (entity instanceof SectResident npc) return npc.sect.rank(npc.office).realm().ordinal();
        if (entity instanceof RealmGuardian) return Rank.Realm.FOUNDATION.ordinal();
        if (entity instanceof Projectile shot && shot.getOwner() != null && !(shot.getOwner() instanceof Projectile))
            return tier(shot.getOwner());
        return 0;
    }

    public static Component minimum(int tier) {
        return Component.translatable("dreamrecords.required_rank", Rank.ORDER.get(tier * 3).name());
    }

    public static boolean require(Player player, int tier) {
        if (tier(player) >= tier) return true;
        if (player instanceof ServerPlayer p) p.displayClientMessage(minimum(tier), true);
        return false;
    }

    // Track only resistance actually granted by our arts. Never strip an unrelated potion.
    private record Ward(MobEffectInstance effect, int tier, int amplifier, long until) {}
    private static final Supplier<AttachmentType<Ward>> WARD = Cultivation.ATTACHMENTS.register("realm_ward",
            () -> AttachmentType.builder(() -> new Ward(null, 0, 0, 0)).build());

    public static boolean guard(ServerPlayer target, int ticks, int tier) {
        if (!target.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, ticks))) return false;
        var effect = target.getEffect(MobEffects.DAMAGE_RESISTANCE);
        if (effect != null && effect.getAmplifier() == 0)
            target.setData(WARD, new Ward(effect, tier, 0, target.level().getGameTime() + ticks));
        return true;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void pierce(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer target) || !target.hasData(WARD)
                || event.getAmount() <= 0 || event.getSource().getEntity() == null) return;
        var ward = target.getData(WARD);
        var current = target.getEffect(MobEffects.DAMAGE_RESISTANCE);
        if (current == null || current != ward.effect() || current.getAmplifier() != ward.amplifier()
                || current.getDuration() > ward.until() - target.level().getGameTime() + 1) {
            target.removeData(WARD);
        } else if (tier(event.getSource().getEntity()) > Math.min(ward.tier(), tier(target))) {
            target.removeData(WARD);
            target.removeEffect(MobEffects.DAMAGE_RESISTANCE);
            target.displayClientMessage(Component.translatable("dreamrecords.guard_broken"), true);
        }
    }
}
