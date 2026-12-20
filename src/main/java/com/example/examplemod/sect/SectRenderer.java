package com.example.examplemod.sect;

import com.example.examplemod.technique.Techniques;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class SectRenderer extends MobRenderer<SectResident, HumanoidModel<SectResident>> {
    private final ResourceLocation skin;

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        SectResident.RESIDENTS.forEach((sect, offices) -> offices.forEach((office, type) ->
                event.registerEntityRenderer(type.get(), ctx -> new SectRenderer(ctx, sect, office))));
    }

    private SectRenderer(EntityRendererProvider.Context context, Sect sect, Sect.Office office) {
        super(context, new HumanoidModel<>(shape(sect, office).bakeRoot()), .45f);
        skin = Techniques.id("textures/entity/sects/" + sect.id + "/" + office.id + ".png");
    }

    private static LayerDefinition shape(Sect sect, Sect.Office office) {
        var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        var head = mesh.getRoot().getChild("head");
        var body = mesh.getRoot().getChild("body");
        boolean formal = office == Sect.Office.MASTER || office == Sect.Office.ELDER;
        body.addOrReplaceChild("coat", CubeListBuilder.create().texOffs(0, 34)
                .addBox(-4.5f, 9, -2.5f, 9, formal ? 10 : 6, 5), PartPose.ZERO);
        head.addOrReplaceChild("topknot", CubeListBuilder.create().texOffs(32, 34)
                .addBox(-2, -10, 0, 4, 3, 4), PartPose.ZERO);
        if (office == Sect.Office.ELDER) head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(48, 36)
                .addBox(-2, -2, -4.6f, 4, 6, 1), PartPose.ZERO);
        if (office == Sect.Office.MASTER) masterAccessory(sect, body);
        if (office == Sect.Office.KEEPER || office == Sect.Office.ALCHEMIST) body.addOrReplaceChild("satchel",
                CubeListBuilder.create().texOffs(32, 48).addBox(3, 8, -2, 3, 4, 4), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void masterAccessory(Sect sect, PartDefinition body) {
        var accessory = CubeListBuilder.create().texOffs(44, 46);
        switch (sect) {
            case TAIXU -> body.addOrReplaceChild("sheathed_blade", accessory.addBox(-1, -5, 0, 2, 16, 2),
                    PartPose.offsetAndRotation(0, 1, 2.2f, 0, 0, -.6f));
            case DANXIA -> body.addOrReplaceChild("medicine_bowl", accessory.addBox(2, 8, -3.5f, 4, 3, 4), PartPose.ZERO);
            case XUANWU -> body.addOrReplaceChild("masons_hammer", accessory.addBox(-1, 4, 0, 2, 10, 2)
                    .addBox(-2, 3, -1, 5, 3, 4), PartPose.offsetAndRotation(3, 0, 2.2f, 0, 0, -.25f));
            case TIANYAN -> body.addOrReplaceChild("star_rule", accessory.addBox(4, 1, 1, 1, 12, 2), PartPose.ZERO);
            case YOUXU -> body.addOrReplaceChild("ledger", accessory.addBox(-4, 6, 2, 6, 7, 2), PartPose.ZERO);
        }
    }

    @Override public ResourceLocation getTextureLocation(SectResident resident) { return skin; }
}
