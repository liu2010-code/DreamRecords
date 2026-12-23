package com.example.examplemod.technique;

import static com.example.examplemod.DreamRecords.MODID;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import com.example.examplemod.DreamRecords;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Locale;
import java.util.function.BiFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = MODID)
public final class TechniqueCommands {
    private TechniqueCommands() {}

    @SubscribeEvent public static void register(RegisterCommandsEvent event) {
        var root = literal("technique").executes(ctx -> {
            ctx.getSource().sendSuccess(() -> Component.translatable("technique.help"), false);
            return 1;
        });
        root.then(action("favorite", Techniques::favorite));
        root.then(action("equip", (player, id) -> Techniques.equip(player, id, false)));
        root.then(action("unequip", (player, id) -> Techniques.equip(player, id, true)));
        root.then(action("cast", Techniques::cast));
        root.then(literal("kit").requires(source -> source.hasPermission(2)).executes(ctx -> {
            var player = ctx.getSource().getPlayerOrException();
            if (!com.example.examplemod.cultivation.Cultivation.inDream(player)) return 0;
            int given = 0;
            for (var entry : Techniques.catalog(player)) {
                if (!entry.getKey().location().getNamespace().equals(MODID)) continue;
                var manual = TechniqueManual.stack(DreamRecords.TECHNIQUE_MANUAL.get(),
                        entry.getKey().location(), entry.getValue());
                if (!player.addItem(manual)) player.drop(manual, false);
                given++;
            }
            return given;
        }));
        event.getDispatcher().register(root);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> action(
            String name, BiFunction<ServerPlayer, ResourceLocation, Techniques.Result> action) {
        return literal(name).then(argument("id", ResourceLocationArgument.id())
                .suggests((ctx, builder) -> SharedSuggestionProvider.suggestResource(
                        ctx.getSource().registryAccess().registryOrThrow(Techniques.KEY).keySet(), builder))
                .executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    var id = ResourceLocationArgument.getId(ctx, "id");
                    return feedback(player, id, action.apply(player, id));
                }));
    }

    static int feedback(ServerPlayer player, ResourceLocation id, Techniques.Result result) {
        String key = "technique.result." + result.name().toLowerCase(Locale.ROOT);
        if (result == Techniques.Result.NO_EFFECT && id != null) {
            var technique = Techniques.find(player, id);
            if (technique != null && technique.effect() == Technique.Behavior.BOLT) key = "technique.bolt_miss";
        }
        player.displayClientMessage(Component.translatable(key,
                id == null ? Component.empty() : Technique.name(id)), true);
        return switch (result) {
            case LEARNED, FAVORITED, UNFAVORITED, EQUIPPED, UNEQUIPPED, CAST -> 1;
            default -> 0;
        };
    }
}
