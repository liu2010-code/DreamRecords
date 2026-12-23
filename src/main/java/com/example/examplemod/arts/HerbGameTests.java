package com.example.examplemod.arts;

import static com.example.examplemod.arts.SpiritHerbs.Herb.*;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.gametest.GameTestPlayers;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("dreamrecords")
@PrefixGameTestTemplate(false)
public final class HerbGameTests {
    @GameTest(templateNamespace="minecraft", template="empty", batch="arts")
    public static void pillGatesAndJade(GameTestHelper h) {
        var p = GameTestPlayers.dreamFixture(h);
        try {
            p.setGameMode(GameType.SURVIVAL);
            var furnace = PillFurnace.FURNACES.getFirst().get();
            var hand = InteractionHand.MAIN_HAND;
            p.setItemInHand(hand,new ItemStack(CHAOS_RIFT.medicine.get()));
            p.getMainHandItem().use(p.level(),p,hand);
            h.assertTrue(!p.hasEffect(MobEffects.DAMAGE_BOOST) && !p.getMainHandItem().isEmpty(),"High pill bypass");
            p.setItemInHand(hand,new ItemStack(MIST_MEADOW.crop.get(),9));
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Arts.mineral("elixir_binder")));
            Cultivation.restoreQi(p,1000);
            int qi = Cultivation.get(p).qi();
            h.assertFalse(furnace.brew(p),"Liquid recipe gave a pill");
            h.assertTrue(p.getMainHandItem().getCount()==9 && !p.getOffhandItem().isEmpty() && Cultivation.get(p).qi()==qi,"Charged for missing bottle");
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(PillFurnace.bottle.get()));
            Cultivation.restoreQi(p,1000);
            h.assertFalse(furnace.brew(p),"Brew without binder");
            p.getInventory().add(new ItemStack(Arts.mineral("elixir_binder")));
            h.assertFalse(PillFurnace.FURNACES.getLast().get().brew(p),"Furnace bypass");
            h.assertTrue(furnace.brew(p) && p.getOffhandItem().isEmpty(),"Bottle not filled");
            var drink=p.getInventory().items.stream().filter(s -> s.is(MIST_MEADOW.medicine.get())).findFirst().orElseThrow();
            var empty=drink.finishUsingItem(p.level(),p);
            h.assertTrue(empty.is(PillFurnace.bottle.get()) && p.hasEffect(MobEffects.MOVEMENT_SPEED),"Bottle not returned");
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Arts.mineral("wood_jade")));
            Cultivation.restoreQi(p,1000);
            h.assertTrue(furnace.brew(p),"Advance recipe");
            Cultivation.restoreQi(p,1000);
            var pill=p.getInventory().items.stream().filter(s -> s.is(PillFurnace.ADVANCE.getFirst().get())).findFirst().orElseThrow();
            p.setItemInHand(hand,pill);
            pill.use(p.level(),p,hand);
            h.assertTrue(Cultivation.get(p).rank().index()==1 && pill.isEmpty(),"No permanent advance");
            Cultivation.restoreQi(p,1000);
            Cultivation.awardExperience(p,10000);
            Cultivation.breakthrough(p);
            Cultivation.restoreQi(p,1000);
            Cultivation.breakthrough(p);
            Cultivation.restoreQi(p,1000);
            h.assertTrue(Cultivation.get(p).rank().index()==3,"Expected Foundation");
            var next=PillFurnace.FURNACES.get(1).get();
            p.setItemInHand(hand,new ItemStack(PINE_RIDGE.crop.get()));
            p.setItemInHand(InteractionHand.OFF_HAND,empty);
            p.getInventory().add(new ItemStack(Arts.mineral("elixir_binder")));
            h.assertFalse(next.brew(p),"Pill recipe gave liquid");
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Arts.mineral("elixir_binder")));
            h.assertTrue(next.brew(p),"Pill recipe failed");
            h.assertTrue(p.getInventory().items.stream().anyMatch(s -> s.is(PINE_RIDGE.medicine.get())),"No pill");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft", template="empty", batch="arts")
    public static void specialBeds(GameTestHelper h) {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(1,1,1));
        for (var soil : SpiritHerbs.Soil.values())
            h.assertTrue(Block.getDrops(soil.block.get().defaultBlockState(),level,pos,null).isEmpty(),"Bed drops");
        level.setBlockAndUpdate(pos,MIST_MEADOW.soil.block.get().defaultBlockState());
        level.setBlockAndUpdate(pos.above(),MIST_MEADOW.ripe());
        h.assertTrue(Block.getDrops(MIST_MEADOW.ripe(),level,pos.above(),null).size()==1,"Missing ripe loot");
        level.setBlockAndUpdate(pos,CHAOS_RIFT.soil.block.get().defaultBlockState());
        h.runAfterDelay(45,()->{
            h.assertFalse(level.getBlockState(pos.above()).is(MIST_MEADOW.crop.get()),"Wrong soil survived");
            h.succeed();
        });
    }
}
