package com.example.examplemod.quest;

import com.example.examplemod.sect.Sect;
import com.example.examplemod.technique.Techniques;
import com.example.examplemod.mineral.DreamMinerals;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

final class StoryActions {
    static boolean act(ServerPlayer p, String id, String node, String answer) {
        return act(p,id,node,answer,null);
    }

    static boolean finishTrial(ServerPlayer p, Story.Quest quest, Story.Step step, String answer, SceneTrial trial) {
        return act(p,quest.id(),step.id(),answer,trial);
    }

    private static boolean act(ServerPlayer p, String id, String node, String answer, SceneTrial completed) {
        if ("M01".equals(id) && !StoryJournal.requireCompass(p)) return false;
        var q = Story.ALL.get(id);
        var book = Ledger.of(p);
        if (q == null || !p.isAlive() || p.isSpectator()) return false;
        var step = book.current(q);
        if (step == null || !step.id().equals(node)) return StoryJournal.tell(p,"这页已翻过，或它的前置尚未完成。");
        var objective = book.objective(q,step);
        if (!objective.near(p)) return StoryJournal.tell(p,"请先抵达" + objective.directions() + "。");
        // A single journal action opens the whole wave. Correct testimony is supplied only by the final menu action.
        if (id.equals("M14") && answer.equals("observe")) answer=step.replies().stream()
                .filter(r -> r.retry().isEmpty()).findFirst().orElseThrow().id();
        String expected = book.choice("M15","plan");
        if (id.equals("M15") && node.equals("sign") && answer.startsWith("confirm_")) {
            if (!answer.equals("confirm_" + expected)) return false;
            answer = "confirm";
        } else if (id.equals("M15") && answer.equals("confirm")) return false;
        String selected = answer;
        var reply = step.replies().stream().filter(r -> r.id().equals(selected)).findFirst().orElse(null);
        if (reply == null) return false;
        if (!reply.retry().isEmpty()) return StoryJournal.tell(p,reply.retry());
        if (id.equals("M05") && node.equals("master") && selected.startsWith("try_"))
            return TrialMenu.open(p,SceneTrial.forSchool(selected.substring(4)),q,step,selected,true);
        var trial=SceneTrial.forStep(id,node,selected,book);
        if (trial!=completed) return completed==null && trial!=null && TrialMenu.open(p,trial,q,step,selected,false);
        if (!perform(p,book,q,step,reply)) return false;
        recordStep(book,q,step,selected);
        if (shared(q,step) && book.tag.getBoolean("together") && p.getTeam() != null) {
            for (var mate : p.serverLevel().players()) {
                if (("M01".equals(id) && !StoryJournal.compassReady(mate)) || mate == p || mate.getTeam() != p.getTeam() || !mate.isAlive() || mate.isSpectator() || !step.place().near(mate)) continue;
                var other = Ledger.of(mate);
                if (other.tag.getBoolean("together") && other.current(q) == step) {
                    recordStep(other,q,step,selected);
                    StoryJournal.tell(mate,p.getScoreboardName() + "与你完成了「" + reply.label() + "」。");
                    StoryJournal.show(mate,q);
                }
            }
        }
        if (book.done(id)) {
            StoryJournal.tell(p,"已完成 " + id + "「" + q.title() + "」　获得：" + q.reward());
            if (id.equals("M02")) StoryJournal.tell(p,"空船停在岸边，碗里还冒着热气。灯娘从亭后举起灯，你认得回渡的路了。");
            if (id.equals("M15")) StoryJournal.epilogue(p);
            StoryJournal.open(p);
        } else StoryJournal.show(p,q);
        return true;
    }

    private static void recordStep(Ledger book, Story.Quest q, Story.Step step, String selected) {
        book.choose(q.id(),step.id(),selected);
        book.advance(q,step);
        if (q.id().startsWith("M") && step.place().anchor == null)
            book.tag.putString("dreamCheckpoint",step.place().name());
        if (q.id().equals("M13")) book.tag.putString("tideCheckpoint",step.place().name());
    }

    private static boolean shared(Story.Quest q, Story.Step s) {
        return q.id().equals("M02") && (s.id().equals("first") || s.id().equals("second"))
                || q.id().equals("M13") && (s.id().equals("one") || s.id().equals("two"));
    }

    private static boolean perform(ServerPlayer p, Ledger b, Story.Quest q, Story.Step s, Story.Reply r) {
        switch (q.id() + "." + s.id()) {
            case "M03.borrow" -> {
                if (!giveRing(p)) return false;
            }
            case "M03.thread" -> {
                if (!p.isHolding(DreamMinerals.HOLDFAST_RING.get()))
                    return StoryJournal.tell(p,"把留舱戒拿在手上，从内圈取线。遗失戒体可在灯娘处补领。");
            }
            case "M03.sleeve" -> {
                StoryJournal.tell(p,"你收住最后一针。往渡亭走，岸上开始逐个点名。");
                b.tag.putInt("ferryVoices",0);
            }
            case "M03.voices" -> {
                if (b.tag.getInt("ferryVoices") < 18) return StoryJournal.tell(p,"灯娘正静听岸上的点名。");
            }
            case "M05.master" -> {
                if (!com.example.examplemod.sect.SectRecords.confirmMentor(p,Sect.valueOf(r.id().toUpperCase(java.util.Locale.ROOT))))
                    return StoryJournal.tell(p,"宗门名簿已有你的拜师记录。可试学各门，再请已拜的师父主持渡工试。");
            }
            case "M05.rescue" -> {
                var master = b.choice("M05","master");
                StoryJournal.tell(p,method(master));
                Techniques.learn(p, Sect.valueOf(master.toUpperCase(java.util.Locale.ROOT)).technique());
            }
            case "M08.seal" -> Techniques.learn(p,Sect.YOUXU.technique());
            case "M09.call" -> StoryJournal.tell(p,r.id().equals("order") ? "她读完旧令才开口：「原来第二天就有接班令。」" : "她抚住腕上的线：「这是我缝帆时收的针。」");
            case "M11.question" -> StoryJournal.tell(p,r.id().equals("yan") ? "晏衡先指认自己的签令，岑墨随后按下指印。" : "岑墨先认了印，晏衡随后指认自己的签令。");
            case "M13.bridge" -> StoryJournal.tell(p,r.id().equals("art") ? method(b.choice("M05","master")) : "你一圈圈摇紧绞盘，最后一块桥板落在桩上。");
            case "M15.plan" -> {
                if (r.id().equals("e3") && !b.done("H03")) {
                    StoryJournal.requireRoster(p);
                    return false;
                }
                switch (r.id()) {
                    case "e1" -> { chime(p); StoryJournal.tell(p,"你敲响末班铃。最后一船等你署名，一旦封航，只能回到旧渡的记忆。"); }
                    case "e2" -> StoryJournal.tell(p,"你走上首班席。照汐举起新灯报完最后一个标，把未满的轮次交给你。");
                    case "e3" -> { chime(p); StoryJournal.tell(p,"班表在席前摊开。对岸答铃，你把腕上的线交给下一位。"); }
                }
            }
            case "M15.sign" -> {
                if (r.id().equals("leave")) {
                    b.tag.putString("M15","plan");
                    b.tag.remove("M15.plan");
                    StoryJournal.tell(p,"席位仍空着。可先去办委托，也可回来改选。");
                    return false;
                }
                if (b.choice("M15","plan").equals("e3") && !b.done("H03")) return false;
                b.tag.putString("signature",p.getScoreboardName());
            }
        }
        if (q.id().equals("M14") || q.id().equals("M06")) chime(p);
        return true;
    }

    private static void chime(ServerPlayer p) {
        p.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, .65f, 1.15f);
        p.serverLevel().sendParticles(p,ParticleTypes.ENCHANT,true,p.getX(),p.getY()+1,p.getZ(),10,.4,.2,.4,.05);
    }

    static String method(String master) {
        return switch (master) {
            case "taixu" -> "听隙剑诀 · 辨出空载支索，一剑割开，救援桥板随之落下。";
            case "danxia" -> "温脉息 · 掌心温暖渡客的手腕，你扶着他逐步过桥。";
            case "xuanwu" -> "镇潮步 · 听浪定住三处绳桩，为渡客留出落脚处。";
            case "tianyan" -> "校星式 · 旋动星尺对齐双刻度，为渡客标出实路。";
            default -> "请回交班台确认师承。";
        };
    }
    static boolean giveRing(ServerPlayer p) {
        if (p.getInventory().countItem(DreamMinerals.HOLDFAST_RING.get()) > 0) return true;
        if (p.getInventory().add(new ItemStack(DreamMinerals.HOLDFAST_RING.get()))) return true;
        return StoryJournal.tell(p,"请先腾出一格背包，再向灯娘领戒。");
    }
}

