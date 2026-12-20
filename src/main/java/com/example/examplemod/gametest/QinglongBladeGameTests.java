package com.example.examplemod.gametest;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.QinglongBladeItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(DreamRecords.MODID)
@PrefixGameTestTemplate(false)
public final class QinglongBladeGameTests {
    @GameTest(templateNamespace = "minecraft", template = "ling_grove")
    public static void chargedBladeSweepsAtZeroExperience(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, DreamRecords.QINGLONG_YANYUEDAO.toStack());
        for (int tick = 0; tick < 12; tick++) player.tick();
        player.setPos(helper.absoluteVec(new Vec3(7.5, 8, 4.5)));
        player.setOnGround(true);
        var target = helper.spawnWithNoFreeWill(EntityType.COW, 7, 8, 7);
        var nearby = helper.spawnWithNoFreeWill(EntityType.COW, 9, 8, 7);
        var distant = helper.spawnWithNoFreeWill(EntityType.COW, 11, 8, 7);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(80);
        target.setHealth(65);
        helper.assertTrue(player.getAttributeValue(Attributes.ATTACK_DAMAGE) == 30, "Equipped blade must give 30 attack damage");
        player.attack(target);
        helper.assertTrue(target.getHealth() == 35 && nearby.getHealth() < nearby.getMaxHealth(), "Zero-XP charged hit should deal 30 to the primary target and sweep nearby foes");
        helper.assertTrue(distant.getHealth() == distant.getMaxHealth(), "Sweep must stop outside the blade's area");
        helper.assertTrue(player.totalExperience == 0 && player.hasEffect(MobEffects.WEAKNESS), "A hit should apply Weakness without XP");
        helper.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "ling_grove")
    public static void kaitianAxeHitsForTwentyWithoutPayment(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, DreamRecords.KAITIAN_AXE.toStack());
        var cow = helper.spawnWithNoFreeWill(EntityType.COW, 7, 8, 7);
        cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(80);
        cow.setHealth(80);
        for (int xp : new int[]{0, 96}) {
            player.giveExperiencePoints(xp);
            for (int tick = 0; tick < 12; tick++) player.tick();
            player.setOnGround(true);
            cow.invulnerableTime = 0;
            float before = cow.getHealth();
            helper.assertTrue(player.getAttributeValue(Attributes.ATTACK_DAMAGE) == 20, "Equipped axe must give 20 total damage");
            player.swing(InteractionHand.MAIN_HAND);
            player.attack(cow);
            helper.assertTrue(cow.getHealth() == before - 20, "Charged axe hit must deal 20 damage at either health level");
            helper.assertTrue(player.totalExperience == xp && !player.hasEffect(MobEffects.WEAKNESS), "Axe attack must be free of XP and Weakness costs");
            helper.assertTrue(cow.hasEffect(QinglongBladeItem.ARMOR_REND), "Axe should still rend armor");
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "ling_grove", timeoutTicks = 130)
    public static void qinglongHitAndMiss(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var blade = DreamRecords.QINGLONG_YANYUEDAO.toStack();
        double originalReach = player.entityInteractionRange();
        player.setItemInHand(InteractionHand.MAIN_HAND, blade);
        player.tick();
        helper.assertTrue(player.entityInteractionRange() == originalReach * 2, "Blade must double entity interaction range");
        var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var unbreaking = enchantments.getOrThrow(Enchantments.UNBREAKING);
        helper.assertTrue(blade.getMaxDamage() == Items.NETHERITE_SWORD.getDefaultInstance().getMaxDamage()
                && blade.getEnchantmentLevel(unbreaking) == 3 && blade.getAllEnchantments(enchantments).getLevel(unbreaking) == 3,
                "A fresh blade must have netherite durability and effective Unbreaking III");
        helper.assertTrue(player.getAttributeValue(Attributes.ATTACK_SPEED) == 2, "Attack speed must be 2");
        helper.assertTrue(level.getRecipeManager().getRecipes().stream().noneMatch(recipe -> recipe.value()
                .getResultItem(level.registryAccess()).is(blade.getItem())), "Blade must have no recipe");
        player.giveExperiencePoints(96);
        player.swing(InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getEffect(MobEffects.WEAKNESS).getDuration() == 60 && player.totalExperience == 96,
                "An empty swing must apply three seconds of Weakness without charging experience");
        var cow = helper.spawnWithNoFreeWill(EntityType.COW, 7, 8, 7);
        cow.getAttribute(Attributes.ARMOR).setBaseValue(20);
        cow.setNoGravity(true);
        cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(80);
        cow.setHealth(80);
        cow.setInvulnerable(true);
        player.attack(cow);
        helper.assertTrue(player.totalExperience == 96 && !cow.hasEffect(QinglongBladeItem.ARMOR_REND), "Rejected hits must be free");
        cow.setInvulnerable(false);
        for (int tick = 0; tick < 12; tick++) player.tick();
        player.attack(cow);
        helper.assertTrue(cow.getHealth() < 80 && cow.isAlive() && cow.getArmorValue() == 15, "Blade should damage and rend an armored target");
        helper.assertTrue(cow.getEffect(QinglongBladeItem.ARMOR_REND).getDuration() == 100 && player.totalExperience == 96,
                "A landed hit must rend armor for 100 ticks and preserve experience");
        player.attack(cow);
        helper.assertTrue(player.totalExperience == 96, "A repeated strike must also be free");
        helper.runAfterDelay(101, () -> {
            helper.assertTrue(cow.getArmorValue() == 20 && !cow.hasEffect(QinglongBladeItem.ARMOR_REND), "Armor must recover. armor=" + cow.getArmorValue() + " effect=" + cow.getEffect(QinglongBladeItem.ARMOR_REND) + " alive=" + cow.isAlive() + " ticks=" + cow.tickCount);
            helper.succeed();
        });
    }
}
