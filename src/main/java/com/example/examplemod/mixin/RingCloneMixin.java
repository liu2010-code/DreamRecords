package com.example.examplemod.mixin;

import com.example.examplemod.storage.RingItem;
import com.example.examplemod.storage.StorageRings;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
abstract class RingCloneMixin {
    @Inject(method="clicked",at=@At("HEAD"),cancellable=true)
    private void cloneEmptyRing(int index,int button,ClickType type,Player player,CallbackInfo ci) {
        if (type!=ClickType.CLONE || !player.getAbilities().instabuild) return;
        var menu=(AbstractContainerMenu)(Object)this;
        if (index<0 || index>=menu.slots.size() || !menu.getCarried().isEmpty()) return;
        var source=menu.getSlot(index).getItem();
        if (source.getItem() instanceof RingItem) {
            var blank=source.copyWithCount(1);
            blank.remove(StorageRings.KEY.get());
            menu.setCarried(blank);
            ci.cancel();
        }
    }
}
