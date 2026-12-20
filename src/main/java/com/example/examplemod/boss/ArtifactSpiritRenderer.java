package com.example.examplemod.boss;

import static com.example.examplemod.DreamRecords.MODID;

import com.example.examplemod.heritage.Landmark;
import java.util.Locale;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Reuses the existing guide silhouette and texture set until the four boss models are authored. */
public final class ArtifactSpiritRenderer extends MobRenderer<ArtifactSpiritBoss, HumanoidModel<ArtifactSpiritBoss>> {
    private ArtifactSpiritRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(LayerDefinition.create(
                HumanoidModel.createMesh(CubeDeformation.NONE, 0), 64, 64).bakeRoot()), .5f);
        addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ArtifactSpiritBoss.TYPE.get(), ArtifactSpiritRenderer::new);
    }

    @Override
    public ResourceLocation getTextureLocation(ArtifactSpiritBoss boss) {
        Landmark site = boss.site();
        return ResourceLocation.fromNamespaceAndPath(
                MODID, "textures/entity/guides/" + site.name().toLowerCase(Locale.ROOT) + ".png");
    }
}
