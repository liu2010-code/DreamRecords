package com.example.examplemod.boss;

import static com.example.examplemod.DreamRecords.MODID;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 占位渲染器：使用青绿色调的关帝导引纹理，直到专属模型资源制作完成。 */
public final class QingShiRenderer extends MobRenderer<QingShiBoss, SpiritBossModel<QingShiBoss>> {
    private QingShiRenderer(EntityRendererProvider.Context context) { super(context, new SpiritBossModel<>(SpiritBossModel.create(SpiritBossModel.Profile.QING_SHI).bakeRoot(), SpiritBossModel.Profile.QING_SHI), .55f); }
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(QingShiBoss.TYPE.get(), QingShiRenderer::new);
        event.registerEntityRenderer(QingShiBoss.NODE_TYPE.get(), QingShiNodeRenderer::new);
    }
    @Override public ResourceLocation getTextureLocation(QingShiBoss boss) { return ResourceLocation.fromNamespaceAndPath(MODID, "textures/entity/boss/qing_shi.png"); }
    private static final class QingShiNodeRenderer extends EntityRenderer<QingShiBoss.QingShiSealNode> {
        QingShiNodeRenderer(EntityRendererProvider.Context context) { super(context); }
        @Override public ResourceLocation getTextureLocation(QingShiBoss.QingShiSealNode entity) { return ResourceLocation.fromNamespaceAndPath(MODID, "textures/entity/guides/guandi.png"); }
    }
}
