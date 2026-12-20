package com.example.examplemod.quest;

import com.example.examplemod.technique.Techniques;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class FerryRenderer extends MobRenderer<FerryActor,HumanoidModel<FerryActor>> {
    private final ResourceLocation skin;
    private FerryRenderer(EntityRendererProvider.Context ctx,String skin) {
        super(ctx,new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)),.4f);
        this.skin = Techniques.id("textures/entity/" + skin + ".png");
        addLayer(new ItemInHandLayer<>(this,ctx.getItemInHandRenderer()));
    }
    public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(FerryActor.LAMP.get(), ctx -> new FerryRenderer(ctx,"sects/danxia/keeper"));
        e.registerEntityRenderer(FerryActor.GUEST.get(), ctx -> new FerryRenderer(ctx,"guides/qingjing"));
    }
    private static final ResourceLocation[] WATCHES = java.util.stream.Stream.of("taixu","danxia","xuanwu","tianyan")
            .map(id -> Techniques.id("textures/entity/sects/" + id + "/disciple.png")).toArray(ResourceLocation[]::new);
    @Override public ResourceLocation getTextureLocation(FerryActor actor) {
        int watch = actor.watch();
        return watch >= 0 && watch < WATCHES.length ? WATCHES[watch] : skin;
    }
}

