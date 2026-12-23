package com.example.examplemod.quest;

import static com.example.examplemod.DreamRecords.MODID;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
import static com.mojang.brigadier.arguments.StringArgumentType.getString;
import static com.mojang.brigadier.arguments.StringArgumentType.word;

import com.example.examplemod.DreamGate;
import com.example.examplemod.cloudcompass.CompassSearch;
import com.example.examplemod.cloudcompass.CompassSite;
import com.example.examplemod.heritage.Landmark;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = MODID)
public final class StoryJournal {
    @SubscribeEvent public static void crafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getCrafting().is(com.example.examplemod.DreamRecords.CLOUD_COMPASS.get())) {
            var book = Ledger.of(p);
            if (!book.tag.getBoolean("compassCrafted")) tell(p,"罗盘已成。输入 /mengxu，选择一处古迹问渡。");
            book.tag.putBoolean("compassCrafted", true);
        }
    }

    public static boolean compassReady(ServerPlayer p) {
        var book = Ledger.of(p);
        return book.tag.getBoolean("compassCrafted") || book.done("M01")
                || p.getStats().getValue(net.minecraft.stats.Stats.ITEM_CRAFTED,
                        com.example.examplemod.DreamRecords.CLOUD_COMPASS.get()) > 0;
    }

    static boolean requireCompass(ServerPlayer p) {
        return compassReady(p) || tell(p,"请先合成八方云界盘。工作台从上到下摆放：金锭、紫水晶碎片、金锭 / 紫水晶碎片、末影之眼、紫水晶碎片 / 金锭、钻石、金锭。");
    }

    private static MutableComponent link(String label, String cmd) {
        return link(Component.literal(label), cmd);
    }
    private static MutableComponent link(Component label, String cmd) {
        return Component.literal("〔").append(label).append("〕").withStyle(s -> s.withColor(ChatFormatting.AQUA)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/mengxu" + (cmd.isEmpty() ? "" : " " + cmd))));
    }
    static boolean tell(ServerPlayer p, String msg) { p.sendSystemMessage(Component.literal(msg)); return false; }

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            p.getPersistentData().remove("DreamScenePrompt");
        }
    }

    private static int locate(ServerPlayer p, CompassSite selected, boolean farther) {
        if (!requireCompass(p)) return 0;
        var book = Ledger.of(p);
        var q = book.main();
        if (q == null) return 0;
        var step = book.current(q);
        if (step == null || step.place().anchor == null) return 0;
        if (selected != null && !(q.id().equals("M01") && step.id().equals("turn"))) return 0;
        var site = selected == null ? book.objective(q,step).anchor.site() : selected;
        boolean watcher = q.id().equals("M09") && step.id().equals("name") && site == CompassSite.CAOAN;
        if (farther && !watcher) return 0;
        if (!(watcher ? CompassSearch.caoanClue(p,farther) : CompassSearch.walkingClue(p,site))) {
            if (farther) {
                tell(p,"请在主世界等当前查询结束。重新登录后须先查步行方位，未找到时可继续扩查。");
                return 0;
            }
            tell(p,"暂时无法寻址。请在人间等待当前查询结束后再查。");
            return 0;
        }
        p.sendSystemMessage(Component.literal(farther ? "正在扩大范围查找" : "正在查找附近的")
                .append(Component.translatable(site.nameKey())).append("，可继续步行。").append(link("取消寻址","locate cancel")));
        return 1;
    }

    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!e.isEndConquered() && e.getEntity() instanceof ServerPlayer p) deathClue(p);
    }

    @SubscribeEvent public static void arrival(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getLastDeathLocation()
                .filter(at -> at.dimension() == e.getTo()).isPresent()) p.sendSystemMessage(link("查看上次身陨位置","death"));
    }

    private static void deathClue(ServerPlayer p) {
        p.getLastDeathLocation().ifPresent(at -> {
            var pos = at.pos();
            String world = at.dimension() == DreamGate.DREAM ? "梦境" : at.dimension() == net.minecraft.world.level.Level.OVERWORLD
                    ? "主世界" : at.dimension().location().toString();
            String distance = p.level().dimension() == at.dimension()
                    ? "，水平距离约 " + Math.round(Math.hypot(pos.getX()+.5-p.getX(),pos.getZ()+.5-p.getZ())) + " 格" : "";
            tell(p,"上次身陨于" + world + " (" + pos.toShortString() + ")" + distance + "。掉落物可能已消失。可在任务簿中复查。");
        });
    }

    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        var root = literal("mengxu").executes(c -> { open(c.getSource().getPlayerOrException()); return 1; });
        root.then(literal("view").then(argument("id",word()).executes(c -> {
            var p = c.getSource().getPlayerOrException();
            var q = Story.ALL.get(getString(c,"id"));
            if (q == null) return 0;
            show(p,q); return 1;
        })));
        root.then(literal("track").then(argument("id",word()).executes(c -> {
            var p = c.getSource().getPlayerOrException();
            var q = Story.ALL.get(getString(c,"id"));
            if (q == null || Ledger.of(p).current(q) == null) return 0;
            Ledger.of(p).tag.putString("track",q.id()); show(p,q); return 1;
        })));
        root.then(literal("act").then(argument("id",word()).then(argument("step",word()).then(argument("reply",word())
                .executes(c -> StoryActions.act(c.getSource().getPlayerOrException(),getString(c,"id"),getString(c,"step"),getString(c,"reply")) ? 1 : 0)))));
        root.then(literal("travel").executes(c -> {
            var p = c.getSource().getPlayerOrException();
            return p.isAlive() && !p.isSpectator() && StoryTravel.travel(p,Ledger.of(p)) ? 1 : 0;
        }));
        root.then(literal("ring").executes(c -> {
            var p = c.getSource().getPlayerOrException();
            if (!p.isAlive() || p.isSpectator() || !Place.LAMP.near(p) || !borrowed(Ledger.of(p))) return 0;
            if (!StoryActions.giveRing(p)) return 0;
            tell(p,"灯娘：「戴好戒，舱格还是你自己的。」"); return 1;
        }));
        root.then(literal("resume").executes(c -> {
            var p = c.getSource().getPlayerOrException();
            return StoryTravel.resume(p,Ledger.of(p)) ? 1 : 0;
        }));
        root.then(literal("death").executes(c -> {
            var p = c.getSource().getPlayerOrException();
            if (p.getLastDeathLocation().isEmpty()) { tell(p,"尚无死亡记录。"); return 0; }
            deathClue(p);
            return 1;
        }));
        var locate = literal("locate").executes(c -> locate(c.getSource().getPlayerOrException(), null, false));
        locate.then(literal("farther").executes(c -> locate(c.getSource().getPlayerOrException(), null, true)));
        locate.then(literal("cancel").executes(c -> {
            var p = c.getSource().getPlayerOrException();
            boolean cancelled = CompassSearch.cancelWalking(p);
            tell(p,cancelled ? "已取消本次步行寻址。" : "当前没有进行中的步行寻址。");
            return cancelled ? 1 : 0;
        }));
        for (var site : CompassSite.ALL)
            locate.then(literal(site.path).executes(c -> locate(c.getSource().getPlayerOrException(), site, false)));
        root.then(locate);
        root.then(literal("team").executes(c -> {
            var p = c.getSource().getPlayerOrException();
            var b = Ledger.of(p);
            boolean on = !b.tag.getBoolean("together");
            b.tag.putBoolean("together",on);
            tell(p,"同队协作已" + (on ? "开启" : "关闭") + "。双方须已加入同一原版队伍、开启协作、同场且处于同一步。仅前两根松缆和牵回两名渡客可合办；其余操作、奖励与署名均属个人。"); return 1;
        }));
        root.then(literal("log").executes(c -> { log(c.getSource().getPlayerOrException()); return 1; }));
        root.then(literal("arts").executes(c -> { ArtCommission.show(c.getSource().getPlayerOrException()); return 1; }));
        event.getDispatcher().register(root);
    }

    static boolean borrowed(Ledger b) { return !b.choice("M03","borrow").isEmpty(); }
    public static String mentor(ServerPlayer p) { return Ledger.of(p).choice("M05","master"); }
    @SubscribeEvent public static void mooring(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.level().dimension() != DreamGate.DREAM
                || e.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND || !e.getItemStack().isEmpty()) return;
        var step = Ledger.of(p).current(Story.ALL.get("M02"));
        if (step != null && step.place().atMooring(e.getPos()) && StoryActions.act(p,"M02",step.id(),"do")) {
            e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            e.setCanceled(true);
        }
    }
    static void ringLink(ServerPlayer p) { p.sendSystemMessage(link("补领留舱戒","ring")); }
    public static boolean takeThread(ServerPlayer p) {
        var stage = Ledger.of(p).current(Story.ALL.get("M03"));
        return stage != null && stage.id().equals("thread") && Place.LAMP.near(p)
                && StoryActions.act(p,"M03","thread","do");
    }
    static Story.Quest tracked(Ledger b) {
        var q = Story.ALL.get(b.tag.getString("track"));
        return q != null && b.current(q) != null ? q : b.main();
    }
    static void open(ServerPlayer p) {
        if (!requireCompass(p)) return;
        var b = Ledger.of(p);
        var main = b.main();
        if (main != null) {
            int chapter = (Integer.parseInt(main.id().substring(1)) - 1) / 3;
            tell(p,"梦墟问道 · " + Story.CHAPTERS.get(chapter));
            show(p,main);
        } else epilogue(p);
        var controls = Component.empty().append(link("证词与任务","log")).append(link(b.tag.getBoolean("together") ? "关闭同队协作" : "开启同队协作","team"));
        if (b.done("M01") && (p.level().dimension() != DreamGate.DREAM || b.done("M02"))) controls.append(link(p.level().dimension() == DreamGate.DREAM ? "醒来" :
                b.done("M15") && b.choice("M15","plan").equals("e1") ? "旧渡回忆" : "翻牌入梦","travel"));
        p.sendSystemMessage(controls.append(link("百艺委托","arts")).append(SpecialQuests.link("归墟交班", "status")));
        if (p.getLastDeathLocation().isPresent()) p.sendSystemMessage(link("上次身陨位置","death"));
        if (borrowed(b) && Place.LAMP.near(p)) p.sendSystemMessage(link("补领留舱戒","ring"));
        var last = StoryTravel.savedPlace(b,"dreamCheckpoint");
        if (last != null && !last.isDock() && Place.LAMP.near(p)) p.sendSystemMessage(link("续渡至" + last.name,"resume"));
    }
    static void show(ServerPlayer p, Story.Quest q) {
        var b = Ledger.of(p);
        if (b.done(q.id())) {
            tell(p,q.id() + " " + q.title() + " · " + q.reward());
            for (var s : q.steps()) {
                String answer = b.choice(q.id(),s.id());
                String label = s.replies().stream().filter(r -> r.id().equals(answer)).map(Story.Reply::label).findFirst().orElse("");
                tell(p,s.line() + (label.isEmpty() ? "" : "　› " + label));
            }
            return;
        }
        var stage = b.current(q);
        if (stage == null) {
            tell(p,"尚待完成：" + String.join("、",b.missing(q))); return;
        }
        boolean firstVisit = q.id().equals("M01") && stage.id().equals("turn");
        var heading = Component.literal(q.id() + " " + q.title() + "　" + (q.steps().indexOf(stage)+1) + "/" + q.steps().size()
                + "　" + (firstVisit && !b.tag.contains("firstAnchor") ? "四处古迹任选一处" : b.objective(q,stage).directions()));
        if (stage.place().anchor != null) heading.append(link("步行方位","locate"));
        if (tracked(b) != q) heading.append(link("追踪","track " + q.id()));
        p.sendSystemMessage(heading);
        if (firstVisit) {
            var paths = Component.literal("任选一处问渡，点击查方位：");
            for (var site : CompassSite.ALL)
                paths.append(link(Component.translatable(site.nameKey()),"locate " + site.path));
            p.sendSystemMessage(paths);
        }
        if (p.level().dimension() == DreamGate.DREAM && stage.place().anchor != null)
            p.sendSystemMessage(link("醒来，返回人间取证","travel"));
        if (p.level().dimension() == net.minecraft.world.level.Level.OVERWORLD && stage.place().anchor == null && b.done("M01"))
            p.sendSystemMessage(link("在安全地面翻牌入梦","travel"));
        if (!b.objective(q,stage).near(p)) return;
        if (q.id().equals("M03") && stage.id().equals("voices") && b.tag.getInt("ferryVoices") < 18) {
            tell(p,"渡亭岸上正在点名。已听 " + b.tag.getInt("ferryVoices") + " 声。"); return;
        }
        tell(p,stage.line());
        if (q.id().equals("M15") && stage.id().equals("sign")) tell(p,"草签方案 · " + endingTitle(b));
        var actions = Component.empty();
        if (q.id().equals("M14")) {
            p.sendSystemMessage(link("辨潮报标","act M14 " + stage.id() + " observe"));
            return;
        }
        for (var r : stage.replies()) {
            String arg = r.id().equals("confirm") ? "confirm_" + b.choice("M15","plan") : r.id();
            actions.append(link(r.label(),"act " + q.id() + " " + stage.id() + " " + arg));
        }
        p.sendSystemMessage(actions);
        if (borrowed(b) && stage.id().equals("thread")) p.sendSystemMessage(link("遗失戒体，补领","ring"));
    }

    static void requireRoster(ServerPlayer p) {
        var b = Ledger.of(p);
        var roster = Story.ALL.get("H03");
        tell(p,"共渡须先实演班表。还需完成：");
        for (String id : b.missing(roster)) p.sendSystemMessage(link(id + " " + Story.ALL.get(id).title(),"view " + id));
        p.sendSystemMessage(link("H03 第一张班表","view H03"));
    }

    private static void log(ServerPlayer p) {
        var b = Ledger.of(p);
        tell(p,"任务簿 · 点击已完成的篇目可回听。");
        if (!b.choice("M05","master").isEmpty()) tell(p,"渡工试师承 · " + StoryActions.method(b.choice("M05","master")));
        for (var q : Story.ALL.values()) {
            if (b.done(q.id()) || b.current(q) != null)
                p.sendSystemMessage(link((b.done(q.id()) ? "✓ " : "○ ") + q.id() + " " + q.title(), "view " + q.id()));
        }
        for (var site : Landmark.values()) {
            String progress = com.example.examplemod.heritage.Journal.has(p,site,"rewarded") ? "已交付"
                    : com.example.examplemod.heritage.Journal.has(p,site,"accepted") ? "已接取" : "可拜访讲述者";
            p.sendSystemMessage(Component.translatable(site.site().nameKey()).append(" · 古迹委托 · " + progress));
        }
        tell(p,"宗门物资委托由各驻地弟子发放，可在藏书阁查阅旧录后交差。");
        for (var sect : com.example.examplemod.sect.Sect.values()) {
            p.sendSystemMessage(sect.nameText().copy().append(" · " + com.example.examplemod.sect.SectRecords.commissionNote(p,sect)));
        }
        for (var place : Place.values()) if (place.anchor != null && evidence(b,place.anchor)) tell(p,"亲见 · " + testimony(place.anchor));
        if (b.done("M06") && !b.done("H01")) tell(p,"仍有疑问 · 桥端和坝脚各磨去半幅铃形。问修过桥和坝的人。");
        if (b.done("M09") && !b.done("H02")) tell(p,"仍有疑问 · 她把线头藏在哪？回值房桌脚找回针纹。");
        if (b.done("M12") && !b.done("H03")) requireRoster(p);
        if (b.done("M15")) epilogue(p);
    }
    private static boolean evidence(Ledger b, Landmark site) {
        return switch (site) {
            case GUANDI -> b.done("M01");
            case KAIYUAN -> !b.choice("M04","ink").isEmpty();
            case QINGJING -> !b.choice("M07","label").isEmpty();
            case CAOAN -> !b.choice("M09","name").isEmpty();
        };
    }
    private static String testimony(Landmark site) {
        return switch (site) {
            case GUANDI -> "渡牌 · 最后一人上岸后，有人又系过尾缆。";
            case KAIYUAN -> "同墨账页 · 两处半墨圈同源，两页账共用一张底稿。";
            case QINGJING -> "帆料货签 · 一包帆料，许家领用。第十八份口粮记在了货栏。";
            case CAOAN -> "缝帆人自述 · 照汐，潮汐的汐。船上都喊我灯娘。";
        };
    }
    public static void anchor(ServerPlayer p, Landmark site) {
        var b = Ledger.of(p);
        if (b.done("M15")) {
            String speaker = switch (site) {
                case GUANDI -> "武师摸过渡牌背面";
                case KAIYUAN -> "知客僧将两册旧账并在一起";
                case QINGJING -> "商旅后裔在货签边空出了一格";
                case CAOAN -> "守望者抚平缝帆人留下的纸页";
            };
            String line = switch (b.choice("M15","plan")) {
                case "e1" -> "，递来一页「最后一渡」的副本：「她上岸了。」";
                case "e2" -> "，读出首班人的名字：「" + b.tag.getString("signature") + "。」";
                case "e3" -> "，取出交班抄件：「你看，每一班后面都有人接。」";
                default -> "。";
            };
            tell(p,speaker + line);
        }
        if (evidence(b,site)) tell(p,testimony(site));
        var q = b.main();
        if (q != null && q.id().equals("M01") && b.current(q) == q.steps().getFirst())
            b.tag.putString("firstAnchor",site.name());
        if (q != null && b.current(q) != null && b.objective(q,b.current(q)).anchor == site) show(p,q);
        else if (!evidence(b,site)) tell(p,"讲述者收起寄存物：「等你查到这一段渡程，再来同我核对。」");
    }
    static String endingTitle(Ledger b) {
        return switch (b.choice("M15","plan")) {
            case "e1" -> "送她上岸";
            case "e2" -> "为你守一潮";
            case "e3" -> "众人有归期";
            default -> "";
        };
    }
    static void epilogue(ServerPlayer p) {
        var b = Ledger.of(p);
        String words = switch (b.choice("M15","plan")) {
            case "e1" -> "窗里透出早光。照汐托梦说要给自己缝件衣服。人间四锚各存一页「最后一渡」。";
            case "e2" -> "渡灯常亮，首班署着「" + b.tag.getString("signature") + "」。岑墨在旁登记愿来接替的人。";
            case "e3" -> "人间四锚各存一份交班抄件。照汐最后签下「补缺」，去窑院吃了一碗热饭。";
            default -> "";
        };
        tell(p,"尾声 · " + endingTitle(b) + "　" + words);
    }

    static void ferryVoice(ServerPlayer p, Ledger b) {
        if (!"voices".equals(b.tag.getString("M03")) || Math.abs(p.getX()-17)>12 || Math.abs(p.getZ()-1)>12) return;
        int voice = b.tag.getInt("ferryVoices")+1;
        if (voice>18) return;
        b.tag.putInt("ferryVoices",voice);
        p.displayClientMessage(Component.literal(voice==18 ? "身后 · 第十八声：「在。」" : "岸上 · 第 "+voice+" 声：「在。」"),true);
        p.playNotifySound(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_CHIME.value(),net.minecraft.sounds.SoundSource.PLAYERS,.55f,voice==18 ? .65f : 1.05f);
        if (voice==18) show(p,Story.ALL.get("M03"));
    }

    @SubscribeEvent public static void approach(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0 || p.isSpectator() || !p.isAlive()
                || p.level().dimension() != DreamGate.DREAM) return;
        var b = Ledger.of(p);
        FerryActor.appear(p,b);
        ferryVoice(p,b);
        if (b.done("M12") && !b.done("M13") && p.getX() >= 2404 && p.getX() <= 2456 && Math.abs(p.getZ()-907) <= 10
                && (p.isInWaterOrBubble() || p.getY() < Place.BOARD.point(p.serverLevel()).getY()-6) && b.tag.contains("tideCheckpoint")) {
            var last = StoryTravel.savedPlace(b,"tideCheckpoint");
            if (last != null && StoryTravel.moveTo(p,last)) tell(p,"浪漫过桥板。你抓住最近的桩柱，先前牵回的渡客已在安全处。");
        }
        var q = tracked(b);
        if (q == null) return;
        var s = b.current(q);
        if (s == null || s.place().anchor != null) return;
        Place site = s.place();
        if (Math.abs(site.x - p.getX()) < 32 && Math.abs(site.z - p.getZ()) < 32) {
            var pos = site.point(p.serverLevel());
            p.serverLevel().sendParticles(p,ParticleTypes.END_ROD,true,site.x+.5,pos.getY()+.55,site.z+.5,3,.13,.22,.13,.01);
            if (site.near(p)) {
                String key = q.id() + "." + s.id();
                if (!key.equals(p.getPersistentData().getString("DreamScenePrompt"))) {
                    p.getPersistentData().putString("DreamScenePrompt",key); show(p,q);
                }
                return;
            }
        }
        p.getPersistentData().remove("DreamScenePrompt");
    }
}

