package com.example.examplemod.quest;

import static com.example.examplemod.DreamRecords.MODID;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Temporary personal witnesses. The server's entity tracker only pairs them with their owner. */
public final class FerryActor extends PathfinderMob {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE,MODID);
    static final Supplier<EntityType<FerryActor>> LAMP = actor("ferry_lamplighter"), GUEST = actor("ferry_passenger");
    private UUID witness;
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> WATCH =
            net.minecraft.network.syncher.SynchedEntityData.defineId(FerryActor.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
    private static final String[] WATCHES = {"太虚值守弟子","丹霞值守弟子","玄武值守弟子","天衍值守弟子"};
    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WATCH,-1);
    }
    int watch() { return entityData.get(WATCH); }
    private static Supplier<EntityType<FerryActor>> actor(String id) {
        return TYPES.register(id, () -> EntityType.Builder.of(FerryActor::new,MobCategory.MISC)
                .sized(.6f,1.8f).noSave().noSummon().fireImmune().build(MODID + ":" + id));
    }
    public static void register(IEventBus bus) {
        TYPES.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            var attributes = Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED,0).build();
            e.put(LAMP.get(),attributes); e.put(GUEST.get(),attributes);
        });
    }
    private FerryActor(EntityType<? extends FerryActor> type, Level level) {
        super(type,level);
        setNoAi(true); setNoGravity(true); setInvulnerable(true); setPersistenceRequired();
    }
    @Override public boolean broadcastToPlayer(ServerPlayer player) { return player.getUUID().equals(witness); }
    @Override public boolean isPushable() { return false; }
    @Override public void push(Entity entity) {}
    @Override public boolean isAttackable() { return false; }
    @Override public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount % 20 == 0) {
            var p = witness == null ? null : level().getPlayerByUUID(witness);
            if (p == null || !p.isAlive() || p.distanceToSqr(this) > 48*48) discard();
        }
    }
    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player instanceof ServerPlayer p && broadcastToPlayer(p)) {
            var b = Ledger.of(p);
            if (b.done("M15")) StoryJournal.epilogue(p);
            var q = StoryJournal.tracked(b);
            if (q != null && b.current(q) != null && b.current(q).place() == (getType() == LAMP.get() ? Place.LAMP : Place.PASSENGER))
                StoryJournal.show(p,q);
            else if (b.done("M03")) StoryJournal.tell(p,"渡亭的灯亮着。你可以在这里翻开任务簿，回听渡程。");
            if (getType() == LAMP.get() && StoryJournal.borrowed(b)) StoryJournal.ringLink(p);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    static void appear(ServerPlayer p, Ledger b) {
        if (!b.done("M02") || Math.abs(p.getX()-17)>32 || Math.abs(p.getZ())>32) return;
        int watch = -1;
        String name = b.done("M09") ? "许照汐" : "灯娘";
        if (b.done("M15")) switch (b.choice("M15","plan")) {
            case "e1" -> name = "旧渡回忆 · 灯娘";
            case "e2" -> name = "值守回声 · " + b.tag.getString("signature");
            case "e3" -> {
                watch = (int)Math.floorMod(p.serverLevel().getDayTime()/6000,4);
                name = WATCHES[watch];
            }
        }
        ensure(p,Place.LAMP,LAMP,name,watch);
        ensure(p,Place.PASSENGER,GUEST,b.done("M03") ? "缝好袖口的渡客" : "迷路渡客",-1);
    }
    private static void ensure(ServerPlayer p, Place place, Supplier<EntityType<FerryActor>> type, String name,int watch) {
        var level = p.serverLevel();
        var pos = place.point(level);
        if (!level.isPositionEntityTicking(pos)) return;
        var nearby = level.getEntitiesOfClass(FerryActor.class,new AABB(pos).inflate(4),
                a -> a.getType() == type.get() && p.getUUID().equals(a.witness));
        if (!nearby.isEmpty()) {
            var actor = nearby.getFirst();
            if (!actor.getName().getString().equals(name)) actor.setCustomName(Component.literal(name));
            actor.entityData.set(WATCH,watch);
            return;
        }
        var actor = type.get().create(level);
        if (actor == null) return;
        actor.witness = p.getUUID();
        actor.entityData.set(WATCH,watch);
        actor.setCustomName(Component.literal(name)); actor.setCustomNameVisible(true);
        actor.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,90,0);
        if (place == Place.LAMP) actor.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.LANTERN));
        level.addFreshEntity(actor);
    }
}

