package com.example.examplemod.sect;

import com.example.examplemod.cultivation.RealmPower;
import static com.example.examplemod.DreamRecords.MODID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.*;
import java.util.function.Supplier;

public final class SectResident extends PathfinderMob {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    static final Map<Sect, Map<Sect.Office, Supplier<EntityType<SectResident>>>> RESIDENTS = new EnumMap<>(Sect.class);
    static {
        for (Sect sect : Sect.values()) {
            var offices = new EnumMap<Sect.Office, Supplier<EntityType<SectResident>>>(Sect.Office.class);
            for (var office : Sect.Office.values()) {
                String name = sect.id + "_" + office.id;
                offices.put(office, TYPES.register(name, () -> EntityType.Builder.<SectResident>of(
                        (type, level) -> new SectResident(type, level, sect, office), MobCategory.CREATURE)
                        .sized(.6f, 1.95f).build(MODID + ":" + name)));
            }
            RESIDENTS.put(sect, offices);
        }
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        SectMenu.MENUS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> RESIDENTS.forEach((sect, offices) ->
                offices.forEach((office, type) -> e.put(type.get(), Mob.createMobAttributes()
                        .add(Attributes.MAX_HEALTH, RealmPower.health(sect.rank(office)))
                        .add(Attributes.ARMOR, RealmPower.armor(sect.rank(office)))
                        .add(Attributes.ARMOR_TOUGHNESS, RealmPower.toughness(sect.rank(office)))
                        .add(Attributes.MOVEMENT_SPEED, .28).add(Attributes.ATTACK_DAMAGE, RealmPower.attack(sect.rank(office)))
                        .add(Attributes.FOLLOW_RANGE, 20).build()))));
    }

    public final Sect sect;
    public final Sect.Office office;
    private BlockPos post;

    private SectResident(EntityType<? extends SectResident> type, Level level, Sect sect, Sect.Office office) {
        super(type, level);
        this.sect = sect;
        this.office = office;
        setPersistenceRequired();
    }

    public static SectResident atPost(Level level, Sect sect, Sect.Office office) {
        return atOutpost(level, sect, office, sect.position(office));
    }

    public static SectResident atOutpost(Level level, Sect sect, Sect.Office office, BlockPos pos) {
        var npc = RESIDENTS.get(sect).get(office).get().create(level);
        npc.post = pos;
        npc.restrictTo(pos, 3);
        npc.moveTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5, 0, 0);
        return npc;
    }

    @Override public net.minecraft.network.chat.Component getTypeName() {
        return super.getTypeName().copy().append(" · ").append(sect.rank(office).name());
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15, false));
        goalSelector.addGoal(2, new MoveTowardsRestrictionGoal(this, 1));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 5, true, false,
                target -> target instanceof ServerPlayer p && SectRecords.hostile(p, sect)));
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        boolean damaged = super.hurt(source, amount);
        if (damaged && amount > 0 && source.getEntity() instanceof ServerPlayer p) {
            SectRecords.assault(p, sect);
            p.displayClientMessage(Component.translatable("sect.assault", sect.nameText()), true);
        }
        return damaged;
    }

    @Override public void die(DamageSource source) {
        boolean wasDead = dead;
        super.die(source);
        if (!wasDead && dead && sect.position(office).equals(post) && level() instanceof net.minecraft.server.level.ServerLevel level
                && level.dimension().equals(com.example.examplemod.DreamGate.DREAM))
            SectVacancies.record(level, sect, office);
    }

    @Override protected void customServerAiStep() {
        if (getTarget() instanceof ServerPlayer p && !SectRecords.hostile(p, sect)) {
            setTarget(null);
            getNavigation().stop();
        }
        super.customServerAiStep();
    }

    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player instanceof ServerPlayer p) {
            if (SectRecords.hostile(p, sect)) p.displayClientMessage(Component.translatable("sect.truce"), true);
            else if (p.isAlive() && !p.isSpectator()) p.openMenu(new SimpleMenuProvider(
                    (id, inv, user) -> new SectMenu(id, inv, this), getDisplayName()));
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (post != null) tag.putLong("SectPost", post.asLong());
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        var rank = sect.rank(office);
        float ratio = getHealth() / getMaxHealth();
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(RealmPower.health(rank));
        getAttribute(Attributes.ARMOR).setBaseValue(RealmPower.armor(rank));
        getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(RealmPower.toughness(rank));
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(RealmPower.attack(rank));
        setHealth(getMaxHealth() * ratio);
        if (tag.contains("SectPost")) {
            post = BlockPos.of(tag.getLong("SectPost"));
            restrictTo(post, 3);
        }
    }
}
