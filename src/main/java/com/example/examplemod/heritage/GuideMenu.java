package com.example.examplemod.heritage;

import static com.example.examplemod.DreamRecords.*;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.*;

/** Vanilla menu properties synchronize the role, dialogue and personal quest to the client. */
public final class GuideMenu extends AbstractContainerMenu {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<GuideMenu>> TYPE =
            MENUS.register(
                    "guide_dialogue",
                    () -> new MenuType<>(GuideMenu::new, FeatureFlags.DEFAULT_FLAGS));
    private final SiteGuide guide;
    private final Player owner;
    private final ContainerData state = new SimpleContainerData(4);

    public GuideMenu(int id, Inventory inv) {
        this(id, inv, null);
    }

    public GuideMenu(int id, Inventory inv, SiteGuide guide) {
        super(TYPE.get(), id);
        this.guide = guide;
        this.owner = inv.player;
        if (guide != null) {
            state.set(0, guide.site.ordinal());
            state.set(
                    1,
                    Journal.has(owner, guide.site, "met")
                                    && Journal.has(owner, guide.site, "explored")
                            ? 1
                            : 0);
            Journal.mark(owner, guide.site, "met");
            refresh();
        }
        addDataSlots(state);
    }

    private void refresh() {
        state.set(
                2,
                Journal.has(owner, guide.site, "rewarded")
                        ? 2
                        : Journal.has(owner, guide.site, "accepted") ? 1 : 0);
    }

    Landmark site() {
        return Landmark.values()[state.get(0)];
    }

    int quest() {
        return state.get(2);
    }

    Component dialogue() {
        String page =
                switch (state.get(1)) {
                    case 1 -> "return";
                    case 2 -> "history";
                    case 3 -> "hint";
                    case 4 -> "task";
                    case 5 -> "trade";
                    default -> "intro";
                };
        return Component.translatable("heritage." + site().site().path + "." + page);
    }

    Component notice() {
        return Component.translatable("heritage.status." + state.get(3));
    }

    @Override
    public boolean stillValid(Player p) {
        return p == owner
                && p.isAlive()
                && !p.isSpectator()
                && (guide == null
                        ? p.level().isClientSide
                        : guide.isAlive()
                                && guide.level() == p.level()
                                && guide.distanceToSqr(p) <= 36
                                && guide.hasLineOfSight(p));
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean clickMenuButton(Player p, int action) {
        if (!(p instanceof ServerPlayer)
                || p.containerMenu != this
                || !stillValid(p)
                || action < 0
                || action > 6) return false;
        if (action == 6) {
            var player = (ServerPlayer) p;
            player.closeContainer();
            com.example.examplemod.quest.StoryJournal.anchor(player, guide.site);
            return true;
        }
        var site = guide.site;
        state.set(3, 0);
        if (action < 4) {
            state.set(1, action + 2);
            if (action == 0) Journal.mark(p, site, "history");
        }
        else if (action == 4 && state.get(1) == 4) {
            if (!Journal.has(p, site, "accepted")) {
                Journal.mark(p, site, "accepted");
                state.set(3, 1);
            } else if (!Journal.has(p, site, "rewarded")) {
                Item supply =
                        switch (site) {
                            case CAOAN -> Items.BOOK;
                            case QINGJING -> Items.BLUE_DYE;
                            default -> Items.AIR;
                        };
                int count = site == Landmark.CAOAN ? 2 : site == Landmark.QINGJING ? 4 : 0;
                if (!Journal.has(p, site, "hidden") || !Journal.has(p, site, "explored"))
                    state.set(3, 2);
                else if (exchange(
                        p, supply, count, questReward(site), site == Landmark.GUANDI ? 3 : 1)) {
                    Journal.mark(p, site, "rewarded");
                    state.set(3, 3);
                    p.displayClientMessage(
                            Component.translatable(
                                    "heritage.reward",
                                    new ItemStack(questReward(site)).getHoverName(),
                                    site == Landmark.GUANDI ? 3 : 1),
                            false);
                }
            }
        } else if (action == 5 && state.get(1) == 5) {
            Item pay =
                    switch (site) {
                        case GUANDI -> Items.IRON_INGOT;
                        case KAIYUAN -> Items.AMETHYST_SHARD;
                        case QINGJING -> Items.EMERALD;
                        case CAOAN -> Items.PAPER;
                    };
            int cost =
                    switch (site) {
                        case GUANDI -> 8;
                        case KAIYUAN -> 12;
                        case QINGJING -> 6;
                        case CAOAN -> 24;
                    };
            Item result =
                    switch (site) {
                        case GUANDI -> Items.EXPERIENCE_BOTTLE;
                        case KAIYUAN -> PRAYER_BEAD_ESSENCE.get();
                        case QINGJING -> SPATIAL_SPIRIT_STONE.get();
                        case CAOAN -> Items.AMETHYST_SHARD;
                    };
            if (exchange(
                    p,
                    pay,
                    cost,
                    result,
                    site == Landmark.GUANDI || site == Landmark.CAOAN ? 3 : 1)) state.set(3, 4);
        } else return false;
        refresh();
        broadcastChanges();
        return true;
    }

    boolean taskPage() {
        return state.get(1) == 4;
    }

    boolean tradePage() {
        return state.get(1) == 5;
    }

    private static Item questReward(Landmark s) {
        return switch (s) {
            case GUANDI -> Items.DIAMOND;
            case KAIYUAN -> PRAYER_BEAD_ESSENCE.get();
            case QINGJING -> HIJAB_ESSENCE.get();
            case CAOAN -> TORCH_ESSENCE.get();
        };
    }

    private boolean exchange(Player p, Item pay, int count, Item result, int quantity) {
        var inventory = p.getInventory();
        int available = 0;
        for (var stack : inventory.items) if (stack.is(pay)) available += stack.getCount();
        if (available < count) {
            state.set(3, 5);
            return false;
        }
        var reward = new ItemStack(result, quantity);
        int room = 0;
        for (var stack : inventory.items) {
            if (stack.isEmpty()) room += reward.getMaxStackSize();
            else if (ItemStack.isSameItemSameComponents(stack, reward))
                room += stack.getMaxStackSize() - stack.getCount();
        }
        if (room < quantity) {
            state.set(3, 6);
            return false;
        }
        for (var stack : inventory.items) {
            if (count == 0) break;
            if (stack.is(pay)) {
                int take = Math.min(stack.getCount(), count);
                stack.shrink(take);
                count -= take;
            }
        }
        inventory.add(reward);
        inventory.setChanged();
        return true;
    }
}
