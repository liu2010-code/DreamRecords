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
        var directory = literal("sect").executes(ctx -> {
            var p = ctx.getSource().getPlayerOrException();
            p.sendSystemMessage(Component.translatable("sect.guide"));
            for (var sect : Sect.values()) p.sendSystemMessage(Component.translatable("sect.entry",
                    sect.nameText(), Component.translatable("sect.gate"), sect.x, sect.floor + 1, sect.z + 150, SectRecords.reputation(p, sect),
                    SectRecords.school(p).equals(sect.id) ? Component.translatable("sect.member") : Component.empty())
                    .withStyle(style -> style.withClickEvent(new net.minecraft.network.chat.ClickEvent(
                            net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/sect " + sect.id))));
            return 1;
        });
        for (var sect : Sect.values()) directory.then(literal(sect.id).executes(ctx -> {
            var p = ctx.getSource().getPlayerOrException();
            p.sendSystemMessage(sect.nameText());
            for (var office : Sect.Office.values()) {
                var pos = sect.position(office);
                p.sendSystemMessage(Component.translatable("sect.destination", office.hall(), pos.getX(), pos.getZ()));
            }
            for (var place : SectSites.DESTINATIONS)
                p.sendSystemMessage(Component.translatable("sect.destination", Component.translatable("sect.hall." + place.id()),
                        sect.x + place.x(), sect.z + place.z()));
            return 1;
        }));
        event.getDispatcher().register(directory);
    }
}
