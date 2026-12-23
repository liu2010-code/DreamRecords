package com.example.examplemod.cultivation;

import static com.example.examplemod.DreamRecords.*;
import com.example.examplemod.quest.SpecialQuests;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = MODID)
public final class BreakthroughRitual {
    private record Trial(Rank rank, ResourceKey<Level> dimension, Vec3 origin, BlockPos altar, int start, int focus) {}
    private static final Supplier<AttachmentType<Trial>> TRIAL = Cultivation.ATTACHMENTS.register("breakthrough_trial",
            () -> AttachmentType.builder(() -> new Trial(Rank.FIRST, Level.OVERWORLD, Vec3.ZERO, BlockPos.ZERO, 0, 0)).build());

    private static final Supplier<AttachmentType<Long>> ENDS_AT = Cultivation.ATTACHMENTS.register("trial_ends_at",
            () -> AttachmentType.builder(() -> 0L).sync((owner, viewer) -> owner == viewer,
                    net.minecraft.network.codec.ByteBufCodecs.VAR_LONG).build());
    public static long remaining(net.minecraft.world.entity.player.Player player) {
        return Math.clamp(player.getData(ENDS_AT) - player.level().getGameTime(), 0L, 80L);
    }
    private static void finish(ServerPlayer player) {
        player.removeData(TRIAL);
        player.removeData(ENDS_AT);
    }
    public static void register() {} // Initialize the attachments before the register event.
    public static int materials(Rank rank) { return 1 + rank.realm().ordinal(); }

    public static int start(ServerPlayer p) {
        if (!Cultivation.inDream(p)) {
            p.displayClientMessage(Component.literal("只有在梦境中才能修炼和突破。"), true);
            return 0;
        }
        var data = Cultivation.get(p);
        if (!p.isAlive() || p.isSpectator() || p.isPassenger()) return tell(p, "inactive");
        if (p.hasData(TRIAL)) return tell(p, "busy");
        if (data.rank().isLast()) return tell(p, "final");
        if (data.rank().entersAscension())
            p.sendSystemMessage(Component.translatable("ritual.instructions", materials(data.rank())));
        if (!SpecialQuests.canAdvance(p, data.rank(), true)) return 0;
        if (data.experience() < data.stats().breakthroughXp() || data.qi() < data.stats().breakthroughQi()) return tell(p, "resources");
        BlockPos altar = p.blockPosition().below();
        if (!p.level().getBlockState(altar).is(Blocks.CHISELED_STONE_BRICKS) || !p.onGround()) return tell(p, "altar");
        int count = materials(data.rank());
        var stack = p.getMainHandItem();
        if (!stack.is(RAW_LING_STONE_ITEM.get()) || stack.getCount() < count) {
            p.sendSystemMessage(Component.translatable("ritual.material", count));
            return 0;
        }
        stack.consume(count, p);
        p.setData(TRIAL, new Trial(data.rank(), p.level().dimension(), p.position(), altar, p.tickCount, 0));
        p.setData(ENDS_AT, p.level().getGameTime() + 80L);
        tell(p, "begin");
        return 1;
    }

    private static int tell(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.translatable("ritual." + key));
        return 0;
    }

    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.hasData(TRIAL)) return;
        Trial t = p.getData(TRIAL);
        int age = p.tickCount - t.start();
        if (!p.isAlive() || p.isSpectator() || p.isPassenger() || p.hurtTime > 0 || p.level().dimension() != t.dimension()
                || p.position().distanceToSqr(t.origin()) > .65 || !p.level().getBlockState(t.altar()).is(Blocks.CHISELED_STONE_BRICKS)
                || !Cultivation.get(p).rank().equals(t.rank())) {
            finish(p);
            tell(p, "failed");
            return;
        }
        boolean aligned = age <= 40 ? p.getXRot() < -35 : p.isShiftKeyDown();
        int focus = t.focus() + (aligned ? 1 : 0);
        if (age == 40) tell(p, "ground");
        if (age % 8 == 0) RealmCombat.ring(p.serverLevel(), p.position(), 1.1, RealmCombat.RITUAL_SPARK.get());
        if (age < 80) {
            p.setData(TRIAL, new Trial(t.rank(), t.dimension(), t.origin(), t.altar(), t.start(), focus));
            return;
        }
        finish(p);
        if (focus < 60 || Cultivation.breakthrough(p) != Cultivation.Result.SUCCESS) {
            tell(p, "failed");
            return;
        }
        var next = Cultivation.get(p).rank();
        p.sendSystemMessage(Component.translatable("cultivation.advanced", next.name()));
        if (next.realm() != t.rank().realm()) p.sendSystemMessage(Component.translatable("flight.unlock." + next.realm().ordinal()));
        for (var ability : CultivationAbility.values()) {
            if (!ability.unlocked(t.rank()) && ability.unlocked(next)) p.sendSystemMessage(ability.nameComponent());
        }
        RealmCombat.ring(p.serverLevel(), p.position(), 2.4, RealmCombat.RITUAL_SPARK.get());
    }
}
