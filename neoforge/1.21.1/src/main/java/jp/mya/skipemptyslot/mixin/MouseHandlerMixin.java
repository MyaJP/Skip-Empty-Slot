/*
 * Skip Empty Slot by Mya - MIT License
 */
package jp.mya.skipemptyslot.mixin;

import jp.mya.skipemptyslot.SkipEmptySlot;
import net.minecraft.client.MouseHandler;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    /** 1.21.1：Inventory.swapPaint の代わりに、空きを飛ばして選ぶ */
    @Redirect(method = "onScroll", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;swapPaint(D)V"))
    private void skip_empty_slot$swapPaint(Inventory inventory, double amount) {
        inventory.selected = SkipEmptySlot.next(amount, inventory.selected, Inventory.getSelectionSize());
    }
}
