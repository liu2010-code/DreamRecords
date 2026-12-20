package com.example.examplemod.gametest;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.boss.KaiyuanBoss;
import com.example.examplemod.boss.QingHuiBoss;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(DreamRecords.MODID)
@PrefixGameTestTemplate(false)
public final class ArtifactSpiritPuzzleGameTests {
    @GameTest(templateNamespace = "minecraft", template = "ling_grove")
    public static void lotusNodesRequireOrder(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var boss = KaiyuanBoss.TYPE.get().create(level);
        helper.assertTrue(boss != null, "莲华实体应可生成");
        var origin = helper.absolutePos(new BlockPos(7, 4, 7));
        boss.moveTo(origin.getX() + .5, origin.getY(), origin.getZ() + .5, 0, 0);
        boss.configure(origin, "test-lotus");
        level.addFreshEntity(boss);

        boss.setHealth(boss.getMaxHealth() * .6f);
        boss.refreshPhase();
        helper.assertTrue(boss.phase() == 2, "莲华应进入第二阶段");
        boss.setHealth(boss.getMaxHealth() * .3f);
        boss.refreshPhase();
        helper.assertTrue(boss.phase() == 3 && boss.nodes() == 0, "莲华应进入结阵阶段");
        helper.assertTrue(level.getEntitiesOfClass(KaiyuanBoss.KaiyuanLotusNode.class,
                boss.getBoundingBox().inflate(8)).size() == 4, "结阵应生成四个莲花节点");
        helper.assertTrue(!boss.activateNode(player, 1) && boss.nodes() == 0, "错序激活不应推进结阵");
        for (int i = 0; i < 4; i++) {
            helper.assertTrue(boss.activateNode(player, i), "应允许按顺序激活节点 " + i);
        }
        helper.assertTrue(boss.nodes() == 15 && !boss.activateNode(player, 3), "全部节点只能各激活一次");
        boss.discard();
        helper.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "ling_grove")
    public static void fourMirrorsOpenFinalPhase(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var boss = QingHuiBoss.TYPE.get().create(level);
        helper.assertTrue(boss != null, "清辉实体应可生成");
        var origin = helper.absolutePos(new BlockPos(7, 4, 7));
        boss.moveTo(origin.getX() + .5, origin.getY(), origin.getZ() + .5, 0, 0);
        boss.configure(origin, "test-mirrors");
        level.addFreshEntity(boss);

        helper.assertTrue(!boss.rotateMirror(player, 0), "第一阶段尚不能旋转镜面");
        boss.setHealth(boss.getMaxHealth() * .6f);
        boss.refreshPhase();
        helper.assertTrue(boss.phase() == 2, "清辉应进入镜面阶段");
        helper.assertTrue(level.getEntitiesOfClass(QingHuiBoss.QingHuiMirror.class,
                boss.getBoundingBox().inflate(9)).size() == 4, "镜面阶段应生成四面镜子");
        helper.assertTrue(boss.rotateMirror(player, 0) && boss.rotateMirror(player, 0) && boss.mirrors() == 0,
                "两次旋转应还原同一面镜子");
        for (int i = 0; i < 4; i++) {
            helper.assertTrue(boss.rotateMirror(player, i), "应允许旋转镜面 " + i);
        }
        helper.assertTrue(boss.phase() == 3 && boss.mirrors() == 15 && !boss.rotateMirror(player, 0),
                "四镜对齐后应进入最终阶段");
        boss.discard();
        helper.succeed();
    }
}
