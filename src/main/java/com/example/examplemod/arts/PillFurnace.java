package com.example.examplemod.arts;

import static com.example.examplemod.DreamRecords.*;
import com.example.examplemod.arts.SpiritHerbs.Herb;
import com.example.examplemod.cultivation.*;
import com.example.examplemod.quest.ArtCommission;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;

public final class PillFurnace extends Block {
    static final List<Supplier<PillFurnace>> FURNACES = new ArrayList<>();
    static final List<Supplier<Item>> ADVANCE = new ArrayList<>();
    static Supplier<Item> bottle;
    final int tier;

    private PillFurnace(int tier) {
        super(Properties.of().strength(3.5f).sound(SoundType.METAL).noOcclusion().lightLevel(s -> 8));
        this.tier = tier;
    }

    static void register() {
        bottle = ITEMS.registerSimpleItem("jade_bottle",new Item.Properties().stacksTo(16));
        for (var realm : Rank.Realm.values()) {
            int tier = realm.ordinal();
            String id = "pill_furnace_" + tier;
            var furnace = BLOCKS.register(id, () -> new PillFurnace(tier));
            FURNACES.add(furnace);
            ITEMS.registerSimpleBlockItem(id, furnace);
            ADVANCE.add(ITEMS.register("advance_pill_" + tier, () -> new Pill(null,tier)));
        }
    }

    static void display(CreativeModeTab.Output output) {
        output.accept(bottle.get());
        FURNACES.forEach(f -> output.accept(f.get()));
        ADVANCE.forEach(p -> output.accept(p.get()));
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                                         Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p) brew(p);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    boolean brew(ServerPlayer p) {
        if (!p.isAlive() || p.isSpectator() || !RealmRules.require(p,tier)) return false;
        var main = p.getMainHandItem();
        var reagent = p.getOffhandItem();
        for (var h : Herb.values()) {
            if (!main.is(h.crop.get().asItem())) continue;
            if (h.tier > tier) return Arts.tell(p,"炉阶不足，请换用更高阶的丹炉。");
            boolean advance = reagent.is(Arts.mineral("wood_jade"));
            boolean liquid = !advance && h.liquid();
            var binder = Arts.mineral("elixir_binder");
            if (liquid && !reagent.is(bottle.get())) return Arts.tell(p,"此方只出灵液，副手须持空玉瓶。");
            if (!advance && !liquid && !reagent.is(binder)) return Arts.tell(p,"此方只出丹丸，副手须持三相丹砂。");
            var powder = liquid ? p.getInventory().items.stream().filter(s -> s.is(binder)).findFirst().orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
            if (liquid && powder.isEmpty()) return Arts.tell(p,"玉瓶承液还需背包中一份三相丹砂。");
            int count = advance ? 8 : 1;
            if (main.getCount() < count) return Arts.tell(p,"破境丹需要八株同种灵药。");
            if (!Cultivation.spendQi(p,3)) return Arts.tell(p,"开炉需要三点灵气。");
            var result = new ItemStack(advance ? ADVANCE.get(h.tier).get() : h.medicine.get());
            if (liquid) powder.consume(1,p);
            main.consume(count,p);
            reagent.consume(1,p);
            Arts.give(p,result);
            ArtCommission.ALCHEMY.complete(p);
            return true;
        }
        return Arts.tell(p,"主手灵药，按方配三相丹砂或玉瓶。另有破境方：八株同种灵药配一枚青木灵晶。");
    }

    static final class Pill extends Item {
        final Herb source;
        final int tier;
        final boolean liquid;
        Pill(Herb source,int tier) {
            super(new Properties().stacksTo(16));
            this.liquid = source != null && source.liquid();
            this.source = source;
            this.tier = tier;
        }
        private Holder<MobEffect> effect() {
            return switch (source) {
                case CLOUD_PEAKS, CELESTIAL_TERRACE -> MobEffects.SLOW_FALLING;
                case MIST_MEADOW, JADE_BAMBOO -> MobEffects.MOVEMENT_SPEED;
                case HERBAL_CREEK, SPIRIT_FOREST, STAR_TARN -> MobEffects.REGENERATION;
                case GLACIAL_GROTTO, LAST_TIDE -> MobEffects.WATER_BREATHING;
                case SUNKEN_PORT, DEEP_NECROPOLIS -> MobEffects.NIGHT_VISION;
                case ANCIENT_SNOWPEAKS, WITHERED_WOODS -> MobEffects.DIG_SPEED;
                case PINE_RIDGE, CHAOS_RIFT -> MobEffects.DAMAGE_BOOST;
            };
        }
        private int seconds() {
            return switch (source) {
                case PINE_RIDGE, CHAOS_RIFT, HERBAL_CREEK, SPIRIT_FOREST, STAR_TARN -> 8 + tier * 2;
                default -> 30 + 15 * tier;
            };
        }
        private int amplifier() {
            return switch (source) {
                case CLOUD_PEAKS, CELESTIAL_TERRACE, GLACIAL_GROTTO, LAST_TIDE, SUNKEN_PORT, DEEP_NECROPOLIS -> 0;
                default -> tier / 3;
            };
        }
        @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(RealmRules.minimum(tier));
            if (source == null) lines.add(Component.literal("仅限同境 · 永久晋升一阶，仍需突破灵气及前置任务"));
            else lines.add(Component.translatable(effect().value().getDescriptionId()).append(" " + (amplifier()+1) + " · " + seconds() + " 秒"));
        }
        @Override public UseAnim getUseAnimation(ItemStack stack) { return liquid ? UseAnim.DRINK : UseAnim.NONE; }
        @Override public int getUseDuration(ItemStack stack, LivingEntity user) { return liquid ? 24 : 0; }
        @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
            if (!liquid || !(user instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator()
                    || !RealmRules.require(p,tier) || p.getCooldowns().isOnCooldown(this)) return stack;
            p.addEffect(new MobEffectInstance(effect(),seconds()*20,amplifier()));
            p.getCooldowns().addCooldown(this,60);
            if (p.getAbilities().instabuild) return stack;
            stack.shrink(1);
            var empty = new ItemStack(bottle.get());
            if (stack.isEmpty()) return empty;
            Arts.give(p,empty);
            return stack;
        }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            var stack = player.getItemInHand(hand);
            if (player instanceof ServerPlayer p) {
                if (!p.isAlive() || p.isSpectator() || !RealmRules.require(p,tier) || p.getCooldowns().isOnCooldown(this))
                    return InteractionResultHolder.fail(stack);
                if (liquid) return ItemUtils.startUsingInstantly(level,player,hand);
                if (source == null) {
                    if (RealmRules.tier(p) != tier || Cultivation.pillBreakthrough(p) != Cultivation.Result.SUCCESS) {
                        Arts.tell(p,"破境丹仅在梦境生效，请检查同境要求、灵气、境界上限及羽化任务。");
                        return InteractionResultHolder.fail(stack);
                    }
                    p.displayClientMessage(Cultivation.get(p).rank().name(),true);
                } else p.addEffect(new MobEffectInstance(effect(), seconds()*20, amplifier()));
                stack.consume(1,p);
                p.getCooldowns().addCooldown(this,60);
            }
            if (liquid) return ItemUtils.startUsingInstantly(level,player,hand);
            return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
        }
    }
}
