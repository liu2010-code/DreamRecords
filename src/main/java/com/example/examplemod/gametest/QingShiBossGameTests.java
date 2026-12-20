package com.example.examplemod.gametest;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.boss.QingShiBoss;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(DreamRecords.MODID)
@PrefixGameTestTemplate(false)
public final class QingShiBossGameTests {
    @GameTest(templateNamespace = "minecraft", template = "empty", timeoutTicks = 120)
    public static void qingShiThreePhaseSealFlow(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var boss = QingShiBoss.TYPE.get().create(level);
        helper.assertTrue(boss != null, "独立青誓实体必须注册");
        var origin = helper.absolutePos(new BlockPos(4, 1, 4));
        boss.moveTo(origin.getX() + .5, origin.getY(), origin.getZ() + .5, 0, 0);
        boss.configure(origin, "test-qingshi");
        level.addFreshEntity(boss);
        boss.setTarget(player);
        boss.addParticipant(player, 1);
        boss.setHealth(boss.getMaxHealth() * 2 / 3 - 1);
        boss.refreshPhase();
        helper.runAfterDelay(10, () -> {
            boss.refreshPhase();
            helper.assertTrue(boss.phase() == 2, "三分之二血量应进入第二阶段");
            helper.assertTrue(level.getEntitiesOfClass(QingShiBoss.QingShiSealNode.class, boss.getBoundingBox().inflate(10)).size() == 3, "第二阶段应生成三个可交互封印节点");
            helper.assertTrue(boss.activateSeal(player, 0) && boss.activateSeal(player, 1) && boss.activateSeal(player, 2), "多人共享的服务端封印交互应可逐枚解除");
            helper.assertTrue(boss.phase() == 3 && boss.animationState().equals("final_resonance"), "三枚封印解除后进入第三阶段并触发动画接口");
            boss.hurt(level.damageSources().playerAttack(player), 300);
            helper.runAfterDelay(2, () -> {
                helper.assertTrue(!boss.isAlive(), "最终阶段应能完成击杀");
                helper.succeed();
            });
        });
    }
}
