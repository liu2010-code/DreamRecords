package com.example.examplemod.cultivation;

import static com.example.examplemod.DreamRecords.*;

import com.example.examplemod.technique.Technique;
import com.example.examplemod.technique.Techniques;
import com.example.examplemod.technique.TechniqueVisuals;
import java.util.function.Supplier;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = MODID)
public final class RealmCombat {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final Supplier<EntityType<SwordFlight>> FLIGHT = ENTITIES.register("sword_flight", () ->
            EntityType.Builder.<SwordFlight>of(SwordFlight::new, MobCategory.MISC).sized(.65F,.16F).noSave()
                    .clientTrackingRange(12).updateInterval(1).build("sword_flight"));
    public static final Supplier<EntityType<RealmGuardian>> GUARDIAN = ENTITIES.register("realm_guardian", () ->
            EntityType.Builder.<RealmGuardian>of(RealmGuardian::new,MobCategory.MONSTER).sized(.65F,1.98F)
                    .clientTrackingRange(10).build("realm_guardian"));
    public static final DeferredItem<SwordItem> FLYING_SWORD = ITEMS.register("jade_flying_sword", () -> new SpiritSword(false));
    public static final DeferredItem<SwordItem> WARD_SWORD = ITEMS.register("guardian_sword", () -> new SpiritSword(true));
    public static final Supplier<SimpleParticleType> RITUAL_SPARK = TechniqueVisuals.PARTICLES.register("ritual_rune", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> WARD_SPARK = TechniqueVisuals.PARTICLES.register("ward_pulse", () -> new SimpleParticleType(false));
    private static final Supplier<AttachmentType<Long>> PARRY = Cultivation.ATTACHMENTS.register("spirit_parry",
            () -> AttachmentType.builder(() -> -1L).build());
    static final Supplier<AttachmentType<Long>> DASH_READY = Cultivation.ATTACHMENTS.register("sword_dash_ready",
            () -> AttachmentType.builder(() -> 0L).serialize(com.mojang.serialization.Codec.LONG).copyOnDeath().build());

    public static void register(IEventBus bus) {
        BreakthroughRitual.register();
        ENTITIES.register(bus);
        bus.addListener((EntityAttributeCreationEvent event) -> event.put(GUARDIAN.get(), Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 126).add(Attributes.MOVEMENT_SPEED,.31).add(Attributes.ATTACK_DAMAGE,5).add(Attributes.ARMOR, 3)
                .add(Attributes.FOLLOW_RANGE,32).build()));
    }

    public static void ring(ServerLevel world, Vec3 center, double radius, SimpleParticleType particle) {
        for (int i = 0; i < 28; i++) {
            double a = i * Math.PI / 14;
            world.sendParticles(particle, center.x + Math.cos(a)*radius, center.y+.18, center.z + Math.sin(a)*radius, 1,0,0,0,0);
        }
    }

    private static final class SpiritSword extends SwordItem {
        final boolean ward;
        SpiritSword(boolean ward) {
            super(Tiers.DIAMOND, new Item.Properties().attributes(SwordItem.createAttributes(Tiers.DIAMOND, ward ? 5 : 3,-2.4F)));
            this.ward = ward;
        }
        @Override public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, java.util.List<Component> lines,
                                              net.minecraft.world.item.TooltipFlag flag) {
            super.appendHoverText(stack, ctx, lines, flag);
            lines.add(RealmRules.minimum(1));
            lines.add(Component.translatable(ward ? "guardian.sword_tip" : "flight.tip"));
            if (!ward) lines.add(Component.translatable("guardian.summon_tip"));
        }
        @Override public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
            var stack = player.getItemInHand(hand);
            if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.success(stack);
            if (!RealmRules.require(p, 1)) return InteractionResultHolder.fail(stack);
            boolean success;
            if (ward) {
                success = !p.getCooldowns().isOnCooldown(this) && Cultivation.spendQi(p,4);
                if (success) {
                    p.setData(PARRY, p.server.overworld().getGameTime()+8);
                    p.getCooldowns().addCooldown(this,36);
                    ring(p.serverLevel(),p.position(),1,WARD_SPARK.get());
                }
            } else if (p.isShiftKeyDown() && p.getVehicle() == null && p.getOffhandItem().is(Items.AMETHYST_SHARD)
                    && world.getBlockState(p.blockPosition().below()).is(Blocks.CHISELED_STONE_BRICKS)) success = summon(p);
            else success = SwordFlight.toggle(p);
            return success ? InteractionResultHolder.consume(stack) : InteractionResultHolder.fail(stack);
        }
    }

    private static boolean summon(ServerPlayer p) {
        var world = p.serverLevel();
        if (world.getDifficulty() == Difficulty.PEACEFUL || p.isSpectator() || !p.isAlive()
                || !world.getEntitiesOfClass(RealmGuardian.class, p.getBoundingBox().inflate(32)).isEmpty()) return false;
        var pos = p.blockPosition().relative(p.getDirection(),3);
        var guardian = GUARDIAN.get().create(world);
        if (guardian == null) return false;
        guardian.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,p.getYRot()+180,0);
        if (!world.getWorldBorder().isWithinBounds(guardian.getBoundingBox()) || !world.noCollision(guardian)
                || !world.getBlockState(pos.below()).isFaceSturdy(world,pos.below(),net.minecraft.core.Direction.UP)
                || !world.addFreshEntity(guardian)) return false;
        p.getOffhandItem().consume(1,p);
        guardian.setTarget(p);
        return true;
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void swordStrike(LivingIncomingDamageEvent event) {
        var source = event.getSource();
        if (!(source.getDirectEntity() instanceof ServerPlayer p) || source.getEntity() != p
                || !source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)
                || !(p.getMainHandItem().getItem() instanceof SpiritSword)) return;
        if (!RealmRules.require(p, 1) || RealmRules.tier(event.getEntity()) > 1) event.setCanceled(true);
    }

    @SubscribeEvent public static void parry(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.isHolding(WARD_SWORD.get()) || !p.hasData(PARRY)
                || p.getData(PARRY) < p.server.overworld().getGameTime()
                || !(event.getSource().getDirectEntity() instanceof net.minecraft.world.entity.LivingEntity attacker)
                || attacker == p || attacker.distanceToSqr(p) > 16
                || attacker.position().subtract(p.position()).normalize().dot(p.getLookAngle()) < .25) return;
        p.removeData(PARRY);
        if (RealmRules.tier(p) < 1 || RealmRules.tier(attacker) > 1) return;
        event.setCanceled(true);
        attacker.knockback(.7,p.getX()-attacker.getX(),p.getZ()-attacker.getZ());
        var data = Techniques.data(p);
        var id = data.equipped().get(Technique.Category.BODY);
        var body = id == null ? null : Techniques.find(p,id);
        if (body != null && body.category() == Technique.Category.BODY && data.learned().containsKey(id)
                && Cultivation.get(p).rank().index() >= body.rank().index()) Cultivation.restoreQi(p,4);
        p.displayClientMessage(Component.translatable("guardian.parried"),true);
    }
}
