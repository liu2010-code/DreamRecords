package com.example.examplemod.mineral;

import com.example.examplemod.heritage.Journal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.core.component.DataComponents;

/** An attuned personal hold. Multiple rings open the same nine slots for their wearer. */
final class HoldfastRing extends Item {
    HoldfastRing() { super(new Properties().stacksTo(1)); }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer owner) {
            if (owner.isShiftKeyDown() && com.example.examplemod.quest.StoryJournal.takeThread(owner))
                return InteractionResultHolder.success(player.getItemInHand(hand));
            var title = getDescription();
            owner.openMenu(new SimpleMenuProvider((id, inv, user) -> {
                var hold = new SimpleContainer(9) {
                    @Override public void setChanged() {
                        super.setChanged();
                        Journal.pages(owner).put("MineralRingHold", ContainerHelper.saveAllItems(new CompoundTag(), getItems(), owner.registryAccess()));
                    }
                };
                ContainerHelper.loadAllItems(Journal.pages(owner).getCompound("MineralRingHold"), hold.getItems(), owner.registryAccess());
                return new DispenserMenu(id, inv, hold) {
                    @Override protected Slot addSlot(Slot slot) {
                        if (slot.container == hold) return super.addSlot(new Slot(hold,slot.getContainerSlot(),slot.x,slot.y) {
                            @Override public boolean mayPlace(ItemStack stack) {
                                return stack.canFitInsideContainerItems() && !(stack.getItem() instanceof BundleItem)
                                        && !stack.has(DataComponents.CONTAINER) && !stack.has(DataComponents.BUNDLE_CONTENTS);
                            }
                        });
                        return super.addSlot(slot);
                    }
                    @Override public boolean stillValid(Player user) { return user.isAlive() && user.getItemInHand(hand).is(HoldfastRing.this); }
                };
            },title));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("mineral.use.holdfast_ring"));
    }
    @Override public boolean canFitInsideContainerItems() { return false; }
}
