package com.example.examplemod.arts;

import static com.example.examplemod.DreamRecords.MODID;
import com.example.examplemod.gametest.GameTestPlayers;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.quest.ArtCommission;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class ArtsGameTests {
    @GameTest(templateNamespace="minecraft", template="empty", batch="arts")
    public static void brewAndConsume(GameTestHelper h) {
        var p = GameTestPlayers.dreamFixture(h);
        try {
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            var pos = h.absolutePos(new BlockPos(1,2,1));
            p.level().setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLOW_BERRIES));
            p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Arts.mineral("wood_jade")));
            h.assertFalse(Alchemy.brew(p, pos), "Unheated furnace worked");
            p.level().setBlockAndUpdate(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
            h.assertFalse(Alchemy.brew(p, pos), "Rank gate bypassed");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SWEET_BERRIES));
            Cultivation.restoreQi(p, 3);
            h.assertTrue(Alchemy.brew(p, pos) && p.getOffhandItem().isEmpty(), "Ingredients not converted");
            var pill = p.getInventory().items.stream().filter(s -> s.is(Arts.mineral("spring_elixir"))).findFirst().orElseThrow();
            p.setItemInHand(InteractionHand.MAIN_HAND, pill);
            pill.use(p.level(), p, InteractionHand.MAIN_HAND);
            h.assertTrue(p.getEffect(net.minecraft.world.effect.MobEffects.REGENERATION).getDuration() == 320, "Lost refined grade");
            h.assertFalse(ArtCommission.ALCHEMY.complete(p), "Duplicate commission reward");
            Cultivation.awardExperience(p, 10000);
            Cultivation.restoreQi(p, 100);
            Cultivation.breakthrough(p);
            Cultivation.restoreQi(p, 100);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLOW_BERRIES));
            p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Arts.mineral("raw_wood_jade")));
            h.assertTrue(Alchemy.brew(p, pos), "Qi formula unavailable after breakthrough");
            var qiPill = p.getInventory().items.stream().filter(s -> s.is(Arts.mineral("spring_elixir"))).findFirst().orElseThrow();
            Cultivation.spendQi(p, Cultivation.get(p).qi());
            p.setItemInHand(InteractionHand.MAIN_HAND, qiPill);
            qiPill.use(p.level(), p, InteractionHand.MAIN_HAND);
            h.assertTrue(Cultivation.get(p).qi() == 8, "Common qi elixir did not restore eight qi");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft", template="empty", batch="ore_quality")
    public static void exceptionalCauldronMedicine(GameTestHelper h) {
        var p = GameTestPlayers.join(h);
        try {
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            var pos = h.absolutePos(new BlockPos(1, 2, 1));
            p.level().setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
            p.level().setBlockAndUpdate(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SWEET_BERRIES));
            p.setItemInHand(InteractionHand.OFF_HAND, com.example.examplemod.mineral.OreQuality.mark(
                    new ItemStack(Arts.mineral("wood_jade")), 3, false));
            Cultivation.restoreQi(p, 3);
            h.assertTrue(Alchemy.brew(p, pos), "Cauldron rejected exceptional jade");
            var pill = p.getInventory().items.stream().filter(s -> s.is(Arts.mineral("spring_elixir"))).findFirst().orElseThrow();
            p.setItemInHand(InteractionHand.MAIN_HAND, pill);
            pill.use(p.level(), p, InteractionHand.MAIN_HAND);
            h.assertTrue(p.getEffect(net.minecraft.world.effect.MobEffects.REGENERATION).getDuration() == 400,
                    "Expected 320 base ticks with a 25% material bonus");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft", template="empty", batch="arts")
    public static void wolfContractAndCombat(GameTestHelper h) {
        var p = GameTestPlayers.join(h);
        var rival = GameTestPlayers.join(h);
        var wolf = h.spawn(net.minecraft.world.entity.EntityType.WOLF, 1, 1, 1);
        var mob = h.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 1, 1);
        try {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LEAD));
            h.assertTrue(SpiritBeasts.handle(p, wolf) && wolf.getLeashHolder() == p, "Capture failed");
            rival.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Arts.mineral("wood_jade")));
            h.assertFalse(SpiritBeasts.handle(rival, wolf), "Rival stole the contract");
            Cultivation.restoreQi(p, 4);
            p.setItemInHand(InteractionHand.MAIN_HAND, rival.getMainHandItem().copy());
            h.assertTrue(SpiritBeasts.handle(p, wolf) && wolf.isOwnedBy(p), "Taming failed");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SWEET_BERRIES, 2));
            h.assertTrue(SpiritBeasts.handle(p, wolf) && SpiritBeasts.handle(p, wolf), "Training failed");
            mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);
            for (var slot : net.minecraft.world.entity.EquipmentSlot.values())
                if (slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR) mob.setItemSlot(slot, ItemStack.EMPTY);
            float health = mob.getHealth();
            mob.hurt(p.damageSources().mobAttack(wolf), 2);
            h.assertTrue(mob.getHealth() <= health - 3.5f, "Missing trained attack");
            h.succeed();
        } finally { wolf.discard(); mob.discard(); p.server.getPlayerList().remove(rival); p.server.getPlayerList().remove(p); }
    }


    @GameTest(templateNamespace="minecraft", template="empty", batch="arts")
    public static void qualityFormationDuration(GameTestHelper h) {
        var p = GameTestPlayers.join(h);
        try {
            var anchor = h.absolutePos(new BlockPos(1, 1, 1));
            p.serverLevel().setBlockAndUpdate(anchor, Blocks.LODESTONE.defaultBlockState());
            p.teleportTo(anchor.getX()+.5, anchor.getY()+1, anchor.getZ()+.5);
            var materials = new java.util.ArrayList<ItemStack>();
            for (var id : java.util.List.of("ruin_iron", "yin_stone", "cloudstone"))
                materials.add(com.example.examplemod.mineral.OreQuality.mark(new ItemStack(Arts.mineral(id)), 2, true));
            materials.add(new ItemStack(Items.QUARTZ));
            var input = net.minecraft.world.item.crafting.CraftingInput.of(2, 2, materials);
            var disk = p.level().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, p.level())
                    .orElseThrow().value().assemble(input, p.registryAccess());
            p.setItemInHand(InteractionHand.MAIN_HAND, disk);
            Cultivation.restoreQi(p, 10);
            h.assertTrue(Formations.activate(p, Formations.Mode.GUARD), "Formation rejected");
            h.assertTrue(com.example.examplemod.heritage.Journal.pages(p).getCompound("FieldArray").getLong("until")
                    - p.level().getGameTime() == 2784, "Actual formation duration");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft", template="empty", batch="arts")
    public static void fourFormations(GameTestHelper h) {
        var p = GameTestPlayers.dreamFixture(h);
        var mob = h.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 2, 1);
        try {
            var a = h.absolutePos(new BlockPos(1,1,1));
            var b = a.east(4);
            var level = p.serverLevel();
            for (var anchor : java.util.List.of(a,b)) {
                level.setBlockAndUpdate(anchor, Blocks.LODESTONE.defaultBlockState());
                level.setBlockAndUpdate(anchor.above(), Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(anchor.above(2), Blocks.AIR.defaultBlockState());
            }
            p.teleportTo(a.getX()+.5, a.getY()+1, a.getZ()+.5);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Arts.mineral("ward_array")));
            for (var mode : java.util.List.of(Formations.Mode.ATTACK, Formations.Mode.GUARD, Formations.Mode.GATHER)) {
                Cultivation.restoreQi(p, 100);
                h.assertTrue(Formations.activate(p, mode), "Failed to deploy " + mode);
                p.setShiftKeyDown(true);
                p.setOnGround(true);
                long xp = Cultivation.get(p).experience();
                Formations.pulse(p);
                if (mode == Formations.Mode.ATTACK) h.assertTrue(mob.getHealth() < mob.getMaxHealth(), "Attack missed");
                if (mode == Formations.Mode.GUARD) h.assertTrue(p.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE), "Guard missing");
                if (mode == Formations.Mode.GATHER) h.assertTrue(Cultivation.get(p).experience() > xp, "No practice");
            }
            Cultivation.awardExperience(p, 10000);
            Cultivation.restoreQi(p, 100);
            Cultivation.breakthrough(p);
            h.assertTrue(Formations.activate(p, Formations.Mode.LINK), "First anchor failed");
            p.teleportTo(b.getX()+.5, b.getY()+1, b.getZ()+.5);
            h.assertTrue(Formations.activate(p, Formations.Mode.LINK), "Second anchor failed");
            level.setBlockAndUpdate(a.above(), Blocks.STONE.defaultBlockState());
            int qi = Cultivation.get(p).qi();
            h.assertFalse(Formations.activate(p, Formations.Mode.TRAVEL), "Obstructed arrival");
            h.assertTrue(Cultivation.get(p).qi() == qi, "Failed trip spent qi");
            level.setBlockAndUpdate(a.above(), Blocks.AIR.defaultBlockState());
            mob.discard();
            Cultivation.restoreQi(p, 100);
            h.assertTrue(Formations.activate(p, Formations.Mode.TRAVEL) && p.blockPosition().equals(a.above()), "Travel failed");
            h.succeed();
        } finally { mob.discard(); p.server.getPlayerList().remove(p); }
    }


    @GameTest(templateNamespace="minecraft", template="empty", batch="arts")
    public static void privateAbode(GameTestHelper h) {
        var p = GameTestPlayers.join(h);
        var rival = GameTestPlayers.join(h);
        try {
            var pos = h.absolutePos(new BlockPos(1,1,1));
            var level = p.serverLevel();
            level.setBlockAndUpdate(pos, Blocks.LODESTONE.defaultBlockState());
            for (var occupant : java.util.List.of(p,rival)) {
                occupant.teleportTo(pos.getX()+.5, pos.getY()+1, pos.getZ()+.5);
                occupant.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Arts.mineral("wood_jade")));
            }
            h.assertTrue(Abodes.claim(p) && !Abodes.claim(rival), "Overlapping claims");
            h.assertTrue(Abodes.foreign(rival,pos) && !Abodes.open(rival), "Rival accessed a home");
            int base = Abodes.practice(p);
            level.setBlockAndUpdate(pos.east().above(), Blocks.POTTED_FERN.defaultBlockState());
            h.assertTrue(base > 0 && Abodes.practice(p) == base + 1 && Abodes.practice(rival) == 0, "Decoration bonus");
            h.assertTrue(Abodes.open(p), "Vault did not open");
            p.containerMenu.getSlot(0).set(new ItemStack(Items.EMERALD, 7));
            p.closeContainer();
            level.removeBlock(pos, false);
            h.assertFalse(Abodes.open(p), "Destroyed anchor still works");
            level.setBlockAndUpdate(pos, Blocks.LODESTONE.defaultBlockState());
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Arts.mineral("wood_jade")));
            h.assertTrue(Abodes.claim(p) && Abodes.open(p) && p.containerMenu.getSlot(0).getItem().getCount()==7, "Moving lost vault");
            h.succeed();
        } finally { p.closeContainer(); p.server.getPlayerList().remove(rival); p.server.getPlayerList().remove(p); }
    }


    @GameTest(templateNamespace="minecraft", template="empty", batch="arts")
    public static void plantHarvestAndCraft(GameTestHelper h) {
        var p = GameTestPlayers.join(h);
        try {
            var level = h.getLevel();
            var soil = h.absolutePos(new BlockPos(1,1,1));
            level.setBlockAndUpdate(soil, Blocks.FARMLAND.defaultBlockState());
            level.setBlockAndUpdate(soil.above(), Blocks.AIR.defaultBlockState());
            var herb = Arts.mineral("seven_leaf");
            var crop = com.example.examplemod.exploration.ExpeditionItems.plant(com.example.examplemod.exploration.Sanctuary.GROVE);
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(herb));
            var hit = new net.minecraft.world.phys.BlockHitResult(soil.getCenter(), net.minecraft.core.Direction.UP, soil, false);
            var context = new net.minecraft.world.item.context.UseOnContext(p,InteractionHand.MAIN_HAND,hit);
            p.getMainHandItem().useOn(context);
            var plot = soil.above();
            h.assertTrue(level.getBlockState(plot).is(crop), "Seed did not plant on farmland");
            var ripe = com.example.examplemod.exploration.MedicinePatch.RIPE;
            var random = net.minecraft.util.RandomSource.create(37);
            for (int i=0; i<100 && !level.getBlockState(plot).getValue(ripe); i++)
                level.getBlockState(plot).randomTick(level, plot, random);
            h.assertTrue(level.getBlockState(plot).getValue(ripe), "Crop did not grow");
            level.getBlockState(plot).useWithoutItem(level,p,hit.withPosition(plot));
            h.assertTrue(!level.getBlockState(plot).getValue(ripe) && !level.getEntitiesOfClass(
                    net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(plot).inflate(1),
                    e -> e.getItem().is(herb)).isEmpty(), "No harvest");
            var input = net.minecraft.world.item.crafting.CraftingInput.of(3,1,java.util.List.of(
                    new ItemStack(herb),new ItemStack(herb),new ItemStack(Arts.mineral("raw_wood_jade"))));
            var recipe = level.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,level).orElseThrow();
            h.assertTrue(recipe.value().assemble(input,level.registryAccess()).is(Arts.mineral("elixir_binder")), "Binder recipe");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

}
