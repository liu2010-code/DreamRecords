package com.example.examplemod.boss;
import static com.example.examplemod.DreamRecords.MODID;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
public final class MingJiRenderer extends MobRenderer<MingJiBoss, SpiritBossModel<MingJiBoss>> {
    private MingJiRenderer(EntityRendererProvider.Context c) { super(c, new SpiritBossModel<>(SpiritBossModel.create(SpiritBossModel.Profile.MING_JI).bakeRoot(), SpiritBossModel.Profile.MING_JI), .6f); }
    public static void register(EntityRenderersEvent.RegisterRenderers e) { e.registerEntityRenderer(MingJiBoss.TYPE.get(), MingJiRenderer::new); e.registerEntityRenderer(MingJiBoss.LAMP_TYPE.get(), LampRenderer::new); }
    @Override public ResourceLocation getTextureLocation(MingJiBoss b) { return ResourceLocation.fromNamespaceAndPath(MODID, "textures/entity/boss/ming_ji.png"); }
    private static final class LampRenderer extends EntityRenderer<MingJiBoss.MingJiLamp> { LampRenderer(EntityRendererProvider.Context c) { super(c); } @Override public ResourceLocation getTextureLocation(MingJiBoss.MingJiLamp e) { return ResourceLocation.fromNamespaceAndPath(MODID, "textures/entity/guides/caoan.png"); } }
}
