package com.example.examplemod.cultivation;

import static com.example.examplemod.DreamRecords.MODID;
import static net.minecraft.commands.Commands.literal;

import com.example.examplemod.quest.SpecialQuests;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = MODID)
public final class CultivationCommands {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        var root = literal("cultivation").executes(ctx -> status(ctx.getSource().getPlayerOrException()));
        root.then(literal("status").executes(ctx -> status(ctx.getSource().getPlayerOrException())));
        root.then(literal("ring").then(net.minecraft.commands.Commands.argument("slot",
                com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 40)).executes(ctx ->
                com.example.examplemod.storage.RingItem.open(ctx.getSource().getPlayerOrException(),
                        com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "slot")) ? 1 : 0)));
        root.then(literal("breakthrough").executes(ctx -> BreakthroughRitual.start(ctx.getSource().getPlayerOrException())));
        root.then(literal("dash").executes(ctx -> SwordFlight.dash(ctx.getSource().getPlayerOrException())));
        root.then(literal("land").executes(ctx -> SwordFlight.land(ctx.getSource().getPlayerOrException())));
        var use = literal("use");
        for (var ability : CultivationAbility.values()) {
            use.then(literal(ability.id).executes(ctx -> report(ctx.getSource(),
                    Cultivation.use(ctx.getSource().getPlayerOrException(), ability), Component.translatable("cultivation.used", ability.nameComponent()))));
        }
        event.getDispatcher().register(root.then(use));
    }

    private static int report(CommandSourceStack source, Cultivation.Result result, Component success) {
        if (result == Cultivation.Result.SUCCESS) {
            source.sendSuccess(() -> success, false);
            return 1;
        }
        source.sendFailure(Component.translatable("cultivation.result." + result.name().toLowerCase(Locale.ROOT)));
        return 0;
    }

    private static int status(ServerPlayer p) {
        var data = Cultivation.get(p);
        var stats = data.stats();
        SpecialQuests.canAdvance(p, data.rank(), true);
        if (!data.rank().isLast()) p.sendSystemMessage(Component.translatable("ritual.instructions", BreakthroughRitual.materials(data.rank())));
        p.sendSystemMessage(Component.translatable("cultivation.status", data.rank().name(), data.experience(), data.qi(), stats.maxQi(), stats.regenPerSecond()));
        if (!data.rank().isLast()) p.sendSystemMessage(Component.translatable("cultivation.requirements", stats.breakthroughXp(), stats.breakthroughQi(), stats.practicePerSecond()));
        for (var ability : CultivationAbility.values()) {
            p.sendSystemMessage(Component.translatable(ability.unlocked(data.rank()) ? "cultivation.available" : "cultivation.locked",
                    ability.nameComponent(), ability.cost(), ability.unlockRank().name(), ability.id));
        }
        return 1;
    }
    private CultivationCommands() {}
}
