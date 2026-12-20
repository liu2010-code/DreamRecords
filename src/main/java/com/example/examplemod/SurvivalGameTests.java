package com.example.examplemod;

import static com.example.examplemod.DreamRecords.*;
import com.example.examplemod.gametest.GameTestPlayers;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class SurvivalGameTests {
    @GameTest(templateNamespace="minecraft",template="empty",batch="survival_tools")
    public static void miningTiers(GameTestHelper h) {
        var p = GameTestPlayers.join(h);
        try {
            p.setGameMode(GameType.SURVIVAL);
            for (var block : java.util.List.of(LING_SOIL, LING_GRASS_BLOCK, RAW_LING_STONE, LING_STONE)) {
                var state = block.get().defaultBlockState();
                boolean soil = block == LING_SOIL || block == LING_GRASS_BLOCK;
                for (var item : java.util.List.of(Items.IRON_PICKAXE, Items.IRON_SHOVEL, Items.DIAMOND_PICKAXE, Items.DIAMOND_SHOVEL)) {
                    p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                    state.attack(h.getLevel(),p.blockPosition(),p);
                    boolean allowed = item == (soil ? Items.DIAMOND_SHOVEL : Items.DIAMOND_PICKAXE);
                    h.assertTrue((state.getDestroyProgress(p,h.getLevel(),p.blockPosition())>0)==allowed, state+" vs "+item);
                }
            }
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="survival_death")
    public static void personalDeathClue(GameTestHelper h) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var p = GameTestPlayers.join(h);
        var other = GameTestPlayers.join(h);
        var players = p.server.getPlayerList();
        var dispatcher = p.server.getCommands().getDispatcher();
        try {
            p.setGameMode(GameType.SURVIVAL);
            var expected = net.minecraft.core.GlobalPos.of(p.level().dimension(), p.blockPosition());
            p.kill();
            p = players.respawn(p,false,Entity.RemovalReason.KILLED);
            h.assertTrue(p.getLastDeathLocation().orElseThrow().equals(expected)
                    && dispatcher.execute("mengxu death", p.createCommandSourceStack())==1,"Death clue missing");
            var profile = p.getGameProfile();
            players.remove(p);
            p = GameTestPlayers.join(h,profile);
            var before = p.position();
            h.assertTrue(p.getLastDeathLocation().orElseThrow().equals(expected)
                    && dispatcher.execute("mengxu death", p.createCommandSourceStack())==1
                    && p.position().equals(before),"Reconnect changed clue or moved player");
            h.assertTrue(other.getLastDeathLocation().isEmpty()
                    && dispatcher.execute("mengxu death", other.createCommandSourceStack())==0,"Cross-player clue");
            h.succeed();
        } finally { players.remove(other); players.remove(p); }
    }
}
