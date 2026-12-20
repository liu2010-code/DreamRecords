package com.example.examplemod.relic;

import static com.example.examplemod.DreamRecords.MODID;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import java.util.Locale;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = MODID)
public final class RelicCommands {
    private RelicCommands() {}
    @SubscribeEvent public static void register(RegisterCommandsEvent event) {
        var root = literal("relic").executes(ctx -> {
            ctx.getSource().sendSuccess(() -> Component.translatable("relic.bind_hint"), false);
            return 1;
        });
        for (var action : Relics.Action.values()) {
            root.then(literal(action.name().toLowerCase(Locale.ROOT)).then(argument("id", ResourceLocationArgument.id())
                    .suggests((ctx, builder) -> SharedSuggestionProvider.suggestResource(
                            ctx.getSource().registryAccess().registryOrThrow(Relics.KEY).keySet(), builder))
                    .executes(ctx -> {
                        var player = ctx.getSource().getPlayerOrException();
                        return feedback(player, Relics.act(player, ResourceLocationArgument.getId(ctx, "id"), action));
                    })));
        }
        event.getDispatcher().register(root);
    }

    static int feedback(ServerPlayer player, Relics.Result result) {
        player.displayClientMessage(Component.translatable("relic.result." + result.name().toLowerCase(Locale.ROOT)), true);
        return switch (result) {
            case BOUND, FAVORITED, UNFAVORITED, EQUIPPED, UNEQUIPPED, CAST, TRAINED, ADVANCED, REPAIRED -> 1;
            default -> 0;
        };
    }
}
