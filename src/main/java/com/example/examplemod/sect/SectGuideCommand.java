package com.example.examplemod.sect;

import static com.example.examplemod.DreamRecords.MODID;
import static net.minecraft.commands.Commands.literal;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = MODID)
public final class SectGuideCommand {
    @SubscribeEvent public static void arrive(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getTo().equals(com.example.examplemod.DreamGate.DREAM))
            event.getEntity().sendSystemMessage(Component.translatable("sect.arrival").withStyle(style ->
                    style.withClickEvent(new net.minecraft.network.chat.ClickEvent(
                            net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/sect"))));
    }

    @SubscribeEvent public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(literal("sect").executes(ctx -> {
            var p = ctx.getSource().getPlayerOrException();
            p.sendSystemMessage(Component.translatable("sect.guide"));
            for (var sect : Sect.values()) p.sendSystemMessage(Component.translatable("sect.entry",
                    sect.nameText(), sect.location(), sect.x, sect.floor + 1, sect.z, SectRecords.reputation(p, sect),
                    SectRecords.school(p).equals(sect.id) ? Component.translatable("sect.member") : Component.empty()));
            return 1;
        }));
    }
}
