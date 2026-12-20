package com.example.examplemod.boss;
import static com.example.examplemod.DreamRecords.MODID;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
public final class KaiyuanRenderer extends MobRenderer<KaiyuanBoss, SpiritBossModel<KaiyuanBoss>> {
    private KaiyuanRenderer(EntityRendererProvider.Context c){super(c,new SpiritBossModel<>(SpiritBossModel.create(SpiritBossModel.Profile.LIAN_HUA).bakeRoot(), SpiritBossModel.Profile.LIAN_HUA),.58f);}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(KaiyuanBoss.TYPE.get(),KaiyuanRenderer::new);e.registerEntityRenderer(KaiyuanBoss.NODE_TYPE.get(),NodeRenderer::new);e.registerEntityRenderer(KaiyuanBoss.ILLUSION_TYPE.get(),IllusionRenderer::new);}
    @Override public ResourceLocation getTextureLocation(KaiyuanBoss b){return ResourceLocation.fromNamespaceAndPath(MODID,"textures/entity/boss/lian_hua.png");}
    private static final class NodeRenderer extends EntityRenderer<KaiyuanBoss.KaiyuanLotusNode>{NodeRenderer(EntityRendererProvider.Context c){super(c);}@Override public ResourceLocation getTextureLocation(KaiyuanBoss.KaiyuanLotusNode e){return ResourceLocation.fromNamespaceAndPath(MODID,"textures/entity/guides/kaiyuan.png");}}
    private static final class IllusionRenderer extends EntityRenderer<KaiyuanBoss.KaiyuanIllusion>{IllusionRenderer(EntityRendererProvider.Context c){super(c);}@Override public ResourceLocation getTextureLocation(KaiyuanBoss.KaiyuanIllusion e){return ResourceLocation.fromNamespaceAndPath(MODID,"textures/entity/guides/kaiyuan.png");}}
}
