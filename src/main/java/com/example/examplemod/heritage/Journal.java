package com.example.examplemod.heritage;

import static com.example.examplemod.DreamRecords.MODID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

public final class Journal {
    public static CompoundTag pages(Player player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(Player.PERSISTED_NBT_TAG))
            data.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        var persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        if (!persisted.contains(MODID)) persisted.put(MODID, new CompoundTag());
        return persisted.getCompound(MODID);
    }

    public static boolean has(Player player, Landmark site, String key) {
        return pages(player).getBoolean(site.site().path + "." + key);
    }

    public static boolean mark(Player player, Landmark site, String key) {
        if (has(player, site, key)) return false;
        pages(player).putBoolean(site.site().path + "." + key, true);
        if (player instanceof ServerPlayer serverPlayer) DaoJournal.refresh(serverPlayer);
        return true;
    }

    public static void explore(ServerPlayer p, Landmark site) {
        if (!mark(p, site, "explored")) return;
        p.displayClientMessage(
                Component.translatable(
                        "heritage.explored", Component.translatable(site.site().nameKey())),
                true);
        var sound =
                switch (site) {
                    case CAOAN -> SoundEvents.AMETHYST_BLOCK_CHIME;
                    case GUANDI -> SoundEvents.BELL_BLOCK;
                    case KAIYUAN -> SoundEvents.EXPERIENCE_ORB_PICKUP;
                    case QINGJING -> SoundEvents.SPYGLASS_USE;
                };
        p.playNotifySound(sound, SoundSource.PLAYERS, .7f, 1f);
        p.serverLevel()
                .sendParticles(
                        ParticleTypes.ENCHANT,
                        p.getX(),
                        p.getY() + 1,
                        p.getZ(),
                        18,
                        .6,
                        .5,
                        .6,
                        .1);
    }
}
