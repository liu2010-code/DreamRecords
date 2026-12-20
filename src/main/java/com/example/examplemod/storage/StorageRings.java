package com.example.examplemod.storage;

import static com.example.examplemod.DreamRecords.*;
import com.example.examplemod.cultivation.RealmGuardian;
import com.example.examplemod.technique.TechniqueVisuals;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

@EventBusSubscriber(modid=MODID)
public final class StorageRings {
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final Supplier<DataComponentType<RingKey>> KEY = COMPONENTS.register("storage_ring_key", () ->
            DataComponentType.<RingKey>builder().persistent(RingKey.CODEC).networkSynchronized(RingKey.WIRE).build());
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);
    public static final Supplier<MenuType<RingMenu>> MENU = MENUS.register("storage_ring", () -> IMenuTypeExtension.create(RingMenu::client));
    public static final Supplier<SimpleParticleType> SPARK = TechniqueVisuals.PARTICLES.register("ring_upgrade", () -> new SimpleParticleType(false));
    public static final List<String> IDS = List.of("holding_ring","jade_storage_ring","cosmos_ring","void_storage_ring","sumeru_ring");
    public static final DeferredItem<RingItem> TIDE_RING = ITEMS.register("six_seal_ring", () -> new RingItem(4));
    private static final List<DeferredItem<RingItem>> ITEMS_BY_TIER = new ArrayList<>();
    private static final List<ModConfigSpec.IntValue> SIZES = new ArrayList<>();
    private static final List<ModConfigSpec.IntValue> POCKET_LIMITS = new ArrayList<>();
    public static final ModConfigSpec SPEC;
    static {
        var config = new ModConfigSpec.Builder();
        for (int i=0;i<IDS.size();i++) {
            int tier=i;
            ITEMS_BY_TIER.add(ITEMS.register(IDS.get(i), () -> new RingItem(tier)));
            SIZES.add(config.comment("Usable slots; excess saved items remain available for withdrawal.")
                    .defineInRange(IDS.get(i),18+i*9,1,54));
        }
        config.push("pocket_limits");
        for (int tier = 0; tier < IDS.size(); tier++) {
            POCKET_LIMITS.add(config.comment("Maximum designated mixed-item pockets for this tier.")
                    .defineInRange(IDS.get(tier), tier + 1, 0, 54));
        }
        config.pop();
        SPEC=config.build();
    }
    private StorageRings() {}
    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
        MENUS.register(bus);
        bus.addListener(RingClick::register);
    }
    public static void display(CreativeModeTab.Output output) {
        ITEMS_BY_TIER.forEach(item -> output.accept(item.get()));
        output.accept(TIDE_RING.get());
    }
    static RingItem item(int tier) { return ITEMS_BY_TIER.get(tier).get(); }
    static int capacity(int tier) { return SIZES.get(tier).get(); }
    static int pocketLimit(int tier) { return Math.min(capacity(tier), POCKET_LIMITS.get(tier).get()); }

    @SubscribeEvent public static void drops(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer)) return;
        var mob = event.getEntity();
        int tier;
        if (mob instanceof RealmGuardian && mob.getRandom().nextFloat()<.08F) tier=2;
        else if (mob instanceof EnderMan && mob.getRandom().nextFloat()<.01F) tier=0;
        else return;
        event.getDrops().add(new ItemEntity(mob.level(),mob.getX(),mob.getY(),mob.getZ(),item(tier).getDefaultInstance()));
    }
}
