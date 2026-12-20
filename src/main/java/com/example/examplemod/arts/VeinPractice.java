package com.example.examplemod.arts;

import com.example.examplemod.DreamGate;
import com.example.examplemod.heritage.Journal;
import com.example.examplemod.worldgen.dream.SpiritVein.Node;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import static com.example.examplemod.DreamRecords.MODID;
import static net.minecraft.commands.Commands.literal;

@EventBusSubscriber(modid = MODID)
public final class VeinPractice {
    private static final int DRAW_COST = 12;
    private static final int SCALE = 1_000_000;
    private static final String[] GRADES = {"普通", "中型", "大型", "极品"};

    private record Yield(String name, String mineral, int qi, int practice) {}
    private static Yield affinity(Node node) {
        return switch (node.element()) {
            case NEUTRAL -> new Yield("普通灵气", "cloudstone", 1, 1);
            case WOOD -> new Yield("木", "wood_jade", 2, 0);
            case COLD -> new Yield("寒", "frost_marrow", 2, 0);
            case FIRE -> new Yield("火", "ember_crystal", 0, 2);
            case LIGHTNING -> new Yield("雷", "thunderstone", 0, 2);
            case STELLAR -> new Yield("星辰", "star_sand", 1, 1);
            case CHAOS -> new Yield("混沌", "yin_stone", 1, 1);
        };
    }

    private static int rate(ServerPlayer p, VeinFields.Field field) {
        int rate = 8 * field.strength();
        var anchor = Abodes.activeAnchor(p);
        if (anchor != null) rate += 2 * Math.min(field.strength(), VeinFields.Field.strength(field.node(), anchor));
        return Math.min(400000, rate);
    }

    /** Bonus on the rank's base practice only. Carry sub-point progress across ticks and logins. */
    public static long bonus(ServerPlayer p, int base) {
        var field = VeinFields.strongest(p.serverLevel(), p.blockPosition(), null);
        if (field == null || base <= 0) return 0;
        var pages = Journal.pages(p);
        long accrued = (long)base * rate(p, field) + Math.clamp(pages.getInt("VeinFraction"), 0, SCALE - 1);
        pages.putInt("VeinFraction", (int)(accrued % SCALE));
        return accrued / SCALE;
    }

    record Pulse(int xp, int qi) {}
    static Pulse gather(ServerPlayer p, BlockPos anchor) {
        return pulse(p, anchor, false);
    }

    static Pulse sharedPulse(ServerPlayer p, BlockPos anchor) {
        return pulse(p, anchor, true);
    }

    private static Pulse pulse(ServerPlayer p, BlockPos anchor, boolean shared) {
        var level = p.serverLevel();
        if (!level.dimension().equals(DreamGate.DREAM)) return shared ? null : new Pulse(0, 0);
        var pages = Journal.pages(p);
        long now = level.getGameTime();
        if (pages.contains("VeinPulse") && pages.getLong("VeinPulse") == now) return null;
        // A private array retains its normal base payout. Do not consume its turn via another player's array.
        if (shared && Formations.hasPersonalGather(p)) return null;
        if (!shared) pages.putLong("VeinPulse", now);
        var field = VeinFields.strongest(level, p.blockPosition(), anchor);
        if (field == null) return shared ? null : new Pulse(0, 0);
        int power = (field.strength() + 9999) / 10000;
        int balance = VeinReserves.transact(level, field.node(), 1);
        if (balance < 0) return shared ? null : new Pulse(0, 0);
        if (shared) pages.putLong("VeinPulse", now);
        var yield = affinity(field.node());
        if (balance == 0) Arts.tell(p, "灵脉储量耗尽，共修加成停止，聚灵阵恢复基础效果。自然修炼不受影响。");
        return new Pulse(power + yield.practice(), power + yield.qi());
    }

    @SubscribeEvent public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(literal("lingmai")
                .executes(c -> inspect(c.getSource().getPlayerOrException()) ? 1 : 0)
                .then(literal("collect").executes(c -> collect(c.getSource().getPlayerOrException()) ? 1 : 0)));
    }

    private static boolean inspect(ServerPlayer p) {
        var field = VeinFields.strongest(p.serverLevel(), p.blockPosition(), null);
        if (field == null) {
            if (!p.getMainHandItem().is(Items.AMETHYST_SHARD))
                return Arts.tell(p, "主手持紫水晶碎片，在异世界使用 /lingmai 探查附近脉向。");
            var from = p.blockPosition();
            var signal = VeinFields.nearestSignal(p.serverLevel(), from);
            if (signal == null) return Arts.tell(p, "附近没有感应到完整灵脉。换个位置再试。");
            var delta = signal.center().subtract(from);
            String east = delta.getX() > 3 ? "东" : delta.getX() < -3 ? "西" : "";
            String south = delta.getZ() > 3 ? "南" : delta.getZ() < -3 ? "北" : "";
            String bearing = east.isEmpty() && south.isEmpty() ? "脚下附近" : east + south;
            String height = delta.getY() > 3 ? "上方" : delta.getY() < -3 ? "下方" : "同高";
            int band = (int)Math.ceil(Math.sqrt(from.distSqr(signal.center())) / 8.0) * 8;
            p.sendSystemMessage(Component.literal("脉向 · " + bearing + " · " + height + " · " + band
                    + " 格内。移动后再用 /lingmai 复测，注意脚下安全。"));
            return true;
        }
        Node n = field.node();
        int left = VeinReserves.transact(p.serverLevel(), n, 0);
        var yield = affinity(n);
        int rate = rate(p, field);
        p.sendSystemMessage(Component.literal(String.format(Locale.ROOT,
                "%s灵脉 · %s | 核心 %s | 半径 %d | 浓度 %.2f | 潜行修炼 +%.2f%%（含洞府 +%.2f%%）\n储量 %s/%d。聚灵阵每次强化消耗 1。潜行持紫水晶碎片瞄准核心，/lingmai collect 消耗 %d 换取一份",
                GRADES[n.grade().ordinal()], yield.name(), n.center().toShortString(), n.radius(), field.strength()/10000.0,
                rate/10000.0, (rate-8*field.strength())/10000.0, left < 0 ? "账本异常" : Integer.toString(left),
                VeinReserves.capacity(n), DRAW_COST)).append(Arts.mineral("raw_"+yield.mineral()).getDescription()));
        return true;
    }

    static boolean collect(ServerPlayer p) {
        var level = p.serverLevel();
        if (!level.dimension().equals(DreamGate.DREAM) || !p.isAlive() || p.isSpectator() || !p.isShiftKeyDown()
                || !p.getMainHandItem().is(Items.AMETHYST_SHARD))
            return Arts.tell(p, "在异世界潜行，主手持紫水晶碎片瞄准灵脉核心。");
        if (!(p.pick(4.5, 1, false) instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK)
            return Arts.tell(p, "请靠近并瞄准灵脉核心。");
        var pos = hit.getBlockPos();
        var node = VeinFields.at(level, pos);
        if (node == null || Abodes.foreign(p, pos) || !level.mayInteract(p, pos))
            return Arts.tell(p, "此处没有可采集的完整灵脉，或核心受保护。");
        var pages = Journal.pages(p);
        long now = level.getGameTime();
        if (pages.contains("VeinDraw") && pages.getLong("VeinDraw") == now) return false;
        var inventory = p.getInventory();
        var reward = new ItemStack(Arts.mineral("raw_" + affinity(node).mineral()));
        if (reward.isEmpty() || inventory.getFreeSlot() < 0 && inventory.getSlotWithRemainingSpace(reward) < 0)
            return Arts.tell(p, "请先腾出背包空间。");
        int left = VeinReserves.transact(level, node, DRAW_COST);
        if (left < 0) return Arts.tell(p, left == -1 ? "灵脉储量不足。" : "储量记录异常，已停止采集，请联系管理员。");
        pages.putLong("VeinDraw", now);
        Arts.give(p, reward);
        Arts.tell(p, "已采集一份矿料，剩余储量 " + left + "/" + VeinReserves.capacity(node) + "。");
        return true;
    }
}
