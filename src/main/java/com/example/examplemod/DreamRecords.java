package com.example.examplemod;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemCraftedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(DreamRecords.MODID)
public class DreamRecords {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "dreamrecords";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // Create a Deferred Register to hold Blocks which will all be registered under the "dreamrecords" namespace
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "dreamrecords" namespace
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredItem<com.example.examplemod.relic.RelicVessel> RELIC_VESSEL =
            ITEMS.register("relic_vessel", com.example.examplemod.relic.RelicVessel::new);
    public static final DeferredItem<com.example.examplemod.technique.TechniqueManual> TECHNIQUE_MANUAL =
            ITEMS.register("technique_manual", com.example.examplemod.technique.TechniqueManual::new);
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "dreamrecords" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // Creates a new Block with the id "dreamrecords:example_block", combining the namespace and path
    public static final DeferredBlock<Block> EXAMPLE_BLOCK = BLOCKS.registerSimpleBlock("example_block", BlockBehaviour.Properties.of().mapColor(MapColor.STONE));
    // Creates a new BlockItem with the id "dreamrecords:example_block", combining the namespace and path
    public static final DeferredItem<BlockItem> EXAMPLE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("example_block", EXAMPLE_BLOCK);

    public static final DeferredBlock<LaojunyanBlock> LAOJUNYAN = BLOCKS.registerBlock("laojunyan", LaojunyanBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3_600_000.0F).noOcclusion()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK));
    public static final DeferredItem<BlockItem> LAOJUNYAN_ITEM = ITEMS.registerSimpleBlockItem("laojunyan", LAOJUNYAN, new Item.Properties().stacksTo(1));

    // Creates a new food item with the id "dreamrecords:example_id", nutrition 1 and saturation 2
    public static final DeferredItem<Item> EXAMPLE_ITEM = ITEMS.registerSimpleItem("example_item", new Item.Properties().food(new FoodProperties.Builder()
            .alwaysEdible().nutrition(1).saturationModifier(2f).build()));

    public static final DeferredBlock<Block> LING_SOIL = BLOCKS.registerBlock("ling_soil",
            properties -> new ToolGatedBlock(properties, 0.6F), BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> LING_SOIL_ITEM = ITEMS.registerSimpleBlockItem("ling_soil", LING_SOIL);

    public static final DeferredBlock<Block> LING_GRASS_BLOCK = BLOCKS.registerBlock("ling_grass_block",
            properties -> new ToolGatedBlock(properties, 0.6F), BlockBehaviour.Properties.ofFullCopy(Blocks.GRASS_BLOCK).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> LING_GRASS_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("ling_grass_block", LING_GRASS_BLOCK);

    public static final DeferredBlock<Block> RAW_LING_STONE = BLOCKS.registerBlock("raw_ling_stone",
            ToolGatedBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.COBBLESTONE).requiresCorrectToolForDrops());
    public static final DeferredItem<com.example.examplemod.cloudcompass.CloudCompassItem> CLOUD_COMPASS = ITEMS.registerItem("bafang_cloud_compass", com.example.examplemod.cloudcompass.CloudCompassItem::new, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE));
    public static final DeferredItem<BlockItem> RAW_LING_STONE_ITEM = ITEMS.registerSimpleBlockItem("raw_ling_stone", RAW_LING_STONE);

    public static final DeferredBlock<Block> LING_STONE = BLOCKS.registerBlock("ling_stone",
            properties -> new ToolGatedBlock(properties, 0.6F), BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> LING_STONE_ITEM = ITEMS.registerSimpleBlockItem("ling_stone", LING_STONE);
    public static final DeferredItem<Item> SPATIAL_SPIRIT_STONE = ITEMS.registerSimpleItem("spatial_spirit_stone", new Item.Properties());

    public static final DeferredBlock<RotatedPillarBlock> LING_TREE_LOG = BLOCKS.register("ling_tree_log",
            () -> new LingTreeLogBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .mapColor(MapColor.WOOD).strength(18.0F, 1200.0F).requiresCorrectToolForDrops()));
    public static final DeferredItem<BlockItem> LING_TREE_LOG_ITEM = ITEMS.registerSimpleBlockItem("ling_tree_log", LING_TREE_LOG);
    public static final DeferredBlock<LeavesBlock> LING_TREE_LEAVES = BLOCKS.register("ling_tree_leaves",
            () -> new LingTreeLeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.PLANT)));
    public static final DeferredItem<BlockItem> LING_TREE_LEAVES_ITEM = ITEMS.registerSimpleBlockItem("ling_tree_leaves", LING_TREE_LEAVES);

    public static final DeferredBlock<Block> LING_TREE_PLANKS = BLOCKS.registerSimpleBlock("ling_tree_planks",
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).mapColor(MapColor.WOOD));
    public static final DeferredItem<BlockItem> LING_TREE_PLANKS_ITEM = ITEMS.registerSimpleBlockItem("ling_tree_planks", LING_TREE_PLANKS);
    public static final DeferredBlock<SlabBlock> LING_TREE_SLAB = BLOCKS.register("ling_tree_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)));
    public static final DeferredItem<BlockItem> LING_TREE_SLAB_ITEM = ITEMS.registerSimpleBlockItem("ling_tree_slab", LING_TREE_SLAB);
    public static final DeferredBlock<StairBlock> LING_TREE_STAIRS = BLOCKS.register("ling_tree_stairs",
            () -> new StairBlock(LING_TREE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)));
    public static final DeferredItem<BlockItem> LING_TREE_STAIRS_ITEM = ITEMS.registerSimpleBlockItem("ling_tree_stairs", LING_TREE_STAIRS);
    public static final DeferredBlock<FenceBlock> LING_TREE_FENCE = BLOCKS.register("ling_tree_fence",
            () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE)));
    public static final DeferredItem<BlockItem> LING_TREE_FENCE_ITEM = ITEMS.registerSimpleBlockItem("ling_tree_fence", LING_TREE_FENCE);
    public static final DeferredBlock<FenceGateBlock> LING_TREE_FENCE_GATE = BLOCKS.register("ling_tree_fence_gate",
            () -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE)));
    public static final DeferredItem<BlockItem> LING_TREE_FENCE_GATE_ITEM = ITEMS.registerSimpleBlockItem("ling_tree_fence_gate", LING_TREE_FENCE_GATE);
    public static final DeferredBlock<DoorBlock> LING_TREE_DOOR = BLOCKS.register("ling_tree_door",
            () -> new DoorBlock(BlockSetType.OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR)));
    public static final DeferredItem<BlockItem> LING_TREE_DOOR_ITEM = ITEMS.registerSimpleBlockItem("ling_tree_door", LING_TREE_DOOR);
    public static final DeferredBlock<TrapDoorBlock> LING_TREE_TRAPDOOR = BLOCKS.register("ling_tree_trapdoor",
            () -> new TrapDoorBlock(BlockSetType.OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_TRAPDOOR)));
    public static final DeferredItem<BlockItem> LING_TREE_TRAPDOOR_ITEM = ITEMS.registerSimpleBlockItem("ling_tree_trapdoor", LING_TREE_TRAPDOOR);

    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> MANI_SPARK = PARTICLES.register("mani_spark", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> MANI_FLAME = PARTICLES.register("mani_flame", () -> new SimpleParticleType(false));
    public static final DeferredItem<KaiyuanPrayerBeadItem> KAIYUAN_PRAYER_BEAD = ITEMS.register("kaiyuan_prayer_bead",
            () -> new KaiyuanPrayerBeadItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<TealHijabItem> TEAL_HIJAB = ITEMS.register("teal_hijab",
            () -> new TealHijabItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> WISP_TORCH = ITEMS.registerSimpleItem("wisp_torch");
    public static final DeferredItem<Item> PRAYER_BEAD_ESSENCE = ITEMS.registerSimpleItem("prayer_bead_essence");
    public static final DeferredItem<Item> TORCH_ESSENCE = ITEMS.registerSimpleItem("torch_essence");
    public static final DeferredItem<Item> HIJAB_ESSENCE = ITEMS.registerSimpleItem("hijab_essence");
    public static final DeferredItem<Item> LING_TREE_STICK = ITEMS.registerSimpleItem("ling_tree_stick");
    private static final Tier LING_TREE_TIER = new Tier() {
        @Override public int getUses() { return Tiers.WOOD.getUses() * 2; }
        @Override public float getSpeed() { return Tiers.WOOD.getSpeed() * 2.0F; }
        @Override public float getAttackDamageBonus() { return Tiers.WOOD.getAttackDamageBonus() * 2.0F; }
        @Override public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
            return Tiers.WOOD.getIncorrectBlocksForDrops();
        }
        @Override public int getEnchantmentValue() { return Tiers.WOOD.getEnchantmentValue() * 2; }
        @Override public net.minecraft.world.item.crafting.Ingredient getRepairIngredient() {
            return Tiers.WOOD.getRepairIngredient();
        }
    };
    public static final DeferredItem<Item> LING_TREE_PICKAXE = ITEMS.register("ling_tree_pickaxe",
            () -> new PickaxeItem(LING_TREE_TIER, toolProperties(2.0F, -1.6F)));
    public static final DeferredItem<Item> LING_TREE_AXE = ITEMS.register("ling_tree_axe",
            () -> new AxeItem(LING_TREE_TIER, toolProperties(12.0F, -2.4F)));
    public static final DeferredItem<Item> LING_TREE_SHOVEL = ITEMS.register("ling_tree_shovel",
            () -> new ShovelItem(LING_TREE_TIER, toolProperties(5.0F, -2.0F)));
    public static final DeferredItem<Item> LING_TREE_HOE = ITEMS.register("ling_tree_hoe",
            () -> new HoeItem(LING_TREE_TIER, toolProperties(0.0F, -2.0F)));
    public static final DeferredItem<Item> LING_TREE_SWORD = ITEMS.register("ling_tree_sword",
            () -> new SwordItem(LING_TREE_TIER, new Item.Properties().durability(LING_TREE_TIER.getUses())
                    .attributes(SwordItem.createAttributes(LING_TREE_TIER, 8.0F, -0.8F))));

    public static final DeferredItem<QinglongBladeItem> QINGLONG_YANYUEDAO = ITEMS.register("qinglong_yanyuedao", () -> new QinglongBladeItem());
    public static final DeferredItem<KaitianAxeItem> KAITIAN_AXE = ITEMS.register("kaitian_axe", KaitianAxeItem::new);

    private static Item.Properties toolProperties(float damage, float speed) {
        return new Item.Properties().durability(LING_TREE_TIER.getUses())
                .attributes(DiggerItem.createAttributes(LING_TREE_TIER, damage, speed));
    }

    // Creates a creative tab with the id "dreamrecords:example_tab" for the example item, that is placed after the combat tab
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("example_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.dreamrecords")) //The language key for the title of your CreativeModeTab
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> EXAMPLE_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(EXAMPLE_ITEM.get());// Add the example item to the tab. For your own tabs, this method is preferred over the event
                output.accept(LAOJUNYAN_ITEM.get());
                output.accept(LING_SOIL_ITEM.get());
                output.accept(LING_GRASS_BLOCK_ITEM.get());
                output.accept(RAW_LING_STONE_ITEM.get());
                output.accept(LING_STONE_ITEM.get());
                output.accept(SPATIAL_SPIRIT_STONE.get());
                parameters.holders().lookup(com.example.examplemod.relic.Relics.KEY).ifPresent(registry ->
                        registry.listElements().forEach(entry -> output.accept(com.example.examplemod.relic.RelicVessel.stack(
                                RELIC_VESSEL.get(), entry.key().location(), entry.value()))));
                com.example.examplemod.mineral.DreamMinerals.display(output);
                com.example.examplemod.exploration.ExpeditionItems.display(output);
                com.example.examplemod.arts.SpiritHerbs.display(output);
                com.example.examplemod.storage.StorageRings.display(output);
                output.accept(CLOUD_COMPASS.get());
                output.accept(LING_TREE_LOG_ITEM.get());
                output.accept(LING_TREE_LEAVES_ITEM.get());
                output.accept(LING_TREE_PLANKS_ITEM.get());
                output.accept(LING_TREE_SLAB_ITEM.get());
                output.accept(LING_TREE_STAIRS_ITEM.get());
                output.accept(LING_TREE_FENCE_ITEM.get());
                output.accept(LING_TREE_FENCE_GATE_ITEM.get());
                output.accept(LING_TREE_DOOR_ITEM.get());
                output.accept(LING_TREE_TRAPDOOR_ITEM.get());
                output.accept(LING_TREE_STICK.get());
                output.accept(WISP_TORCH.get());
                output.accept(KAIYUAN_PRAYER_BEAD.get());
                output.accept(TEAL_HIJAB.get());
                output.accept(PRAYER_BEAD_ESSENCE.get());
                output.accept(TORCH_ESSENCE.get());
                output.accept(HIJAB_ESSENCE.get());
                output.accept(LING_TREE_PICKAXE.get());
                output.accept(LING_TREE_AXE.get());
                output.accept(LING_TREE_SHOVEL.get());
                output.accept(LING_TREE_HOE.get());
                output.accept(LING_TREE_SWORD.get());
                output.accept(com.example.examplemod.cultivation.RealmCombat.FLYING_SWORD.get());
                output.accept(com.example.examplemod.cultivation.RealmCombat.WARD_SWORD.get());
                output.accept(QINGLONG_YANYUEDAO.get());
                output.accept(KAITIAN_AXE.get());
            }).build());

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public DreamRecords(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener((net.neoforged.neoforge.event.RegisterGameTestsEvent event) ->
                event.register(com.example.examplemod.gametest.MingJiBossGameTests.class));
        modEventBus.addListener((net.neoforged.neoforge.event.RegisterGameTestsEvent event) ->
                event.register(com.example.examplemod.gametest.QingyuanWorldgenGameTests.class));

        // Register the Deferred Register to the mod event bus so blocks get registered
        com.example.examplemod.mineral.OreQuality.register(modEventBus);
        com.example.examplemod.mineral.DreamMinerals.register();
        com.example.examplemod.exploration.ExpeditionItems.register();
        com.example.examplemod.arts.SpiritHerbs.register();
        com.example.examplemod.storage.StorageRings.register(modEventBus);
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        com.example.examplemod.cultivation.RealmCombat.register(modEventBus);
        com.example.examplemod.boss.ArtifactSpiritBoss.register(modEventBus);
        com.example.examplemod.boss.QingShiBoss.register(modEventBus);
        com.example.examplemod.boss.KaiyuanBoss.register(modEventBus);
        com.example.examplemod.boss.QingHuiBoss.register(modEventBus);
        com.example.examplemod.boss.MingJiBoss.register(modEventBus);
        ITEMS.register(modEventBus);
        com.example.examplemod.heritage.GuideMenu.MENUS.register(modEventBus);
        com.example.examplemod.quest.TrialMenu.MENUS.register(modEventBus);
        com.example.examplemod.heritage.SiteGuide.register(modEventBus);
        com.example.examplemod.quest.FerryActor.register(modEventBus);
        com.example.examplemod.sect.SectResident.register(modEventBus);
        com.example.examplemod.heritage.SiteCaches.ATTACHMENTS.register(modEventBus);
        com.example.examplemod.cloudcompass.CompassMenu.MENUS.register(modEventBus);
        WeaponCrystal.COMPONENTS.register(modEventBus);
        CrystalSmithingRecipe.SERIALIZERS.register(modEventBus);
        com.example.examplemod.cultivation.RealmRules.register();
        GoldenBell.ATTACHMENTS.register(modEventBus);
        com.example.examplemod.heritage.DaoJournal.register();
        com.example.examplemod.cultivation.Cultivation.ATTACHMENTS.register(modEventBus);
        com.example.examplemod.technique.Techniques.ATTACHMENTS.register(modEventBus);
        com.example.examplemod.relic.Relics.ATTACHMENTS.register(modEventBus);
        com.example.examplemod.relic.RelicAssets.register(modEventBus);
        modEventBus.addListener(com.example.examplemod.relic.Relics::register);
        com.example.examplemod.technique.TechniqueVisuals.PARTICLES.register(modEventBus);
        modEventBus.addListener(com.example.examplemod.technique.Techniques::register);
        DreamGate.ATTACHMENTS.register(modEventBus);
        DreamGate.ENTITIES.register(modEventBus);
        com.example.examplemod.worldgen.dream.DreamBiomeSource.register(modEventBus);
        HijabAura.ATTACHMENTS.register(modEventBus);
        PARTICLES.register(modEventBus);
        QinglongBladeItem.EFFECTS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);
        // Register world generation features
        com.example.examplemod.worldgen.ModFeatures.FEATURES.register(modEventBus);
        com.example.examplemod.worldgen.KaiyuanStructure.register(modEventBus);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (DreamRecords) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.addListener(WispTorchEffects::onLevelTick);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, com.example.examplemod.storage.StorageRings.SPEC, MODID+"-storage-rings.toml");
        modContainer.registerConfig(ModConfig.Type.SERVER, com.example.examplemod.cultivation.CultivationConfig.SPEC, MODID + "-cultivation.toml");
        modContainer.registerConfig(ModConfig.Type.SERVER, com.example.examplemod.cloudcompass.CompassConfig.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());

        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(EXAMPLE_BLOCK_ITEM);
            event.accept(LING_TREE_PLANKS_ITEM);
            event.accept(LING_TREE_SLAB_ITEM);
            event.accept(LING_TREE_STAIRS_ITEM);
            event.accept(LING_TREE_FENCE_ITEM);
            event.accept(LING_TREE_FENCE_GATE_ITEM);
            event.accept(LING_TREE_DOOR_ITEM);
            event.accept(LING_TREE_TRAPDOOR_ITEM);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(LING_TREE_PICKAXE);
            event.accept(LING_TREE_AXE);
            event.accept(LING_TREE_SHOVEL);
            event.accept(LING_TREE_HOE);
            event.accept(LING_TREE_STICK);
        } else if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(LING_TREE_SWORD);
            event.accept(QINGLONG_YANYUEDAO);
            event.accept(KAITIAN_AXE);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onDatapackReload(AddReloadListenerEvent event) {
        com.example.examplemod.worldgen.QingyuanWorldgen.onDatapackReload(event);
    }

    @SubscribeEvent
    public void onServerAboutToStart(ServerAboutToStartEvent event) {
        com.example.examplemod.worldgen.QingyuanWorldgen.onServerAboutToStart(event);
    }

    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent event) {
        com.example.examplemod.worldgen.QingyuanWorldgen.clear();
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
    }

    @SubscribeEvent
    public void enchantLingTreeCrafts(ItemCraftedEvent event) {
        ItemStack crafted = event.getCrafting();
        if (!crafted.isDamageableItem() || crafted.getItem() instanceof FishingRodItem) {
            return;
        }

        boolean usedLingTreeStick = false;
        for (int slot = 0; slot < event.getInventory().getContainerSize(); slot++) {
            if (event.getInventory().getItem(slot).is(LING_TREE_STICK.get())) {
                usedLingTreeStick = true;
                break;
            }
        }
        if (!usedLingTreeStick) {
            return;
        }

        ItemAttributeModifiers attributes = crafted.get(DataComponents.ATTRIBUTE_MODIFIERS);
        boolean isTool = crafted.getItem() instanceof DiggerItem || crafted.get(DataComponents.TOOL) != null;
        boolean isWeapon = !isTool && (crafted.getItem() instanceof SwordItem || crafted.getItem() instanceof BowItem
                || crafted.getItem() instanceof CrossbowItem
                || (attributes != null && attributes.modifiers().stream()
                        .anyMatch(entry -> entry.attribute().is(Attributes.ATTACK_DAMAGE))));
        ResourceKey<Enchantment> enchantmentKey = isWeapon ? Enchantments.LOOTING : Enchantments.FORTUNE;
        int level = isWeapon ? 2 : 3;
        boolean alreadyDoubledLingTreeTool = crafted.is(LING_TREE_PICKAXE.get())
                || crafted.is(LING_TREE_AXE.get()) || crafted.is(LING_TREE_SHOVEL.get())
                || crafted.is(LING_TREE_HOE.get()) || crafted.is(LING_TREE_SWORD.get());

        if (!alreadyDoubledLingTreeTool) {
            // Double durability and mining speed on vanilla tools crafted with the Ling Tree Stick.
            Integer maxDamage = crafted.get(DataComponents.MAX_DAMAGE);
            if (maxDamage != null && maxDamage > 0) {
                crafted.set(DataComponents.MAX_DAMAGE, maxDamage * 2);
            }
            Tool tool = crafted.get(DataComponents.TOOL);
            if (tool != null) {
                var doubledRules = tool.rules().stream().map(rule -> new Tool.Rule(rule.blocks(),
                        rule.speed().map(speed -> speed * 2.0F), rule.correctForDrops())).toList();
                crafted.set(DataComponents.TOOL, new Tool(doubledRules,
                        tool.defaultMiningSpeed() * 2.0F, tool.damagePerBlock()));
            }

            // Double the final attack values (including the player's base attribute values).
            if (attributes != null) {
                var doubledAttributes = ItemAttributeModifiers.builder();
                for (ItemAttributeModifiers.Entry entry : attributes.modifiers()) {
                    double amount = entry.modifier().amount();
                    if (entry.attribute().is(Attributes.ATTACK_DAMAGE)
                            && entry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE) {
                        amount = amount * 2.0 + 1.0;
                    } else if (entry.attribute().is(Attributes.ATTACK_SPEED)
                            && entry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE) {
                        amount = amount * 2.0 + 4.0;
                    }
                    doubledAttributes.add(entry.attribute(), new AttributeModifier(
                            entry.modifier().id(), amount, entry.modifier().operation()), entry.slot());
                }
                crafted.set(DataComponents.ATTRIBUTE_MODIFIERS, doubledAttributes.build());
            }
        }

        var enchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        enchantments.set(event.getEntity().level().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantmentKey), level);
        crafted.set(DataComponents.ENCHANTMENTS, enchantments.toImmutable());
    }
}





