package com.example.examplemod.quest;

import static com.example.examplemod.DreamRecords.MODID;
import static com.example.examplemod.exploration.Sanctuary.ABYSS;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import com.example.examplemod.DreamGate;
import com.example.examplemod.arts.Arts;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.cultivation.Rank;
import com.example.examplemod.exploration.Expeditions;
import com.example.examplemod.heritage.Journal;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Personal tasks. Existing save keys remain authoritative, including pre-upgrade claims. */
@EventBusSubscriber(modid = MODID)
public final class SpecialQuests {
    private static final String STARTED = "special.yuhua.started";
    private static final String OFFERED = "special.yuhua.claimed";
    static final String WITNESS = "special.guard.witness";
    private static final String MARK = "FirstAscension";
    private static final String DUTY = "special.duty";
    private static final String RECORD = "前班守潮者留书：「阵心缺一枚晶核。先看清四处阵脚，等下一班应声，再把潮灯交出去。」";

    private enum Action { OFFER, REPAIR, CLAIM }
    // Short-lived, server-thread only. A prompt is never part of a save or a death clone.
    private record Prompt(String id, Action action, BlockPos pos, int round, int slot, ItemStack stack, long expires) {}
    private static final Map<ServerPlayer, Prompt> PENDING = new WeakHashMap<>();
    private SpecialQuests() {}

    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        var root = literal("specialquest").executes(c -> show(c.getSource().getPlayerOrException()));
        root.then(literal("status").executes(c -> show(c.getSource().getPlayerOrException())));
        for (String task : new String[]{"guard", "yuhua"}) {
            root.then(literal(task).then(literal("start").executes(c -> start(c.getSource().getPlayerOrException(), task.equals("guard")))));
        }
        root.then(literal("confirm").then(argument("id", StringArgumentType.word()).executes(c ->
                confirm(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "id")))));
        root.then(literal("cancel").executes(c -> {
            var p = c.getSource().getPlayerOrException();
            PENDING.remove(p);
            tell(p, "已取消，本次未扣除材料。");
            return 1;
        }));
        event.getDispatcher().register(root);
    }

    static Component link(String label, String command) {
        return Component.literal("〔" + label + "〕").withStyle(s -> s.withColor(ChatFormatting.AQUA)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/specialquest " + command)));
    }

    static void tell(ServerPlayer p, String text) { p.sendSystemMessage(Component.literal(text)); }
    static BlockPos altar(ServerPlayer p) { return ABYSS.center(p.getBlockX(), p.getBlockZ()).above(); }
    static boolean eligible(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && p.level().dimension() == DreamGate.DREAM
                && Cultivation.get(p).rank().index() >= ABYSS.rank && Expeditions.cleared(p, ABYSS);
    }
    private static boolean at(ServerPlayer p, BlockPos pos) {
        return eligible(p) && pos.equals(altar(p)) && p.canInteractWithBlock(pos, 0)
                && p.level().getBlockState(pos).is(Blocks.LODESTONE);
    }

    public static boolean canAdvance(ServerPlayer p, Rank rank, boolean explain) {
        if (!rank.entersAscension()) return true;
        var pages = Journal.pages(p);
        if (explain) tell(p, "羽化突破 · " + checks(pages) + "。用 /specialquest 查看交班路线，仪式失败无需再次献核。");
        return pages.getBoolean(WITNESS) && pages.getBoolean(MARK) && pages.getBoolean(OFFERED);
    }
    private static String checks(CompoundTag pages) {
        return (pages.getBoolean(WITNESS) ? "✓" : "缺") + "守阵见证 · " + (pages.getBoolean(MARK) ? "✓" : "缺")
                + "羽化印记 · " + (pages.getBoolean(OFFERED) ? "✓" : "缺") + "献核记录";
    }

    static CompoundTag duty(ServerPlayer p) { return Journal.pages(p).getCompound(DUTY); }
    private static int show(ServerPlayer p) {
        var pages = Journal.pages(p);
        tell(p, "羽化献核 · " + checks(pages));
        if (!Expeditions.cleared(p, ABYSS)) {
            tell(p, "婴变后期集齐前五印，持潮灯草在六印镇潮坛完成归墟试炼。/expeditions 可查六域进度。");
        } else {
            if (!pages.getBoolean(OFFERED)) {
                if (!pages.getBoolean(MARK)) tell(p, "催动归墟羽化宝印留下印记。自制宝印需两核，另留一核献阵。");
                if (!pages.getBoolean(STARTED)) p.sendSystemMessage(link("在坛前查看献核", "yuhua start"));
                else tell(p, "已接取。取得见证和印记后，主手持一枚归墟晶核潜行右击阵心磁石，确认后献核。");
            }
            GuardDuty.describe(p, duty(p));
        }
        tell(p, "梦境 · 附近六印镇潮坛 " + altar(p).toShortString() + "，持镇潮阵盘右击磁石查看交班记录。");
        return 1;
    }

    private static int start(ServerPlayer p, boolean guard) {
        var pos = altar(p);
        if (!at(p, pos)) {
            tell(p, "需婴变后期或羽化、归墟首通，在六印镇潮坛磁石旁接取。/specialquest 查看路线。");
            return 0;
        }
        var pages = Journal.pages(p);
        if (guard) {
            if (!p.getMainHandItem().is(Arts.mineral("ward_array"))) { tell(p, "请主手持镇潮阵盘接班。"); return 0; }
            if (GuardDuty.active(duty(p))) { GuardDuty.describe(p, duty(p)); return 0; }
            pages.put(DUTY, GuardDuty.next(pages, duty(p), pos));
            tell(p, RECORD);
        } else {
            if (pages.getBoolean(OFFERED)) { tell(p, "已献核，奖励已发放。"); return 0; }
            if (pages.getBoolean(STARTED)) { show(p); return 0; }
            pages.putBoolean(STARTED, true);
            tell(p, "终阵图 · 晶核留在阵心，供后班续阵。献核仅一次，修为 +1200，灵气恢复 12。");
        }
        return show(p);
    }

    // Called by the six-seal altar dispatcher, after validating the actual lodestone.
    public static boolean interact(ServerPlayer p, BlockPos pos) {
        var stack = p.getMainHandItem();
        boolean offer = stack.is(Arts.mineral("abyss_core"));
        boolean repair = stack.is(Arts.mineral("yin_stone"));
        if (!offer && !repair && !stack.is(Arts.mineral("ward_array"))) return false;
        if (!at(p, pos)) { tell(p, "先完成归墟六印首通，再回磁石交班。/specialquest 查看条件。"); return true; }
        var pages = Journal.pages(p);
        var duty = duty(p);
        if (offer) {
            if (pages.getBoolean(OFFERED)) tell(p, "阵心已有你的晶核，无需再献。");
            else if (!pages.getBoolean(STARTED)) p.sendSystemMessage(link("查看并接取羽化献核", "yuhua start"));
            else if (!pages.getBoolean(MARK) || !pages.getBoolean(WITNESS) || !p.isShiftKeyDown()) show(p);
            else prompt(p, Action.OFFER, pos, "确认献出 1 枚归墟晶核？此举不可撤回。");
        } else if (GuardDuty.bound(duty, pos) && GuardDuty.ready(duty) && !repair) {
            prompt(p, Action.CLAIM, pos, "第 " + duty.getInt("round") + " 轮三项齐备，合领 1 枚归墟晶核。");
        } else if (repair && GuardDuty.bound(duty, pos) && GuardDuty.canRepair(p, duty)) {
            prompt(p, Action.REPAIR, pos, "确认交付主手 2 枚玄阴石，补齐东西阵脚？");
        } else {
            if (!GuardDuty.active(duty)) tell(p, RECORD);
            show(p);
        }
        return true;
    }

    private static void prompt(ServerPlayer p, Action action, BlockPos pos, String label) {
        var id = UUID.randomUUID().toString();
        PENDING.put(p, new Prompt(id, action, pos, duty(p).getInt("round"), p.getInventory().selected,
                p.getMainHandItem().copy(), p.level().getGameTime() + 600));
        p.sendSystemMessage(Component.literal(label + " 请在原地保持主手物品不变，30 秒内确认。").append(link("确认", "confirm " + id)).append(link("取消", "cancel")));
    }

    private static boolean valid(ServerPlayer p, Prompt q) {
        return p.level().getGameTime() < q.expires && p.getInventory().selected == q.slot
                && ItemStack.matches(q.stack, p.getMainHandItem()) && at(p, q.pos) && duty(p).getInt("round") == q.round;
    }

    @SubscribeEvent public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var prompt = PENDING.get(p);
        if (prompt != null && !valid(p, prompt)) PENDING.remove(p);
        if (p.level().dimension() == DreamGate.DREAM && Journal.pages(p).contains(DUTY)) GuardDuty.tick(p, duty(p));
    }

    private static int confirm(ServerPlayer p, String id) {
        var q = PENDING.get(p);
        if (q != null && q.id.equals(id)) PENDING.remove(p);
        if (q == null || !q.id.equals(id) || !valid(p, q)) {
            tell(p, "确认已失效。请在原坛重新右击，保持主手物品不变。");
            return 0;
        }
        var pages = Journal.pages(p);
        if (q.action == Action.OFFER) {
            if (!pages.getBoolean(STARTED) || pages.getBoolean(OFFERED) || !pages.getBoolean(WITNESS)
                    || !pages.getBoolean(MARK) || !p.getMainHandItem().is(Arts.mineral("abyss_core"))) return 0;
            p.getMainHandItem().shrink(1);
            p.getInventory().setChanged();
            pages.putBoolean(OFFERED, true);
            Cultivation.awardExperience(p, 1200);
            Cultivation.restoreQi(p, 12);
            tell(p, "羽化献核完成。阵心亮起，下一班可以接阵了。修为 +1200，灵气恢复 12。可用 /cultivation 查看突破条件。");
            return 1;
        }
        var duty = duty(p);
        if (!GuardDuty.bound(duty, q.pos)) return 0;
        return (q.action == Action.CLAIM ? GuardDuty.claim(p, duty) : GuardDuty.repair(p, duty)) ? 1 : 0;
    }
}
