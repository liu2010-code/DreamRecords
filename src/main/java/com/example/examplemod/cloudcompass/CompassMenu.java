package com.example.examplemod.cloudcompass;

import static com.example.examplemod.DreamRecords.*;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.*;

public final class CompassMenu extends AbstractContainerMenu {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<CompassMenu>> TYPE =
            MENUS.register(
                    "cloud_compass",
                    () -> new MenuType<>(CompassMenu::new, FeatureFlags.DEFAULT_FLAGS));
    static final int SITE = 0,
            ENERGY = 1,
            UNLOCKS = 2,
            TARGET = 3,
            DIRECTION = 4,
            LOWER = 5,
            WIDTH = 6,
            STEP = 7,
            REMAIN = 8,
            LEAP_COST = 9,
            RECALL_COST = 10,
            SCAN_CD = 11,
            LEAP_CD = 12,
            RECALL_CD = 13,
            BUSY = 14,
            STATUS = 15,
            DIMENSION = 16,
            VISITED = 17,
            HEADING = 18,
            TARGET_X = 19,
            TARGET_Z = 20;
    static final String[] MESSAGES = {
        "",
        "searching",
        "located",
        "search_failed",
        "unscanned",
        "locked",
        "cooling",
        "loading",
        "unsafe",
        "poor",
        "walk",
        "stance",
        "cancelled",
        "dimension",
        "invalid"
    };
    final ContainerData fields = new SimpleContainerData(21);
    final Player owner;
    final Level openedIn;
    boolean loading;
    private long refreshAt;

    public CompassMenu(int id, Inventory inventory) {
        super(TYPE.get(), id);
        owner = inventory.player;
        openedIn = owner.level();
        // Vanilla menu property packets carry signed shorts. Split values for far-away recalls.
        addDataSlots(
                new ContainerData() {
                    public int getCount() {
                        return fields.getCount() * 2;
                    }

                    public int get(int i) {
                        return (fields.get(i / 2) >>> (16 * (i % 2))) & 65535;
                    }

                    public void set(int i, int value) {
                        int shift = 16 * (i % 2), keep = ~(65535 << shift);
                        fields.set(i / 2, (fields.get(i / 2) & keep) | ((value & 65535) << shift));
                    }
                });
        if (owner instanceof ServerPlayer p) refresh(p);
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level() == openedIn
                && player.isAlive()
                && player.isHolding(CLOUD_COMPASS.get());
    }

    @Override
    public ItemStack quickMoveStack(Player p, int slot) {
        return ItemStack.EMPTY;
    }

    void notice(String key) {
        fields.set(STATUS, Math.max(0, java.util.Arrays.asList(MESSAGES).indexOf(key)));
        owner.displayClientMessage(CloudCompassItem.text(key), true);
    }

    @Override
    public void broadcastChanges() {
        if (owner instanceof ServerPlayer p && p.level().getGameTime() >= refreshAt) {
            refresh(p);
            refreshAt = p.level().getGameTime() + 5;
        }
        super.broadcastChanges();
    }

    private void refresh(ServerPlayer p) {
        var level = p.serverLevel();
        boolean valid = level.dimension() == Level.OVERWORLD;
        fields.set(DIMENSION, valid ? 1 : 0);
        fields.set(ENERGY, CompassTravel.energy(p));
        if (!valid) return;
        var data = CompassData.get(level);
        var id = p.getUUID();
        var site = data.selected(id);
        fields.set(SITE, site.ordinal());
        int mask = 0;
        for (var entry : CompassSite.ALL)
            if (data.nearestAnchor(id, entry, p.blockPosition()) != null)
                mask |= 1 << entry.ordinal();
        fields.set(UNLOCKS, mask);
        var target = data.target(id, site);
        fields.set(TARGET, target == null ? 0 : 1);
        fields.set(VISITED, target != null && data.visited(id, site, target) ? 1 : 0);
        var leap = CompassTravel.plan(p, data, site, false);
        var recall = CompassTravel.plan(p, data, site, true);
        fields.set(LEAP_COST, leap == null ? 0 : leap.price());
        fields.set(RECALL_COST, recall == null ? 0 : recall.price());
        if (target != null) {
            fields.set(TARGET_X, target.getMiddleBlockX());
            fields.set(TARGET_Z, target.getMiddleBlockZ());
            double dx = target.getMiddleBlockX() - p.getX(),
                    dz = target.getMiddleBlockZ() - p.getZ(),
                    distance = Math.hypot(dx, dz);
            int width =
                    distance >= CompassConfig.FAR.get()
                            ? 1000
                            : distance >= CompassConfig.MID.get()
                                    ? 250
                                    : distance >= CompassConfig.NEAR.get() ? 50 : 10;
            int quantum = width == 1000 ? 45 : width == 250 ? 15 : width == 50 ? 5 : 2;
            int angle =
                    Math.floorMod(
                            (int) Math.round(Math.toDegrees(Math.atan2(dx, -dz)) / quantum)
                                    * quantum,
                            360);
            fields.set(HEADING, angle);
            fields.set(DIRECTION, CompassGuidance.sector(dx, dz));
            fields.set(LOWER, (int) (distance / width) * width);
            fields.set(WIDTH, width);
            fields.set(STEP, leap == null ? 0 : (int) Math.round(leap.length() / 10) * 10);
            fields.set(
                    REMAIN,
                    (int) (Math.max(0, distance - (leap == null ? 0 : leap.length())) / width)
                            * width);
        }
        long time = level.getGameTime();
        fields.set(SCAN_CD, data.seconds(id, "Scan", time));
        fields.set(LEAP_CD, data.seconds(id, "Leap", time));
        fields.set(RECALL_CD, data.seconds(id, "Recall", time));
        fields.set(BUSY, loading ? 2 : data.search.busy(p) ? 1 : 0);
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!(player instanceof ServerPlayer p)
                || owner != p
                || p.containerMenu != this
                || !stillValid(p)
                || loading
                || button < 0
                || button >= 4 * CompassSite.ALL.length) return false;
        if (p.level().dimension() != Level.OVERWORLD) {
            notice("dimension");
            return false;
        }
        var level = p.serverLevel();
        var id = p.getUUID();
        var data = CompassData.get(level);
        int action = button / CompassSite.ALL.length;
        var site = CompassSite.ALL[button % CompassSite.ALL.length];
        var person = data.person(id);
        long time = level.getGameTime();
        if (person.getLong("NextRequest") > time) return false;
        person.putLong("NextRequest", time + 3);
        data.setDirty();
        if (action == 0) {
            data.select(id, site);
            fields.set(STATUS, 0);
        } else if (site != data.selected(id)) return false;
        else if (action == 1) {
            if (data.search.busy(p)) {
                notice("searching");
                return false;
            }
            if (data.seconds(id, "Scan", time) > 0) {
                notice("cooling");
                return false;
            }
            data.cooldown(id, "Scan", time, CompassConfig.SCAN.get());
            if (data.search.begin(p, site)) {
                notice("searching");
                CompassEffects.rings(level, p.position(), 1);
            } else notice("search_failed");
        } else CompassTravel.request(this, p, site, action == 3);
        refresh(p);
        return true;
    }
}
