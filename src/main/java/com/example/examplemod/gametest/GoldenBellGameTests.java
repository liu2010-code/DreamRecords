package com.example.examplemod.gametest;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.GoldenBell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(DreamRecords.MODID)
@PrefixGameTestTemplate(false)
public final class GoldenBellGameTests {
    @GameTest(batch = "golden_bell_effects", templateNamespace = "minecraft", template = "ling_grove")
    public static void bellGrantsEffectImmunity(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = GameTestPlayers.join(helper);
        try {
            var center = Vec3.atCenterOf(helper.absolutePos(new BlockPos(7, 8, 7)));
            player.moveTo(center.x, center.y, center.z);
            player.setItemInHand(InteractionHand.MAIN_HAND, DreamRecords.QINGLONG_YANYUEDAO.toStack());
            var bead = DreamRecords.KAIYUAN_PRAYER_BEAD.toStack();
            player.setItemInHand(InteractionHand.OFF_HAND, bead);
            player.swing(InteractionHand.MAIN_HAND);
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200));
            helper.assertTrue(player.hasEffect(MobEffects.WEAKNESS), "Setup must apply blade weakness");
            bead.use(level, player, InteractionHand.OFF_HAND);
            player.swing(InteractionHand.MAIN_HAND);
            helper.assertTrue(!player.hasEffect(MobEffects.WEAKNESS) && player.hasEffect(MobEffects.MOVEMENT_SPEED),
                    "Raising the bell must clear weakness and prevent it on subsequent swings, preserving speed");
            for (var effect : level.registryAccess().registryOrThrow(Registries.MOB_EFFECT).holders().toList()) {
                if (effect.value().getCategory() == MobEffectCategory.HARMFUL) {
                    helper.assertTrue(!player.addEffect(new MobEffectInstance(effect, 100)), "Bell let through " + effect.key());
                }
            }
            player.setHealth(10);
            PotionContents.createItemStack(Items.POTION, Potions.HARMING).finishUsingItem(level, player);
            helper.assertTrue(player.getHealth() == 10, "Drinking instant damage must be blocked");
            var splash = new ThrownPotion(level, center.x, center.y, center.z) {
                void splashOnPlayer() { onHit(new EntityHitResult(player)); }
            };
            splash.setItem(PotionContents.createItemStack(Items.SPLASH_POTION, Potions.HARMING));
            splash.splashOnPlayer();
            helper.assertTrue(player.getHealth() == 10, "Splash instant damage must be blocked");
            var cloud = new AreaEffectCloud(level, center.x, center.y, center.z);
            cloud.setWaitTime(0);
            cloud.setPotionContents(new PotionContents(Potions.HARMING));
            for (int tick = 0; tick < 5; tick++) cloud.tick();
            helper.assertTrue(player.getHealth() == 10, "Lingering instant damage must be blocked");
            PotionContents.createItemStack(Items.POTION, Potions.HEALING).finishUsingItem(level, player);
            helper.assertTrue(player.getHealth() > 10, "Instant healing must still apply");
            bead.use(level, player, InteractionHand.OFF_HAND);
            player.swing(InteractionHand.MAIN_HAND);
            helper.assertTrue(player.getEffect(MobEffects.WEAKNESS).getDuration() == 60, "Lowering the bell must restore 3s weakness");
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(batch = "golden_bell", templateNamespace = "minecraft", template = "ling_grove")
    public static void bellProtectsOnlyWhileToggled(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var level = helper.getLevel();
        var cow = helper.spawnWithNoFreeWill(EntityType.COW, 7, 8, 7);
        player.setPos(cow.position());
        var bead = DreamRecords.KAIYUAN_PRAYER_BEAD.toStack();
        player.setItemInHand(InteractionHand.OFF_HAND, bead);
        bead.use(level, player, InteractionHand.OFF_HAND);
        helper.assertTrue(cow.getBoundingBox().distanceToSqr(player.getEyePosition()) >= Math.pow(GoldenBell.radius(player), 2), "Activation must immediately clear the entire mob hitbox");
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        player.getInventory().setItem(10, bead);
        new ItemStack(Items.MILK_BUCKET).finishUsingItem(level, player);
        var poison = new MobEffectInstance(MobEffects.POISON, 100);
        helper.assertTrue(GoldenBell.active(player) && !player.hurt(level.damageSources().mobAttack(cow), 4), "Milk and stowing the bead must preserve protection");
        helper.assertTrue(!player.addEffect(poison, cow), "Mob poison must be intercepted");
        helper.assertTrue(player.hurt(level.damageSources().fall(), 2), "Environmental damage must still work");
        player.invulnerableTime = 0;
        player.getInventory().setItem(10, ItemStack.EMPTY);
        player.setItemInHand(InteractionHand.MAIN_HAND, bead);
        bead.use(level, player, InteractionHand.MAIN_HAND);
        helper.assertTrue(!GoldenBell.active(player) && player.hurt(level.damageSources().mobAttack(cow), 4) && player.addEffect(poison, cow), "Second use must restore damage and mob effects");
        helper.succeed();
    }

    @GameTest(batch = "golden_bell", templateNamespace = "minecraft", template = "ling_grove")
    public static void playerCanStrikeMobAtShell(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var origin = Vec3.atCenterOf(helper.absolutePos(new BlockPos(7, 8, 7)));
        player.setPos(origin);
        var bead = DreamRecords.KAIYUAN_PRAYER_BEAD.toStack();
        player.setItemInHand(InteractionHand.OFF_HAND, bead);
        for (double reach : new double[] {player.entityInteractionRange(), 5.0}) {
            player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE).setBaseValue(reach);
            var chicken = helper.spawnWithNoFreeWill(EntityType.CHICKEN, 7, 8, 7);
            chicken.setPos(origin.add(1, 0, 1));
            bead.use(level, player, InteractionHand.OFF_HAND);
            var eye = player.getEyePosition();
            var box = chicken.getBoundingBox();
            double distance = Math.sqrt(box.distanceToSqr(eye));
            helper.assertTrue(distance >= reach - .26 && player.canInteractWithEntity(chicken, 0),
                    "Repelled target must stop near the current reach and inside attack range");
            var aim = box.getCenter().subtract(eye).normalize();
            helper.assertTrue(box.clip(eye, eye.add(aim.scale(reach))).isPresent(), "Aiming at the target must hit its box");
            float health = chicken.getHealth();
            player.attack(chicken);
            helper.assertTrue(GoldenBell.active(player) && chicken.getHealth() < health, "Melee must deal damage with the bell raised");
            bead.use(level, player, InteractionHand.OFF_HAND);
            chicken.discard();
        }
        helper.succeed();
    }

    @GameTest(batch = "golden_bell", templateNamespace = "minecraft", template = "ling_grove")
    public static void bellBlocksIncomingMovementAndEmitsLight(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = GameTestPlayers.join(helper);
        player.setGameMode(GameType.SURVIVAL);
        Vec3 origin = Vec3.atCenterOf(helper.absolutePos(new BlockPos(7, 8, 7)));
        player.moveTo(origin.x, origin.y, origin.z);
        player.setNoGravity(true);
        var center = player.getEyePosition();
        double radius = GoldenBell.radius(player);
        BlockPos edge = BlockPos.containing(center).above((int) Math.round(radius));
        int baseline = level.getBrightness(LightLayer.BLOCK, edge);
        var bead = DreamRecords.KAIYUAN_PRAYER_BEAD.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, bead);
        bead.use(level, player, InteractionHand.MAIN_HAND);
        var cow = helper.spawnWithNoFreeWill(EntityType.COW, 7, 15, 7);
        cow.setNoGravity(true);
        cow.setPos(center.add(0, 6, 0));
        cow.move(MoverType.SELF, new Vec3(0, -12, 0));
        helper.assertTrue(cow.getBoundingBox().minY >= center.y + radius - .001, "A fast descending mob must stop above the shell");
        var arrow = EntityType.ARROW.create(level);
        arrow.setOwner(cow);
        arrow.setPos(center.add(7, 0, 0));
        arrow.setDeltaMovement(-12, 0, 0);
        level.addFreshEntity(arrow);
        helper.startSequence().thenIdle(4).thenExecute(() -> {
            helper.assertTrue(arrow.isRemoved(), "A fast arrow must hit the shell before reaching the player");
            helper.assertTrue(level.getBrightness(LightLayer.BLOCK, edge) == 7
                    && level.getBrightness(LightLayer.BLOCK, edge.above()) == 6, "Shell light must emit level 7 and attenuate");
            bead.use(level, player, InteractionHand.MAIN_HAND);
        }).thenIdle(3).thenExecute(() -> {
            helper.assertTrue(level.getBrightness(LightLayer.BLOCK, edge) == baseline, "Turning off must remove the dynamic light");
            level.getServer().getPlayerList().remove(player);
        }).thenSucceed();
    }
}
