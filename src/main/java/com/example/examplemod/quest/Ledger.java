package com.example.examplemod.quest;

import com.example.examplemod.heritage.Journal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import java.util.List;

final class Ledger {
    final CompoundTag tag;
    Ledger(CompoundTag tag) { this.tag = tag; }

    static Ledger of(Player player) {
        var pages = Journal.pages(player);
        if (!pages.contains("DreamVoyage")) pages.put("DreamVoyage", new CompoundTag());
        return new Ledger(pages.getCompound("DreamVoyage"));
    }

    Place objective(Story.Quest quest, Story.Step step) {
        if (quest.id().equals("M01")) {
            for (Place site : Place.values()) {
                if (site.anchor != null && site.anchor.name().equals(tag.getString("firstAnchor"))) return site;
            }
        }
        return step.place();
    }

    boolean done(String id) { return "done".equals(tag.getString(id)); }
    List<String> missing(Story.Quest q) { return q.needs().stream().filter(id -> !done(id)).toList(); }
    Story.Step current(Story.Quest q) {
        if (!missing(q).isEmpty() || done(q.id())) return null;
        String key = tag.getString(q.id());
        if (key.isEmpty()) return q.steps().getFirst();
        return q.steps().stream().filter(s -> s.id().equals(key)).findFirst().orElse(null);
    }
    Story.Quest main() {
        return Story.ALL.values().stream().filter(q -> q.id().startsWith("M") && !done(q.id())).findFirst().orElse(null);
    }
    void advance(Story.Quest q, Story.Step step) {
        int next = q.steps().indexOf(step) + 1;
        tag.putString(q.id(), next == q.steps().size() ? "done" : q.steps().get(next).id());
    }
    String choice(String q, String step) { return tag.getString(q + "." + step); }
    void choose(String q, String step, String answer) { tag.putString(q + "." + step, answer); }
}

