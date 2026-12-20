package com.example.examplemod.gametest;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.boss.MingJiBoss;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(DreamRecords.MODID)
@PrefixGameTestTemplate(false)
public final class MingJiBossGameTests {
    @GameTest(templateNamespace = "minecraft", template = "empty", timeoutTicks = 160)
    public static void mingJiServerLampPuzzle(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        MingJiBoss boss = MingJiBoss.TYPE.get().create(level);
        helper.assertTrue(boss != null, "明寂独立实体必须注册");
        BlockPos origin = helper.absolutePos(new BlockPos(4, 1, 4));
        boss.moveTo(origin.getX() + .5, origin.getY(), origin.getZ() + .5, 0, 0);
        boss.configure(origin, "test-mingji");
        level.addFreshEntity(boss);
        boss.setTarget(player);
        boss.addParticipant(player, 1);
        helper.assertTrue(boss.interactLamp(player, 0) && boss.lampMask() == 1, "第一阶段灯火状态必须由服务端共享");
        boss.hurt(level.damageSources().playerAttack(player), 400);
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(boss.phase() == 2, "血量阈值应进入影迹回廊");
            helper.assertTrue(boss.interactLamp(player, 0) && boss.interactLamp(player, 2) && boss.interactLamp(player, 4) && boss.interactLamp(player, 1), "固定灯火路线应可由多人共同推进");
            boss.hurt(level.damageSources().playerAttack(player), 800);
            helper.runAfterDelay(2, () -> {
                helper.assertTrue(boss.phase() == 3, "应进入归明之环");
                for (int i = 0; i < 6; i++) helper.assertTrue(boss.interactLamp(player, i), "环阵灯火交互失败 " + i);
                helper.assertTrue(boss.ringMask() == 63, "六灯环阵完成后解除最终防护");
                helper.succeed();
            });
        });
    }
}

