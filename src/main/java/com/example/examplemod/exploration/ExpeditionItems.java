package com.example.examplemod.exploration;

import static com.example.examplemod.DreamRecords.*;
import java.util.EnumMap;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.*;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ExpeditionItems {
    private static final EnumMap<Sanctuary, Supplier<MedicinePatch>> PLANTS = new EnumMap<>(Sanctuary.class);

    public static void register() {
        for (var site : Sanctuary.values()) {
            var plant = BLOCKS.register(site.herb, () -> new MedicinePatch(BlockBehaviour.Properties.ofFullCopy(Blocks.FERN)
                    .randomTicks().lightLevel(s -> s.getValue(MedicinePatch.RIPE) ? 4 : 0)));
            PLANTS.put(site, plant);
            Holder<MobEffect> effect = switch (site) {
                case CLOUD -> MobEffects.MOVEMENT_SPEED;
                case GROVE -> MobEffects.REGENERATION;
                case SNOW -> MobEffects.DAMAGE_RESISTANCE;
                case RUINS -> MobEffects.NIGHT_VISION;
                case SKY -> MobEffects.SLOW_FALLING;
                case ABYSS -> MobEffects.WATER_BREATHING;
            };
            ITEMS.register(site.herb, () -> new ItemNameBlockItem(plant.get(), new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(1).saturationModifier(.2f).alwaysEdible()
                            .effect(() -> new MobEffectInstance(effect, site == Sanctuary.GROVE ? 100 : 600), 1).build())));
        }
    }
    public static MedicinePatch plant(Sanctuary site) { return PLANTS.get(site).get(); }
    public static void display(CreativeModeTab.Output output) { PLANTS.values().forEach(p -> output.accept(p.get())); }
}

