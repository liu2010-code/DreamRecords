package com.example.examplemod.arts;

import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.relic.Relics;
import com.example.examplemod.technique.Technique;
import com.example.examplemod.technique.Techniques;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class Arts {
    private Arts() {}

    public static Item mineral(String name) { return BuiltInRegistries.ITEM.get(Techniques.id(name)); }

    public static int affinity(ServerPlayer player, Technique.Category category) {
        var data = Techniques.data(player);
        var id = data.equipped().get(category);
        var art = id == null ? null : Techniques.find(player, id);
        int practice = art != null && art.category() == category && data.learned().containsKey(id)
                && Cultivation.get(player).rank().index() >= art.rank().index() ? 1 : 0;
        return practice + (Relics.hasActiveRelic(player) ? 1 : 0);
    }

    public static void give(ServerPlayer player, ItemStack stack) {
        player.getInventory().placeItemBackInInventory(stack);
    }

    public static boolean tell(ServerPlayer player, String message) {
        player.sendSystemMessage(Component.literal(message));
        return false;
    }
}
