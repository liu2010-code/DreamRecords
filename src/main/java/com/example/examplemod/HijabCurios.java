package com.example.examplemod;

import net.minecraft.world.entity.player.Player;
import top.theillusivec4.curios.api.CuriosApi;

final class HijabCurios {
    static boolean isWorn(Player player) {
        return CuriosApi.getCuriosInventory(player).flatMap(inventory -> inventory.getStacksHandler("head"))
                .map(head -> {
                    var stacks = head.getStacks();
                    for (int i = 0; i < stacks.getSlots(); i++) {
                        if (stacks.getStackInSlot(i).is(DreamRecords.TEAL_HIJAB.get())
                                && head.getActiveStates().get(i)) return true;
                    }
                    return false;
                }).orElse(false);
    }
}
