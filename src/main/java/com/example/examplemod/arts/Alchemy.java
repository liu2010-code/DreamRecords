package com.example.examplemod.arts;

import static com.example.examplemod.DreamRecords.MODID;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.quest.ArtCommission;
import com.example.examplemod.technique.Technique;
import com.example.examplemod.mineral.OreQuality;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = MODID)
public final class Alchemy {
    @SubscribeEvent public static void furnace(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !e.getEntity().isShiftKeyDown()
                || !e.getLevel().getBlockState(e.getPos()).is(Blocks.CAULDRON)
                || !(e.getItemStack().is(Items.SWEET_BERRIES) || e.getItemStack().is(Items.GLOW_BERRIES)
                    || e.getItemStack().is(Arts.mineral("seven_leaf")))) return;
        if (e.getEntity() instanceof ServerPlayer p) brew(p, e.getPos());
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
    }

    static boolean brew(ServerPlayer p, BlockPos pos) {
        if (!p.isAlive() || p.isSpectator() || !p.level().getBlockState(pos).is(Blocks.CAULDRON)) return false;
        var heat = p.level().getBlockState(pos.below());
        if (!CampfireBlock.isLitCampfire(heat)) return Arts.tell(p, "炉底需要点燃的营火。");
        var herb = p.getMainHandItem();
        boolean qi = herb.is(Items.GLOW_BERRIES);
        boolean medicinal = herb.is(Arts.mineral("seven_leaf"));
        if (!qi && !medicinal && !herb.is(Items.SWEET_BERRIES)) return false;
        int rank = Cultivation.get(p).rank().index();
        if (qi && rank < 1) return Arts.tell(p, "凝气丹需要炼气中期。");
        var jade = p.getOffhandItem();
        boolean refined = jade.is(Arts.mineral("wood_jade"));
        if (!refined && !jade.is(Arts.mineral("raw_wood_jade"))) return Arts.tell(p, "副手需要一份粗青木灵晶或青木灵晶。");
        if (!Cultivation.spendQi(p, 3)) return Arts.tell(p, "开炉需要三点灵气。");
        int grade = Math.min(3, 1 + (refined ? 1 : 0) + (medicinal ? 1 : 0) + rank / 6 + Arts.affinity(p, Technique.Category.HEART));
        var pill = new ItemStack(Arts.mineral("spring_elixir"));
        var tag = new CompoundTag();
        tag.putInt("ElixirGrade", grade);
        tag.putBoolean("QiElixir", qi);
        OreQuality.mark(pill, OreQuality.grade(jade), OreQuality.known(jade));
        if (!qi) OreQuality.finish(p.registryAccess(), "elixir_duration", pill);
        pill.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        pill.set(DataComponents.CUSTOM_NAME, Component.literal((qi ? "凝气丹" : "还春丹") + " · " + new String[]{"凡品","良品","上品"}[grade - 1]));
        herb.consume(1, p);
        jade.consume(1, p);
        Arts.give(p, pill);
        ArtCommission.ALCHEMY.complete(p);
        return true;
    }

    public static void consume(ServerPlayer p, ItemStack pill) {
        var tag = pill.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        int grade = Mth.clamp(tag.getInt("ElixirGrade"), 1, 3);
        if (tag.getBoolean("QiElixir")) Cultivation.restoreQi(p, 8 * grade);
        else p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, OreQuality.effective(pill, 160 * grade)));
    }
}
