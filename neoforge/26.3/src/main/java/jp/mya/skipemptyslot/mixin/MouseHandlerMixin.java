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
    /** ホイールで次のスロットを決めるところを、空きを飛ばす版に差し替える */
    @Redirect(method = "onScroll", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/ScrollWheelHandler;getNextScrollWheelSelection(DII)I"))
    private int skip_empty_slot$next(double amount, int selected, int size) {
        return SkipEmptySlot.next(amount, selected, size);
    }
}
