package com.example.examplemod.relic;

import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.ui.DaoStyle;
import com.example.examplemod.cultivation.Rank;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class RelicScreen extends Screen {
    private final Screen parent;
    private static final int WIDTH = 314, HEIGHT = 218, ROWS = 6;
    private int left, top, page, filter;
    private ResourceLocation selected;
    private RelicState shown;
    private Rank shownRank;
    private Button cast, bind, train;
    private int availableStones;
    private static final String[] FILTERS = {"all", "owned", "starred"};

    RelicScreen() { this(null); }
    public RelicScreen(Screen parent) { super(tr("catalog")); this.parent = parent; }
    @Override public void onClose() { minecraft.setScreen(parent); }
    private static Component tr(String key, Object... args) { return Component.translatable("relic." + key, args); }
    @Override public boolean isPauseScreen() { return false; }

    @Override protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        shown = Relics.data(minecraft.player);
        shownRank = Cultivation.get(minecraft.player).rank();
        var entries = Relics.catalog(minecraft.player).stream().filter(id -> switch (filter) {
            case 1 -> shown.collection().containsKey(id);
            case 2 -> shown.favorites().contains(id);
            default -> true;
        }).toList();
        int pages = Math.max(1, (entries.size() + ROWS - 1) / ROWS);
        page = Math.clamp(page, 0, pages - 1);
        List<ResourceLocation> visible = entries.subList(page * ROWS, Math.min(entries.size(), (page + 1) * ROWS));
        if (selected == null || !visible.contains(selected)) selected = visible.isEmpty() ? null : visible.getFirst();
        button(tr(FILTERS[filter]), 8, 24, 98, () -> { filter = (filter + 1) % FILTERS.length; page = 0; rebuildWidgets(); });
        for (int i = 0; i < visible.size(); i++) {
            var id = visible.get(i);
            var label = Component.literal(shown.equipped().filter(id::equals).isPresent() ? "◆ " : shown.favorites().contains(id) ? "★ " : "");
            var row = button(label.append(Relic.name(id)), 8, 47 + i * 21, 98, () -> { selected = id; rebuildWidgets(); });
            row.setSelected(id.equals(selected));
            row.setTooltip(Tooltip.create(Relic.name(id)));
        }
        button(Component.literal("<"), 8, 176, 25, () -> { page--; rebuildWidgets(); }).active = page > 0;
        button(Component.literal(">"), 81, 176, 25, () -> { page++; rebuildWidgets(); }).active = page + 1 < pages;
        if (parent != null) button(Component.translatable("dao.back"), 8, 196, 98, this::onClose);
        cast = bind = null;
        if (selected == null) return;
        var r = Relics.find(minecraft.player, selected);
        var bond = shown.collection().get(selected);
        boolean owned = bond != null && Relics.meets(minecraft.player, r, bond);
        boolean equipped = shown.equipped().filter(selected::equals).isPresent();
        action(shown.favorites().contains(selected) ? "unfavorite" : "favorite", "favorite", 116, 169);
        if (bond == null) {
            bind = action("bind", "bind", 181, 169);
            bind.setTooltip(Tooltip.create(tr("bind_inventory_hint")));
        } else {
            action(equipped ? "unequip" : "equip", equipped ? "unequip" : "equip", 181, 169).active =
                    equipped || owned && bond.wear() < r.capacity(bond);
        }
        cast = action("cast", "cast", 246, 169);
        train = action("train", "train", 116, 192);
        train.active = owned && bond.level() < RelicState.Bond.MAX_LEVEL;
        availableStones = -1;
        var advance = action("advance", "advance", 181, 192);
        var preview = bond == null ? RelicState.Bond.NEW : bond;
        advance.active = owned && bond.level() == RelicState.Bond.MAX_LEVEL && r.stage(bond) < 6
                && Relics.meets(minecraft.player, r, bond.advance());
        advance.setTooltip(Tooltip.create(tr("advance_hint", r.stage(preview) + 2)));
        var repair = action("repair", "repair", 246, 192);
        repair.active = owned && bond.wear() > 0;
        repair.setTooltip(Tooltip.create(tr("repair_hint")));
        refreshCast();
    }

    private DaoStyle.SealButton button(Component label, int x, int y, int w, Runnable run) {
        return addRenderableWidget(DaoStyle.button(label, left + x, top + y, w, 19, run));
    }
    private Button action(String label, String command, int x, int y) {
        return button(tr(label), x, y, 61, () -> {
            String operation = hasShiftDown() ? switch (command) {
                case "train" -> "refine";
                case "advance" -> "inscribe";
                default -> command;
            } : command;
            minecraft.player.connection.sendCommand("relic " + operation + " " + selected);
            if (command.equals("cast")) minecraft.setScreen(null);
        });
    }
    private void refreshCast() {
        if (cast == null) return;
        int stones = Relics.rawStones(minecraft.player);
        if (stones != availableStones) {
            availableStones = stones;
            train.setTooltip(Tooltip.create(tr("train_stock", stones, Math.max(0, 1 - stones))
                    .copy().append("\n").append(tr("train_hint"))));
        }
        var bond = shown.collection().get(selected);
        var r = Relics.find(minecraft.player, selected);
        if (bind != null) bind.active = !minecraft.player.isSpectator() && Relics.meets(minecraft.player, r, RelicState.Bond.NEW)
                && !RelicVessel.findCarried(minecraft.player, selected).isEmpty();
        cast.active = bond != null && Relics.meets(minecraft.player, r, bond) && shown.equipped().filter(selected::equals).isPresent()
                && bond.wear() < r.capacity(bond) && bond.readyAt() <= minecraft.level.getGameTime()
                && Cultivation.get(minecraft.player).qi() >= Relics.stats(minecraft.player, r, bond).qi();
    }

    @Override public void tick() {
        if (minecraft.player == null || minecraft.level == null) { onClose(); return; }
        if (shown != Relics.data(minecraft.player) || !shownRank.equals(Cultivation.get(minecraft.player).rank())) rebuildWidgets();
        else refreshCast();
    }
    private void line(GuiGraphics g, Component value, int x, int y, int limit, int color) {
        float scale = Math.min(1F, (float) limit / Math.max(1, font.width(value)));
        g.pose().pushPose();
        g.pose().translate(left + x, top + y, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, value, 0, 0, color);
        g.pose().popPose();
    }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        super.renderBackground(g, mx, my, delta);
        int ink = 0xFFF8E8C9, muted = DaoStyle.MUTED, gold = DaoStyle.GOLD;
        DaoStyle.panel(g, left, top, WIDTH, HEIGHT);
        g.fill(left + 111, top + 8, left + 112, top + 209, DaoStyle.RULE);
        line(g, title, 9, 9, 98, gold);
        g.drawCenteredString(font, String.valueOf(page + 1), left + 57, top + 181, muted);
        if (selected == null) { line(g, tr("empty"), 119, 30, 184, muted); return; }
        var r = Relics.find(minecraft.player, selected);
        var bond = shown.collection().getOrDefault(selected, RelicState.Bond.NEW);
        var stats = Relics.stats(minecraft.player, r, bond);
        g.blit(r.icon(), left + 118, top + 8, 0, 0, 32, 32, 32, 32);
        line(g, Relic.name(selected), 156, 10, 150, ink);
        line(g, tr("classification", tr("stage." + r.stage(bond)), r.category().label(), r.quality().label()), 156, 24, 150,
                muted);
        var required = bond.promotions() == 0 ? r.rank() : new Rank(Rank.Realm.values()[r.stage(bond)], Rank.Phase.EARLY);
        line(g, tr("required", required.name()), 118, 45, 188, Relics.meets(minecraft.player, r, bond) ? muted : 0xFFFF9988);
        line(g, tr("progress", bond.level(), bond.growth(), bond.threshold(), Math.max(0, r.capacity(bond) - bond.wear()), r.capacity(bond)), 118, 58, 188, muted);
        line(g, tr("attribute", r.passive().label(), String.format(Locale.ROOT, "%.3f", r.passiveBonus(bond)).replaceAll("0+$", "").replaceAll("\\.$", "")), 118, 71, 188, muted);
        line(g, tr("cost", stats.qi(), (r.cooldown() + 19) / 20, Math.max(0, bond.readyAt() - minecraft.level.getGameTime() + 19) / 20), 118, 84, 188, muted);
        line(g, r.skill().label(), 118, 99, 188, gold);
        int y = 112;
        for (var row : font.split(tr("effect." + r.skill().getSerializedName(), stats.power()), 186)) {
            if (y > 124) break;
            g.drawString(font, row, left + 118, top + y, ink);
            y += 10;
        }
        if (!r.links().isEmpty()) {
            var link = r.links().getFirst();
            line(g, tr("link", Component.translatable(link.with().toLanguageKey("technique")), link.qiDiscount(), link.powerBonus()), 118, 138, 188, muted);
        }
        line(g, tr(shown.equipped().filter(selected::equals).isPresent() ? "attuned" :
                shown.collection().containsKey(selected) ? "owned" : "unbound"), 118, 152, 188, gold);
    }
}
