package com.example.examplemod.sect;

import static com.example.examplemod.DreamRecords.MODID;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.technique.TechniqueManual;
import com.example.examplemod.technique.Techniques;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.registries.*;

public final class SectMenu extends AbstractContainerMenu {
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<SectMenu>> TYPE = MENUS.register("sect_audience",
            () -> new MenuType<>(SectMenu::new, FeatureFlags.DEFAULT_FLAGS));
    enum Action { ACCEPT, DELIVER, READ, TRADE, BREW, JOIN, LEARN, BUY_HERB, SELL_HERB, NEXT_BOOK, TAKE_BOOK }

    private final ContainerData data = new SimpleContainerData(8);
    private final SectResident npc;
    private final Player owner;

    public SectMenu(int id, Inventory inv) { this(id, inv, null); }
    SectMenu(int id, Inventory inv, SectResident npc) {
        super(TYPE.get(), id);
        owner = inv.player;
        this.npc = npc;
        if (npc != null) {
            data.set(0, npc.sect.ordinal());
            data.set(1, npc.office.ordinal());
            refresh((ServerPlayer) owner);
        }
        addDataSlots(data);
    }

    private void refresh(ServerPlayer p) {
        if (npc.office == Sect.Office.ELDER)
            data.set(7, SectRecords.claimed(p, npc.sect, book()) ? 1 : 0);
        data.set(2, SectRecords.reputation(p, npc.sect));
        data.set(3, SectRecords.stage(p, npc.sect));
        data.set(4, SectRecords.school(p).equals(npc.sect.id) ? 1 : 0);
    }

    ResourceLocation book() { return Techniques.id(sect().library().get(data.get(6))); }
    boolean claimed() { return data.get(7) != 0; }
    Component bookLabel() {
        var id = book();
        var art = Techniques.find(owner, id);
        if (art == null) return Component.translatable("sect.notice.13");
        return Component.translatable("sect.library", Component.translatable(id.toLanguageKey("technique")), art.rank().name());
    }

    Sect sect() { return Sect.values()[data.get(0)]; }
    Sect.Office office() { return Sect.Office.values()[data.get(1)]; }
    int standing() { return data.get(2); }
    int stage() { return data.get(3); }
    boolean member() { return data.get(4) != 0; }
    int price() { return member() ? 3 : 4; }
    Component notice() {
        if (office() == Sect.Office.ELDER && data.get(5) == 0 && stage() != 0)
            return Component.translatable("sect.stage." + stage(), sect().supply.getDescription());
        return Component.translatable("sect.notice." + data.get(5));
    }

    Action primary() {
        return switch (office()) {
            case MASTER -> Action.LEARN;
            case ELDER -> Action.READ;
            case KEEPER -> Action.TRADE;
            case ALCHEMIST -> Action.BREW;
            case DISCIPLE -> stage() == 0 ? Action.ACCEPT : Action.DELIVER;
        };
    }

    @Override public boolean stillValid(Player p) {
        return p == owner && p.isAlive() && !p.isSpectator() && (npc == null ? p.level().isClientSide :
                npc.isAlive() && p.level() == npc.level() && p.distanceToSqr(npc) <= 36 && npc.hasLineOfSight(p)
                && !SectRecords.hostile((ServerPlayer) p, npc.sect));
    }

    @Override public ItemStack quickMoveStack(Player p, int slot) { return ItemStack.EMPTY; }

    @Override public boolean clickMenuButton(Player player, int button) {
        if (!(player instanceof ServerPlayer p) || p.containerMenu != this || !stillValid(p)
                || button < 0 || button >= Action.values().length) return false;
        refresh(p);
        Action action = Action.values()[button];
        boolean herbTrade = office() == Sect.Office.ALCHEMIST && (action == Action.BUY_HERB || action == Action.SELL_HERB);
        boolean library = office() == Sect.Office.ELDER && (action == Action.NEXT_BOOK || action == Action.TAKE_BOOK);
        if (!library && !herbTrade && action != primary() && !(action == Action.JOIN && office() == Sect.Office.MASTER && sect().joinable())) return false;
        int message = execute(p, action);
        refresh(p);
        data.set(5, message);
        broadcastChanges();
        return true;
    }

    private int execute(ServerPlayer p, Action action) {
        Sect sect = npc.sect;
        switch (action) {
            case ACCEPT -> {
                SectRecords.stage(p, sect, 1);
                return 1;
            }
            case NEXT_BOOK -> {
                data.set(6, (data.get(6) + 1) % sect.library().size());
                return 0;
            }
            case TAKE_BOOK -> {
                if (!com.example.examplemod.cultivation.Cultivation.inDream(p)) return 13;
                var id = book();
                var art = Techniques.find(p, id);
                if (art == null) return 13;
                if (!Techniques.meets(p, art)) return 14;
                if (SectRecords.claimed(p, sect, id)) return 15;
                var stack = TechniqueManual.stack(DreamRecords.TECHNIQUE_MANUAL.get(), id, art);
                if (p.getInventory().getSlotWithRemainingSpace(stack) < 0 && p.getInventory().getFreeSlot() < 0) return 16;
                SectRecords.give(p, stack);
                SectRecords.markClaimed(p, sect, id);
                return 17;
            }
            case READ -> {
                if (stage() == 1) SectRecords.stage(p, sect, 2);
                return 2;
            }
            case DELIVER -> {
                if (stage() != 2) return 3;
                if (!SectRecords.pay(p, sect.supply, 4)) return 4;
                SectRecords.stage(p, sect, 0);
                SectRecords.changeStanding(p, sect, SectRecords.COMMISSION_REWARD);
                SectRecords.give(p, new ItemStack(Items.EMERALD, 2));
                return 5;
            }
            case TRADE -> {
                if (!SectRecords.pay(p, Items.EMERALD, price())) return 4;
                SectRecords.give(p, new ItemStack(sect.goods));
                return 6;
            }
            case BUY_HERB -> {
                if (!SectRecords.pay(p, Items.EMERALD, price())) return 4;
                SectRecords.give(p, new ItemStack(com.example.examplemod.arts.Arts.mineral("seven_leaf")));
                return 6;
            }
            case SELL_HERB -> {
                if (!SectRecords.pay(p, com.example.examplemod.arts.Arts.mineral("seven_leaf"), 4)) return 4;
                SectRecords.give(p, new ItemStack(Items.EMERALD));
                com.example.examplemod.quest.ArtCommission.HERBALISM.complete(p);
                return 6;
            }
            case BREW -> {
                if (!SectRecords.pay(p, Items.SWEET_BERRIES, 3)) return 4;
                var potion = new ItemStack(Items.POTION);
                potion.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.HEALING));
                SectRecords.give(p, potion);
                return 6;
            }
            case JOIN -> {
                if (member()) return 7;
                if (!SectRecords.school(p).isEmpty()) return 8;
                if (standing() < SectRecords.JOIN_REPUTATION) return 9;
                SectRecords.join(p, sect);
                return 10;
            }
            case LEARN -> {
                if (standing() < SectRecords.TEACH_REPUTATION) return 9;
                var result = Techniques.learn(p, sect.technique());
                if (result == Techniques.Result.ALREADY_LEARNED) return 11;
                return result == Techniques.Result.LEARNED ? 12 : 13;
            }
        }
        throw new IllegalStateException("Unknown sect action");
    }
}
