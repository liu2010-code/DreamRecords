package com.example.examplemod.heritage;

import static com.example.examplemod.DreamRecords.MODID;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.Locale;

public class GuideRenderer extends MobRenderer<SiteGuide, HumanoidModel<SiteGuide>> {
    private final ResourceLocation skin;

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        SiteGuide.GUIDES.forEach(
                (site, type) ->
                        event.registerEntityRenderer(
                                type.get(), ctx -> new GuideRenderer(ctx, site)));
    }

    private GuideRenderer(EntityRendererProvider.Context ctx, Landmark site) {
        super(ctx, new HumanoidModel<>(shape(site).bakeRoot()), .45f);
        skin =
                ResourceLocation.fromNamespaceAndPath(
                        MODID,
                        "textures/entity/guides/" + site.name().toLowerCase(Locale.ROOT) + ".png");
        addLayer(new ItemInHandLayer<>(this, ctx.getItemInHandRenderer()));
    }

    private static LayerDefinition shape(Landmark s) {
        var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        var head = mesh.getRoot().getChild("head");
        var body = mesh.getRoot().getChild("body");
        body.addOrReplaceChild(
                "robe",
                CubeListBuilder.create().texOffs(0, 34).addBox(-4.5f, 8, -2.5f, 9, 8, 5),
                PartPose.ZERO);
        switch (s) {
            case GUANDI -> {
                head.addOrReplaceChild(
                        "cap",
                        CubeListBuilder.create().texOffs(36, 34).addBox(-4, -10, -4, 8, 3, 8),
                        PartPose.ZERO);
                body.addOrReplaceChild(
                        "mantle",
                        CubeListBuilder.create()
                                .texOffs(0, 48)
                                .addBox(-4.5f, -.3f, -2.8f, 9, 3, 6)
                                .texOffs(0, 54)
                                .addBox(-4, 2, 1.8f, 8, 8, 1),
                        PartPose.ZERO);
                head.addOrReplaceChild(
                        "beard",
                        CubeListBuilder.create().texOffs(48, 50).addBox(-2, -2, -4.6f, 4, 6, 1),
                        PartPose.ZERO);
                body.addOrReplaceChild(
                        "scabbard",
                        CubeListBuilder.create().texOffs(36, 49).addBox(0, 0, 0, 2, 13, 2),
                        PartPose.offsetAndRotation(4, 7, -1, .30f, 0, -.08f));
            }
            case QINGJING -> {
                head.addOrReplaceChild(
                        "turban",
                        CubeListBuilder.create().texOffs(28, 33).addBox(-4.5f, -9, -4.5f, 9, 4, 9),
                        PartPose.ZERO);
                head.addOrReplaceChild(
                        "tail",
                        CubeListBuilder.create().texOffs(36, 49).addBox(1, -6, 3.8f, 3, 10, 1),
                        PartPose.ZERO);
                body.addOrReplaceChild(
                        "purse",
                        CubeListBuilder.create().texOffs(48, 50).addBox(3, 8, -2, 3, 4, 4),
                        PartPose.ZERO);
            }
            case CAOAN -> {
                var lamp =
                        CubeListBuilder.create()
                                .texOffs(0, 49)
                                .addBox(-1, 11, -2, 1, 4, 1)
                                .texOffs(5, 48)
                                .addBox(-2.5f, 14, -3.5f, 4, 1, 4)
                                .texOffs(2, 54)
                                .addBox(-2, 15, -3, 3, 4, 3)
                                .texOffs(5, 48)
                                .addBox(-2.5f, 19, -3.5f, 4, 1, 4);
                mesh.getRoot()
                        .getChild("right_arm")
                        .addOrReplaceChild("lantern", lamp, PartPose.ZERO);
                head.addOrReplaceChild(
                        "knot",
                        CubeListBuilder.create().texOffs(38, 34).addBox(-2, -11, 0, 4, 3, 4),
                        PartPose.ZERO);
                head.addOrReplaceChild(
                        "hair",
                        CubeListBuilder.create().texOffs(35, 46).addBox(-3, -6, 3.6f, 6, 13, 1),
                        PartPose.ZERO);
            }
            case KAIYUAN -> {
                var beads = CubeListBuilder.create();
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    beads.texOffs(48, 51)
                            .addBox(
                                    (float) Math.cos(a) * 1.6f,
                                    10 + (float) Math.sin(a) * 2,
                                    -2.7f,
                                    1,
                                    1,
                                    1);
                }
                mesh.getRoot()
                        .getChild("right_arm")
                        .addOrReplaceChild("mala", beads, PartPose.ZERO);
            }
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ResourceLocation getTextureLocation(SiteGuide guide) {
        return skin;
    }
}
