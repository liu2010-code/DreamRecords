package com.example.examplemod.mineral;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.example.examplemod.DreamRecords.MODID;

public final class OreQuality {
    public static final IntegerProperty PURITY = IntegerProperty.create("purity", 0, 3);
    public static final BooleanProperty IDENTIFIED = BooleanProperty.create("identified");
    public static final TagKey<Item> MINERALS = TagKey.create(Registries.ITEM, id("quality_minerals"));
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MODID);
    private static final Supplier<DataComponentType<Integer>> GRADE = COMPONENTS.register("ore_purity", () ->
            DataComponentType.<Integer>builder().persistent(Codec.intRange(0, 3)).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    private static final Supplier<DataComponentType<Boolean>> KNOWN = COMPONENTS.register("ore_identified", () ->
            DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

    private static final Supplier<DataComponentType<Integer>> EFFECT_PERCENT = COMPONENTS.register("ore_effect_percent", () ->
            DataComponentType.<Integer>builder().persistent(Codec.intRange(100, 125)).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    private static final ResourceKey<Registry<List<Integer>>> SOURCES = ResourceKey.createRegistryKey(id("ore_source"));
    private static final ResourceKey<Registry<List<Integer>>> EFFECTS = ResourceKey.createRegistryKey(id("ore_effect"));
    private static final Codec<List<Integer>> WEIGHTS = Codec.intRange(0, 1000).listOf().validate(values ->
            values.size() == 4 && values.stream().mapToInt(Integer::intValue).sum() == 1000
                    ? DataResult.success(values) : DataResult.error(() -> "Expected four weights totalling 1000"));
    private static final Codec<List<Integer>> PERCENTS = Codec.intRange(100, 125).listOf().validate(values ->
            values.size() == 4 && values.getFirst() == 100 && values.stream().sorted().toList().equals(values)
                    ? DataResult.success(values) : DataResult.error(() -> "Expected four ascending percentages starting at 100"));

    static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(MODID, path); }

    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
        DreamDeposit.ATTACHMENTS.register(bus);
        QualityRecipes.register(bus);
        OreSample.FUNCTIONS.register(bus);
        bus.addListener((DataPackRegistryEvent.NewRegistry event) -> {
            event.dataPackRegistry(SOURCES, WEIGHTS);
            event.dataPackRegistry(EFFECTS, PERCENTS, PERCENTS);
        });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(OreQuality::tooltip);
    }

    public static int grade(ItemStack stack) { return stack.getOrDefault(GRADE.get(), 0); }
    public static boolean known(ItemStack stack) { return stack.getOrDefault(KNOWN.get(), false); }

    // Omit default components so newly mined common material can merge with pre-upgrade stacks.
    public static ItemStack mark(ItemStack stack, int grade, boolean known) {
        if (grade == 0) stack.remove(GRADE.get());
        else stack.set(GRADE.get(), grade);
        if (known) stack.set(KNOWN.get(), true);
        else stack.remove(KNOWN.get());
        return stack;
    }

    static ItemStack transfer(ItemStack input, ItemStack output) {
        return mark(output, grade(input), known(input));
    }

    static int sample(RegistryAccess registries, String source, int roll) {
        var weights = registries.registryOrThrow(SOURCES).getOrThrow(ResourceKey.create(SOURCES, id(source)));
        for (int grade = 0; grade < 3; grade++) {
            roll -= weights.get(grade);
            if (roll < 0) return grade;
        }
        return 3;
    }

    private static int percent(HolderLookup.Provider registries, String effect, int grade) {
        return registries.lookupOrThrow(EFFECTS).getOrThrow(ResourceKey.create(EFFECTS, id(effect))).value().get(grade);
    }

    public static ItemStack finish(HolderLookup.Provider registries, String effect, ItemStack output) {
        if (grade(output) > 0) output.set(EFFECT_PERCENT.get(), percent(registries, effect, grade(output)));
        return output;
    }

    static ItemStack brew(ItemStack binder, ItemStack pill) {
        transfer(binder, pill);
        if (binder.has(EFFECT_PERCENT.get())) pill.set(EFFECT_PERCENT.get(), binder.get(EFFECT_PERCENT.get()));
        return pill;
    }

    public static int effective(ItemStack product, int base) {
        return (base * product.getOrDefault(EFFECT_PERCENT.get(), 100) + 50) / 100;
    }

    public static int scaled(HolderLookup.Provider registries, String effect, int grade, int base) {
        return (base * percent(registries, effect, grade) + 50) / 100;
    }

    private static void tooltip(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        if (stack.is(MINERALS) || stack.has(GRADE.get()) || stack.has(KNOWN.get())) {
            int grade = grade(stack);
            event.getToolTip().add(Component.translatable("ore_quality.pattern." + grade));
            if (known(stack)) event.getToolTip().add(Component.translatable("ore_quality.grade." + grade));
            if (stack.is(MINERALS) && !known(stack)) event.getToolTip().add(Component.translatable("ore_quality.assay_hint"));
            if (known(stack) && stack.is(MineralWorkstations.REFINED)) event.getToolTip().add(Component.translatable("ore_quality.refine_hint"));
        }
    }

    private OreQuality() {}
}
