package com.example.examplemod.sect;

import com.example.examplemod.heritage.Journal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class SectRecords {
    static final int JOIN_REPUTATION = 10, TEACH_REPUTATION = 20, COMMISSION_REWARD = 10;
    private static final String SCHOOL = "primary_school";

    private SectRecords() {}

    private static CompoundTag ledger(ServerPlayer player, Sect sect) {
        var pages = Journal.pages(player);
        String key = "sect_" + sect.id;
        if (!pages.contains(key)) pages.put(key, new CompoundTag());
        return pages.getCompound(key);
    }

    static boolean claimed(ServerPlayer p, Sect sect, net.minecraft.resources.ResourceLocation id) {
        return ledger(p, sect).getBoolean("manual." + id);
    }

    static void markClaimed(ServerPlayer p, Sect sect, net.minecraft.resources.ResourceLocation id) {
        ledger(p, sect).putBoolean("manual." + id, true);
    }

    public static String school(ServerPlayer p) { return Journal.pages(p).getString(SCHOOL); }
    public static boolean confirmMentor(ServerPlayer p, Sect sect) {
        if (!sect.joinable() || !school(p).isEmpty() && !sect.id.equals(school(p))) return false;
        join(p,sect);
        com.example.examplemod.heritage.DaoJournal.recordSchool(p,sect.id);
        return true;
    }
    static void join(ServerPlayer p, Sect sect) { Journal.pages(p).putString(SCHOOL, sect.id); }
    static int reputation(ServerPlayer p, Sect sect) { return ledger(p, sect).getInt("standing"); }
    static void changeStanding(ServerPlayer p, Sect sect, int delta) {
        ledger(p, sect).putInt("standing", Math.clamp(reputation(p, sect) + delta, -50, 100));
    }
    static int stage(ServerPlayer p, Sect sect) { return ledger(p, sect).getInt("commission"); }
    public static String commissionNote(ServerPlayer p, Sect sect) {
        return switch (stage(p,sect)) {
            case 1 -> "已接取，向长老查阅旧录";
            case 2 -> "已查录，向值守弟子交付物资";
            default -> "可在演武场接取";
        };
    }
    static void stage(ServerPlayer p, Sect sect, int stage) { ledger(p, sect).putInt("commission", stage); }

    static void assault(ServerPlayer p, Sect sect) {
        changeStanding(p, sect, -5);
        ledger(p, sect).putLong("truce", p.server.overworld().getGameTime() + 1200);
    }

    static boolean hostile(ServerPlayer p, Sect sect) {
        return ledger(p, sect).getLong("truce") > p.server.overworld().getGameTime();
    }

    static boolean pay(ServerPlayer p, Item item, int count) {
        var slots = p.getInventory().items;
        int total = 0;
        for (var stack : slots) if (stack.is(item)) total += stack.getCount();
        if (total < count) return false;
        for (int slot = 0; slot < slots.size(); slot++) {
            var stack = slots.get(slot);
            if (!stack.is(item)) continue;
            int take = Math.min(count, stack.getCount());
            stack.shrink(take);
            // The audience menu has no inventory slots, so it cannot broadcast payment changes.
            p.connection.send(new ClientboundContainerSetSlotPacket(
                    ClientboundContainerSetSlotPacket.PLAYER_INVENTORY, 0, slot, stack));
            count -= take;
            if (count == 0) break;
        }
        p.getInventory().setChanged();
        return true;
    }

    static void give(ServerPlayer p, ItemStack result) {
        p.getInventory().placeItemBackInInventory(result);
    }
}
