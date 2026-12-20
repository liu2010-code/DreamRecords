package com.example.examplemod.cultivation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class SwordRenderer extends EntityRenderer<SwordFlight> {
    private final ItemRenderer items;
    public SwordRenderer(EntityRendererProvider.Context ctx) { super(ctx); items = ctx.getItemRenderer(); }
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(RealmCombat.FLIGHT.get(), SwordRenderer::new);
        event.registerEntityRenderer(RealmCombat.GUARDIAN.get(), VindicatorRenderer::new);
    }
    @Override public ResourceLocation getTextureLocation(SwordFlight entity) {
        return net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS;
    }
    @Override public void render(SwordFlight entity,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light) {
        pose.pushPose();
        pose.translate(0,.08,0);
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.mulPose(Axis.ZP.rotationDegrees(45));
        pose.scale(2,2,1);
        items.renderStatic(RealmCombat.FLYING_SWORD.toStack(),ItemDisplayContext.NONE,light,OverlayTexture.NO_OVERLAY,
                pose,buffers,entity.level(),entity.getId());
        pose.popPose();
        super.render(entity,yaw,partial,pose,buffers,light);
    }
}
