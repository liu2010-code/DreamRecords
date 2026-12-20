package com.example.examplemod.quest;

import static com.example.examplemod.DreamRecords.MODID;
import static com.example.examplemod.exploration.Sanctuary.ABYSS;
import static com.example.examplemod.quest.SpecialQuests.*;

import com.example.examplemod.DreamGate;
import com.example.examplemod.arts.Arts;
import com.example.examplemod.arts.Formations;
import com.example.examplemod.heritage.Journal;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** A round belongs to a single player and a single sanctuary. The ferry route is the story pier. */
@EventBusSubscriber(modid = MODID)
public final class GuardDuty {
    private static final int SEGMENT = 30 * 20;
    private static final Place[] ROUTE = {Place.TIDE, Place.PILE, Place.SIGNAL};
    private static final String[] SIGNALS = {"北", "东", "南"};
    private GuardDuty() {}

    static CompoundTag next(CompoundTag pages, CompoundTag old, BlockPos altar) {
        var d = new CompoundTag();
        d.putInt("version", 1);
        d.putInt("round", old.getInt("round") + 1);
        d.putInt("claimed", old.getInt("claimed"));
        d.putLong("altar", altar.asLong());
        if (old.isEmpty() && pages.getBoolean("special.guard.started") && !pages.getBoolean("special.guard.claimed"))
            d.putInt("signal", Math.clamp(pages.getInt("special.guard.round"), 0, 2));
        return d;
    }

    static boolean active(CompoundTag d) { return d.getInt("round") > d.getInt("claimed"); }
    private static BlockPos center(CompoundTag d) { return BlockPos.of(d.getLong("altar")); }
    static boolean bound(CompoundTag d, BlockPos pos) { return active(d) && center(d).equals(pos); }
    static boolean ready(CompoundTag d) {
        return d.getBoolean("repaired") && d.getInt("route") == ROUTE.length && d.getInt("signal") == SIGNALS.length;
    }
    private static BlockPos pier(int i) { return new BlockPos(ROUTE[i].x, 48, 907); }
    private static BlockPos marker(BlockPos altar, int i) {
        return switch (i) {
            case 0 -> altar.below().north(5);
            case 1 -> altar.below().east(5);
            case 2 -> altar.below().south(5);
            default -> altar.below().west(5);
        };
    }

    static void describe(ServerPlayer p, CompoundTag d) {
        if (!active(d)) {
            if (d.getInt("claimed") > 0) tell(p, "第 " + d.getInt("claimed") + " 轮已领，可接下一班。");
            p.sendSystemMessage(link("持阵盘在坛前接班", "guard start"));
            return;
        }
        var a = center(d);
        tell(p, "终阵图 · 第 " + d.getInt("round") + " 轮 · 绑定磁石 " + a.toShortString());
        if (ready(d)) { tell(p, "三项齐备，持镇潮阵盘右击本坛磁石合领 1 枚归墟晶核。"); return; }
        int route = d.getInt("route"), signal = d.getInt("signal"), inspected = d.getInt("inspected");
        tell(p, "补阵 · " + (d.getBoolean("repaired") ? "已交付" : inspected == 2 ? "主手持 2 枚玄阴石右击本坛磁石确认交付"
                : "持阵盘依次检查东、西阵脚 " + inspected + "/2，下一处 " + marker(a, inspected == 0 ? 1 : 3).toShortString()));
        tell(p, "引渡 · " + (route == ROUTE.length ? "已交付" : route + "/3，持潮灯草潜行右击" + ROUTE[route].name
                + "的深色橡木木板 " + pier(route).toShortString() + "，末站消耗 1 株"));
        tell(p, "守潮 · " + (signal == SIGNALS.length ? "已见证" : signal + "/3，站在本坛磁石上持镇潮阵盘执行 /zhen guard，"
                + "阵内每段 30 秒，持阵盘依次右击北、东、南阵脚。当前 " + d.getInt("ticks") / 20 + " 秒，下一处 "
                + SIGNALS[signal] + " " + marker(a, signal).toShortString()));
    }

    @SubscribeEvent public static void station(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || e.getLevel().dimension() != DreamGate.DREAM) return;
        var pos = e.getPos();
        var stack = e.getItemStack();
        boolean ferry = e.getEntity().isShiftKeyDown() && stack.is(Arts.mineral("tide_bloom"))
                && (pos.equals(pier(0)) || pos.equals(pier(1)) || pos.equals(pier(2)))
                && e.getLevel().getBlockState(pos).is(Blocks.DARK_OAK_PLANKS);
        if (!ferry && !(stack.is(Arts.mineral("ward_array")) && e.getLevel().getBlockState(pos).is(Blocks.POLISHED_BASALT))) return;
        if (!ferry) {
            var a = ABYSS.center(pos.getX(), pos.getZ()).above();
            if (!pos.equals(marker(a, 0)) && !pos.equals(marker(a, 1)) && !pos.equals(marker(a, 2)) && !pos.equals(marker(a, 3))) return;
        }
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
        if (!(e.getEntity() instanceof ServerPlayer p) || !p.canInteractWithBlock(pos, 0)) return;
        if (!eligible(p)) { tell(p, "完成归墟试炼后方可交班。/specialquest 查看条件。"); return; }
        var d = duty(p);
        if (!active(d)) { tell(p, "先持镇潮阵盘去六印镇潮坛接班。/specialquest 可查路线。"); return; }
        if (ferry) {
            int i = d.getInt("route");
            if (i < ROUTE.length && pos.equals(pier(i))) {
                if (i + 1 == ROUTE.length) {
                    stack.shrink(1);
                    p.getInventory().setChanged();
                    tell(p, "潮灯沿桥相继亮起，渡路已通。引渡完成。");
                }
                d.putInt("route", i + 1);
            }
        } else if (bound(d, altar(p)) && p.level().getBlockState(center(d)).is(Blocks.LODESTONE)) {
            visitMarker(p, d, pos);
        }
        describe(p, d);
    }

    private static void visitMarker(ServerPlayer p, CompoundTag d, BlockPos pos) {
        var a = center(d);
        int i = d.getInt("signal"), checked = d.getInt("inspected");
        // The east stone serves two purposes. Only one action can be credited per click.
        if (i < SIGNALS.length && pos.equals(marker(a, i)) && d.getInt("ticks") >= SEGMENT && Formations.guarding(p, a)) {
            d.putInt("ticks", 0);
            d.putInt("signal", i + 1);
            if (i + 1 == SIGNALS.length) {
                Journal.pages(p).putBoolean(WITNESS, true);
                tell(p, "三路报标皆有人应。守潮完成，守阵见证已永久记入个人任务簿。");
            } else tell(p, SIGNALS[i] + "阵脚已应声，开始下一段守潮。");
        } else if (checked < 2 && pos.equals(marker(a, checked == 0 ? 1 : 3))) {
            d.putInt("inspected", checked + 1);
            tell(p, checked == 0 ? "东侧阵纹已有裂痕，去西侧核对。" : "两侧阵纹相合，回阵心补入玄阴石。");
        } else tell(p, "请按终阵图核对顺序、守阵位置和时间。");
    }

    static void tick(ServerPlayer p, CompoundTag d) {
        if (!active(d) || d.getInt("signal") >= SIGNALS.length || d.getInt("ticks") >= SEGMENT
                || !eligible(p) || !Formations.guarding(p, center(d))) return;
        int ticks = d.getInt("ticks") + 1;
        d.putInt("ticks", ticks);
        if (ticks % 20 == 0) p.displayClientMessage(Component.literal("守潮 · " + SIGNALS[d.getInt("signal")]
                + "阵脚 " + ticks / 20 + "/30 秒" + (ticks == SEGMENT ? "，请持阵盘报标" : "")), true);
    }

    static boolean canRepair(ServerPlayer p, CompoundTag d) {
        if (d.getBoolean("repaired") || d.getInt("inspected") != 2) return false;
        if (!p.level().getBlockState(marker(center(d), 1)).is(Blocks.POLISHED_BASALT)
                || !p.level().getBlockState(marker(center(d), 3)).is(Blocks.POLISHED_BASALT))
            return Arts.tell(p, "东西阵脚缺失，请先复原磨制玄武岩。");
        return true;
    }
    static boolean repair(ServerPlayer p, CompoundTag d) {
        var stack = p.getMainHandItem();
        if (!canRepair(p, d)) return false;
        if (!stack.is(Arts.mineral("yin_stone")) || stack.getCount() < 2) return Arts.tell(p, "主手需持至少 2 枚玄阴石。");
        stack.shrink(2);
        p.getInventory().setChanged();
        d.putBoolean("repaired", true);
        tell(p, "玄阴石嵌入阵心，两侧阵纹已接合。补阵完成。");
        describe(p, d);
        return true;
    }
    static boolean claim(ServerPlayer p, CompoundTag d) {
        if (!active(d) || !ready(d) || !p.getMainHandItem().is(Arts.mineral("ward_array"))) return false;
        var reward = new ItemStack(Arts.mineral("abyss_core"));
        var bag = p.getInventory();
        // Explicit slots avoid creative inventory overflow silently voiding a pending reward.
        int target = -1;
        for (int i = 0; i < bag.items.size(); i++) {
            var stack = bag.items.get(i);
            if (stack.isEmpty() && target < 0) target = i;
            if (ItemStack.isSameItemSameComponents(stack, reward) && stack.getCount() < stack.getMaxStackSize()) {
                target = i;
                break;
            }
        }
        if (target < 0) return Arts.tell(p, "背包已满，本轮奖励保留。腾出空位后再持阵盘右击磁石。");
        d.putInt("claimed", d.getInt("round"));
        if (bag.items.get(target).isEmpty()) bag.setItem(target, reward);
        else bag.items.get(target).grow(1);
        bag.setChanged();
        tell(p, "本轮交班完毕，获得归墟晶核 ×1。");
        describe(p, d);
        return true;
    }
}
