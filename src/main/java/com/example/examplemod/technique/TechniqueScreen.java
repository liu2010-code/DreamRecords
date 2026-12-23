package com.example.examplemod.technique;

import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.ui.DaoStyle;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public final class TechniqueScreen extends Screen {
    private final Screen parent;
    private static final int PAGE_SIZE = 5;
    private static final int PANEL_WIDTH = 306;
    private static final int PANEL_HEIGHT = 215;
    private static final int INK = 0xFFEDE9DA;
    private static final int MUTED = DaoStyle.MUTED;
    private enum Filter { ALL, LEARNED, FAVORITES }
    private Filter filter = Filter.ALL;
    private int page;
    private ResourceLocation selection;
    private List<Map.Entry<ResourceKey<Technique>, Technique>> entries = List.of();
    private TechniqueData shown;
    private Button favorite;
    private Button equip;
    private Button cast;
    private int x;
    private int y;

    TechniqueScreen() { this(null); }
    public TechniqueScreen(Screen parent) { super(Component.translatable("technique.catalog")); this.parent = parent; }
    @Override public void onClose() { minecraft.setScreen(parent); }

    @Override protected void init() {
        if (minecraft.player == null) return;
        x = (width - PANEL_WIDTH) / 2;
        y = (height - PANEL_HEIGHT) / 2;
        shown = Techniques.data(minecraft.player);
        entries = Techniques.catalog(minecraft.player).stream().filter(entry -> switch (filter) {
            case ALL -> true;
            case LEARNED -> shown.learned().containsKey(entry.getKey().location());
            case FAVORITES -> shown.favorites().contains(entry.getKey().location());
        }).toList();
        int last = Math.max(0, (entries.size() - 1) / PAGE_SIZE);
        page = Math.min(page, last);
        var visible = entries.subList(page * PAGE_SIZE, Math.min(entries.size(), (page + 1) * PAGE_SIZE));
        if (visible.stream().noneMatch(entry -> entry.getKey().location().equals(selection))) {
            selection = visible.isEmpty() ? null : visible.getFirst().getKey().location();
        }
        if (parent != null) addRenderableWidget(DaoStyle.button(Component.translatable("dao.back"), x + 184, y + 26, 114, 20, this::onClose));
        for (var mode : Filter.values()) {
            button("technique.filter." + mode.name().toLowerCase(java.util.Locale.ROOT),
                    x + 8 + mode.ordinal() * 58, y + 26, 55, () -> {
                        filter = mode;
                        page = 0;
                        rebuildWidgets();
                    }).setSelected(mode == filter);
        }
        int row = 0;
        for (var entry : visible) {
            var id = entry.getKey().location();
            var marker = shown.equipped().containsValue(id) ? "◆ " : shown.favorites().contains(id) ? "★ " : "";
            var label = Component.literal(marker).append(Technique.name(id));
            var rowButton = addRenderableWidget(DaoStyle.button(label, x + 8, y + 51 + row++ * 22, 104, 20, () -> {
                selection = id;
                rebuildWidgets();
            }));
            rowButton.setSelected(id.equals(selection));
            rowButton.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Technique.name(id)));
        }
        button("<", x + 8, y + 163, 23, () -> { page--; rebuildWidgets(); }).active = page > 0;
        button(">", x + 89, y + 163, 23, () -> { page++; rebuildWidgets(); }).active = page < last;
        boolean equipped = selection != null && shown.equipped().containsValue(selection);
        favorite = button(selection != null && shown.favorites().contains(selection) ? "technique.unfavorite" : "technique.favorite",
                x + 119, y + 186, 57, () -> send("favorite"));
        equip = button(equipped ? "technique.unequip" : "technique.equip",
                x + 180, y + 186, 57, () -> send(equipped ? "unequip" : "equip"));
        cast = button("technique.cast", x + 241, y + 186, 57, () -> {
            send("cast");
            minecraft.setScreen(null);
        });
        var selected = selection == null ? null : Techniques.find(minecraft.player, selection);
        if (selected != null && selected.effect() == Technique.Behavior.BOLT)
            cast.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("technique.bolt_hint")));
        refreshButtons();
    }

    private DaoStyle.SealButton button(String label, int left, int top, int w, Runnable action) {
        var message = label.startsWith("technique.") ? Component.translatable(label) : Component.literal(label);
        return addRenderableWidget(DaoStyle.button(message, left, top, w, 20, action));
    }

    private void send(String action) {
        if (minecraft.player != null && selection != null) minecraft.player.connection.sendCommand("technique " + action + " " + selection);
    }

    private void refreshButtons() {
        var technique = selection == null ? null : Techniques.find(minecraft.player, selection);
        favorite.active = technique != null;
        boolean equipped = selection != null && shown.equipped().containsValue(selection);
        equip.active = equipped || technique != null && shown.learned().containsKey(selection) && Techniques.meets(minecraft.player, technique);
        cast.active = technique != null && selection.equals(shown.equipped().get(technique.category()))
                && Techniques.meets(minecraft.player, technique) && remaining() == 0
                && Cultivation.get(minecraft.player).qi() >= Techniques.stats(minecraft.player, selection, technique).qi();
    }

    private long remaining() {
        return shown.remaining(selection, minecraft.level.getGameTime());
    }

    @Override public void tick() {
        if (minecraft.player == null || minecraft.level == null) {
            onClose();
            return;
        }
        if (shown != Techniques.data(minecraft.player)) rebuildWidgets();
        else refreshButtons();
    }

    @Override public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        DaoStyle.panel(g, x, y, PANEL_WIDTH, PANEL_HEIGHT);
        DaoStyle.seal(g, x + PANEL_WIDTH - 25, y + 5, 2, 18);
        g.fill(x + 116, y + 49, x + 117, y + 180, DaoStyle.RULE);
        g.drawString(font, title, x + 9, y + 9, DaoStyle.GOLD);
        g.drawCenteredString(font, (page + 1) + "/" + Math.max(1, (entries.size() + PAGE_SIZE - 1) / PAGE_SIZE), x + 60, y + 169, MUTED);
        if (minecraft.player != null && selection != null) {
            var technique = Techniques.find(minecraft.player, selection);
            if (technique != null) renderDetails(g, technique);
        } else {
            g.drawString(font, Component.translatable("technique.empty"), x + 125, y + 55, MUTED);
        }
    }

    private void renderDetails(GuiGraphics g, Technique technique) {
        int left = x + 125;
        var stats = Techniques.stats(minecraft.player, selection, technique);
        g.blit(technique.icon(), left, y + 52, 0, 0, 24, 24, 24, 24);
        g.drawString(font, font.plainSubstrByWidth(Technique.name(selection).getString(), 145), left + 29, y + 53, INK);
        g.drawString(font, technique.category().label().copy().append(" · ").append(technique.quality().label()), left + 29, y + 66,
                MUTED);
        g.drawString(font, Component.translatable("technique.requirement", technique.rank().name()), left, y + 82,
                Techniques.meets(minecraft.player, technique) ? MUTED : 0xFFFFA88B);
        g.drawString(font, Component.translatable("technique.mastery", shown.learned().getOrDefault(selection, 0),
                TechniqueData.MAX_MASTERY), left, y + 95, MUTED);
        g.drawString(font, Component.translatable("technique.cost", stats.qi(), Cultivation.get(minecraft.player).qi(),
                (technique.cooldown() + 19) / 20), left, y + 108, MUTED);
        var status = !shown.learned().containsKey(selection) ? Component.translatable("technique.unlearned")
                : remaining() > 0 ? Component.translatable("technique.remaining", (remaining() + 19) / 20)
                : Component.translatable(shown.equipped().containsValue(selection) ? "technique.equipped" : "technique.learned");
        g.drawString(font, status, left, y + 121, INK);
        int lineY = y + 134;
        for (var line : font.split(Technique.description(selection), 169)) {
            if (lineY > y + 155) break;
            g.drawString(font, line, left, lineY, MUTED);
            lineY += 10;
        }
        if (!technique.links().isEmpty()) {
            var link = technique.links().getFirst();
            boolean active = Techniques.linked(minecraft.player, selection, link);
            var label = Component.translatable(active ? "technique.link_ready" : "technique.link_need",
                    Technique.name(link.with()), link.qiDiscount(), link.powerBonus());
            g.drawString(font, font.plainSubstrByWidth(label.getString(), 169), left, y + 169, active ? DaoStyle.JADE : MUTED);
        }
    }

    @Override public boolean isPauseScreen() { return false; }
}
