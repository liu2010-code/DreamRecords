package com.example.examplemod;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = DreamRecords.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = DreamRecords.MODID, value = Dist.CLIENT)
public class DreamRecordsClient {
    public DreamRecordsClient(ModContainer container, IEventBus modBus) {
        modBus.addListener(LingGrassColors::sampleTurf);
        modBus.addListener(LingGrassColors::register);
        com.example.examplemod.technique.TechniqueClient.register(modBus);
        com.example.examplemod.relic.RelicClient.register(modBus);
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) -> event.register(
                com.example.examplemod.storage.StorageRings.MENU.get(), com.example.examplemod.storage.RingScreen::new));
        modBus.addListener(com.example.examplemod.cultivation.SwordRenderer::register);
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) -> event.register(
                com.example.examplemod.cloudcompass.CompassMenu.TYPE.get(), com.example.examplemod.cloudcompass.CompassScreen::new));
        modBus.addListener(com.example.examplemod.sect.SectRenderer::register);
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) -> event.register(
                com.example.examplemod.sect.SectMenu.TYPE.get(), com.example.examplemod.sect.SectScreen::new));
        modBus.addListener(com.example.examplemod.heritage.GuideRenderer::register);
        modBus.addListener(com.example.examplemod.boss.ArtifactSpiritRenderer::register);
        modBus.addListener(com.example.examplemod.boss.QingShiRenderer::register);
        modBus.addListener(com.example.examplemod.boss.KaiyuanRenderer::register);
        modBus.addListener(com.example.examplemod.boss.QingHuiRenderer::register);
        modBus.addListener(com.example.examplemod.boss.MingJiRenderer::register);
        modBus.addListener(com.example.examplemod.quest.FerryRenderer::register);
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) -> event.register(
                com.example.examplemod.quest.TrialMenu.TYPE.get(), com.example.examplemod.quest.TrialScreen::new));
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) -> event.register(
                com.example.examplemod.heritage.GuideMenu.TYPE.get(), com.example.examplemod.heritage.GuideScreen::new));
        modBus.addListener(WeaponLightning::register);
        modBus.addListener(QinglongBladePose::register);
        modBus.addListener(GateAxePose::register);
        modBus.addListener(ManiTorchParticles::registerProviders);
        modBus.addListener(GoldenGateRenderer::register);
        modBus.addListener(GoldenGateRenderer::shaders);
        NeoForge.EVENT_BUS.addListener(GoldenBellRenderer::render);
        NeoForge.EVENT_BUS.addListener(ManiTorchParticles::onClientTick);
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> net.minecraft.client.renderer.item.ItemProperties.registerGeneric(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, "purity"),
                (net.minecraft.client.renderer.item.ItemPropertyFunction) (stack, level, entity, seed) ->
                        com.example.examplemod.mineral.OreQuality.grade(stack)));
        event.enqueueWork(() -> net.minecraft.client.renderer.item.ItemProperties.register(
                DreamRecords.QINGLONG_YANYUEDAO.get(), net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, "crystal_infusions"),
                (stack, level, entity, seed) -> WeaponCrystal.mask(stack)));
        event.enqueueWork(() -> net.minecraft.client.renderer.item.ItemProperties.register(
                DreamRecords.CLOUD_COMPASS.get(), net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID,"cloud_bearing"),
                (stack, level, entity, seed) -> {
                    if (entity == null || entity.level().dimension()!=net.minecraft.world.level.Level.OVERWORLD || !entity.isHolding(s -> s == stack)) return 0f;
                    var tag = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
                    if (!tag.contains("CloudBearing")) return 0f;
                    int facing = Math.floorMod(Math.round(entity.getYRot()/45f)+4,8);
                    return (1+Math.floorMod(tag.getInt("CloudBearing")-facing,8))/8f;
                }));
        if (net.neoforged.fml.ModList.get().isLoaded("curios")) {
            event.enqueueWork(HijabCuriosRenderer::register);
        }
        DreamRecords.LOGGER.info("HELLO FROM CLIENT SETUP");
        DreamRecords.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }
}




