package com.example.examplemod.ui;

import static com.example.examplemod.DreamRecords.RAW_LING_STONE_ITEM;
import static com.example.examplemod.ui.DaoStyle.*;
import com.example.examplemod.cultivation.*;
import com.example.examplemod.heritage.DaoJournal;
import com.example.examplemod.heritage.Landmark;
import com.example.examplemod.relic.RelicScreen;
import com.example.examplemod.storage.RingItem;
import com.example.examplemod.technique.TechniqueScreen;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;

public final class DaoScreen extends Screen {
    private enum Page { REALM, QI, TECHNIQUES, TRIAL, RINGS, RELICS, JOURNAL }
    private final static int W = 312, H = 212, CONTENT = 104, SPACE = W - CONTENT - 9;
    private Page page = Page.REALM;
    private int left, top, index, journalTab;
    private Button action, next, previous;
    private final Button[] abilities = new Button[CultivationAbility.values().length];
    private List<Integer> rings = List.of();

    public DaoScreen() { super(tr("title")); }
    private static Component tr(String key, Object... values) { return Component.translatable("dao." + key, values); }
    private static Component pageName(Page p) { return tr("page." + p.name().toLowerCase(java.util.Locale.ROOT)); }
    @Override public boolean isPauseScreen() { return false; }

    @Override protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        action = next = previous = null;
        for (Page p : Page.values()) {
            var tab = addRenderableWidget(DaoStyle.tab(pageName(p), left + 5, top + 40 + p.ordinal() * 24,
                    89, () -> select(p)));
            tab.setSelected(p == page);
        }
        if (page == Page.REALM) commandButton(tr("prepare"), () -> select(Page.TRIAL));
        if (page == Page.QI) {
            for (var ability : CultivationAbility.values()) {
                int slot = ability.ordinal();
                var label = tr("invoke", ability.nameComponent(), ability.cost());
                abilities[slot] = button(label, CONTENT + slot * 99, 183, 96, () -> {
                    minecraft.player.connection.sendCommand("cultivation use " + ability.name().toLowerCase(java.util.Locale.ROOT));
                    onClose();
                });
            }
        }
        if (page == Page.TRIAL) commandButton(tr("begin"), () -> {
            minecraft.player.connection.sendCommand("cultivation breakthrough");
            onClose();
        });
        if (page == Page.RINGS) {
            rings = carriedRings();
            pager();
            commandButton(tr("open_ring"), () -> {
                if (!rings.isEmpty()) minecraft.player.connection.sendCommand("cultivation ring " + rings.get(index));
            });
        }
        if (page == Page.JOURNAL) {
            for (int i = 0; i < 3; i++) {
                int tab = i;
                button(tr("journal." + i), CONTENT + i * 65, 41, 62, () -> {
                    journalTab = tab; index = 0; rebuildWidgets();
                }).setSelected(journalTab == i);
            }
            pager();
            if (journalTab == 2 && index < 4) commandButton(tr("enroll"), () ->
                    minecraft.player.connection.sendCommand("cultivation school " + DaoJournal.SCHOOLS.get(index)));
            if (journalTab != 2) button(Component.literal("梦墟问道 · 任务簿"), CONTENT, 183, SPACE, () -> {
                onClose();
                minecraft.player.connection.sendCommand("mengxu");
            });
        }
        refresh();
    }

    private void select(Page target) {
        if (target == Page.TECHNIQUES) minecraft.setScreen(new TechniqueScreen(this));
        else if (target == Page.RELICS) minecraft.setScreen(new RelicScreen(this));
        else { page = target; index = 0; rebuildWidgets(); }
    }
    private SealButton button(Component label, int x, int y, int w, Runnable press) {
        return addRenderableWidget(DaoStyle.button(label, left + x, top + y, w, 19, press));
    }
    private void commandButton(Component label, Runnable press) { action = button(label, CONTENT, 183, SPACE, press); }
    private int pages() {
        return page == Page.RINGS ? rings.size() : journalTab == 2 ? DaoJournal.SCHOOLS.size() : Landmark.values().length;
    }
    private void pager() {
        index = Math.clamp(index, 0, Math.max(0, pages() - 1));
        previous = button(Component.literal("‹"), CONTENT, 159, 26, () -> { index--; rebuildWidgets(); });
        next = button(Component.literal("›"), W - 35, 159, 26, () -> { index++; rebuildWidgets(); });
    }
    private List<Integer> carriedRings() {
        var found = new ArrayList<Integer>();
        var inventory = minecraft.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if ((i < 36 || i == 40) && inventory.getItem(i).getItem() instanceof RingItem) found.add(i);
        }
        return found;
    }
    private static boolean altar(Player p) {
        return p.onGround() && p.level().getBlockState(p.blockPosition().below()).is(Blocks.CHISELED_STONE_BRICKS);
    }
    private void refresh() {
        var p = minecraft.player;
        var data = Cultivation.get(p);
        if (previous != null) { previous.active = index > 0; next.active = index + 1 < pages(); }
        if (page == Page.QI) {
            for (var ability : CultivationAbility.values()) abilities[ability.ordinal()].active =
                    !p.isSpectator() && ability.unlocked(data.rank()) && data.qi() >= ability.cost();
        }
        if (action == null) return;
        action.active = switch (page) {
            case TRIAL -> Cultivation.inDream(p) && BreakthroughRitual.remaining(p) == 0 && !p.isSpectator() && p.isAlive() && !p.isPassenger() && !data.rank().isLast() && altar(p)
                    && data.experience() >= data.stats().breakthroughXp() && data.qi() >= data.stats().breakthroughQi()
                    && p.getMainHandItem().is(RAW_LING_STONE_ITEM.get())
                    && p.getMainHandItem().getCount() >= BreakthroughRitual.materials(data.rank());
            case RINGS -> !rings.isEmpty() && !p.isSpectator();
            case JOURNAL -> !p.isSpectator() && !DaoJournal.school(p).equals(DaoJournal.SCHOOLS.get(index));
            default -> !data.rank().isLast();
        };
    }
    @Override public void tick() {
        if (minecraft.player == null || minecraft.level == null) { onClose(); return; }
        if (page == Page.RINGS && !rings.equals(carriedRings())) rebuildWidgets();
        refresh();
    }
    private void line(GuiGraphics g, Component text, int y, int color) {
        fit(g, font, text, left + CONTENT, top + y, SPACE, color);
    }
    private void paragraph(GuiGraphics g, Component text, int y, int bottom) {
        var lines = font.split(text, SPACE);
        int room = bottom - y;
        float scale = Math.min(1f, (float)room / Math.max(10, lines.size() * 10));
        g.pose().pushPose();
        g.pose().translate(left + CONTENT, top + y, 0);
        g.pose().scale(scale, scale, 1);
        int row = 0;
        for (var wrapped : lines) { g.drawString(font, wrapped, 0, row, MUTED, false); row += 10; }
        g.pose().popPose();
    }
    private void meter(GuiGraphics g, Component label, int y, long value, long max, int color) {
        line(g, label, y, INK);
        int x = left + CONTENT, barY = top + y + 13;
        int end = (int)(SPACE * Math.clamp((double)value / Math.max(1, max), 0, 1));
        DaoStyle.meter(g, x, barY, SPACE, end, color);
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        super.renderBackground(g, mx, my, delta);
        DaoStyle.panel(g, left, top, W, H);
        g.fill(left + 97, top + 7, left + 98, top + H - 7, RULE);
        seal(g, left + 9, top + 7, 7, 23);
        fit(g, font, title, left + 36, top + 15, 56, GOLD);
        line(g, pageName(page), 15, GOLD);
        var p = minecraft.player;
        var data = Cultivation.get(p);
        var s = data.stats();
        var rank = data.rank();
        if (page != Page.JOURNAL) {
            DaoStyle.vista(g, left + CONTENT, top + 34, SPACE, 49);
            if (page != Page.RINGS) {
                var caption = page == Page.TRIAL
                        ? (rank.isLast() ? tr("last") : tr("next", Rank.ORDER.get(rank.index() + 1).name()))
                        : rank.name();
                fit(g, font, caption, left + CONTENT + 7, top + 66, SPACE - 14, INK);
            }
        }
        switch (page) {
            case REALM -> {
                if (rank.isLast()) line(g, tr("summit", data.experience()), 94, GOLD);
                else meter(g, tr("xp", data.experience(), s.breakthroughXp()), 94, data.experience(), s.breakthroughXp(), GOLD);
                line(g, Cultivation.inDream(p) ? tr("practice", s.practicePerSecond()) : tr("dream_only"), 124, JADE);
                line(g, tr("bonuses", Math.round(s.bonusHealth()*10)/10.0, Math.round(s.bonusDamage()*10)/10.0,
                        Math.round(com.example.examplemod.cultivation.RealmPower.armor(rank)*10)/10.0), 143, MUTED);
                if (!rank.isLast()) line(g, tr("next", Rank.ORDER.get(rank.index() + 1).name()), 163, INK);
            }
            case QI -> {
                meter(g, tr("qi", data.qi(), s.maxQi()), 94, data.qi(), s.maxQi(), JADE);
                line(g, tr("regen", s.regenPerSecond()), 123, MUTED);
                int y = 144;
                for (var ability : CultivationAbility.values()) {
                    line(g, tr("unlock", ability.nameComponent(), ability.unlockRank().name()), y, INK);
                    y += 15;
                }
            }
            case TRIAL -> {
                if (rank.isLast()) break;
                line(g, tr("xp", data.experience(), s.breakthroughXp()), 90, data.experience() >= s.breakthroughXp() ? JADE : GOLD);
                line(g, tr("qi", data.qi(), s.breakthroughQi()), 103, data.qi() >= s.breakthroughQi() ? JADE : GOLD);
                int held = p.getMainHandItem().is(RAW_LING_STONE_ITEM.get()) ? p.getMainHandItem().getCount() : 0;
                int needed = BreakthroughRitual.materials(rank);
                line(g, tr("stones", held, needed), 116, held >= needed ? JADE : GOLD);
                line(g, tr(altar(p) ? "altar_ok" : "altar_need"), 130, altar(p) ? JADE : GOLD);
                paragraph(g, tr("posture"), 146, 178);
            }
            case RINGS -> {
                if (rings.isEmpty()) { line(g, tr("no_ring"), 94, INK); paragraph(g, tr("ring_hint"), 113, 152); }
                else {
                    var stack = p.getInventory().getItem(rings.get(index));
                    g.renderItem(stack, left + CONTENT + 4, top + 60);
                    fit(g, font, stack.getHoverName(), left + CONTENT + 24, top + 65, SPACE - 25, INK);
                    line(g, tr("location", rings.get(index) == 40 ? tr("offhand") : tr("slot", rings.get(index) + 1)), 96, JADE);
                    paragraph(g, tr("storage_hint"), 115, 151);
                }
            }
            case JOURNAL -> drawJournal(g, p);
            default -> {}
        }
        if (previous != null && pages() > 0) g.drawCenteredString(font, (index + 1) + " / " + pages(),
                left + CONTENT + SPACE / 2, top + 165, MUTED);
    }
    private void drawJournal(GuiGraphics g, Player p) {
        if (journalTab == 2) {
            String id = DaoJournal.SCHOOLS.get(index), school = DaoJournal.school(p);
            line(g, tr("school." + id), 71, GOLD);
            line(g, tr("affiliation", tr("school." + (school.isEmpty() ? "none" : school))), 88, JADE);
            paragraph(g, tr("school." + id + ".text"), 108, 154);
            return;
        }
        Landmark site = Landmark.values()[index];
        line(g, Component.translatable(site.site().nameKey()), 72, GOLD);
        boolean heard = DaoJournal.has(p, site, DaoJournal.Entry.HISTORY);
        if (journalTab == 1) {
            line(g, tr(heard ? "heard" : "unheard"), 90, JADE);
            paragraph(g, heard ? Component.translatable("heritage." + site.site().path + ".history") : tr("listen"), 110, 154);
            return;
        }
        int stage = DaoJournal.has(p, site, DaoJournal.Entry.REWARDED) ? 2 : DaoJournal.has(p, site, DaoJournal.Entry.ACCEPTED) ? 1 : 0;
        line(g, Component.translatable("heritage.quest." + stage), 89, JADE);
        paragraph(g, Component.translatable("heritage." + site.site().path + ".task"), 104, 137);
        line(g, tr("steps", tr(DaoJournal.has(p, site, DaoJournal.Entry.EXPLORED) ? "yes" : "no"),
                tr(DaoJournal.has(p, site, DaoJournal.Entry.HIDDEN) ? "yes" : "no")), 143, MUTED);
    }
}
