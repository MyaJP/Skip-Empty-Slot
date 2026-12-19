/*
 * Skip Empty Slot by Mya - MIT License
 */
package jp.mya.skipemptyslot.mixin;

import jp.mya.skipemptyslot.SkipEmptySlot;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 毎ティック、ホットバーの変化を確認する */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void skip_empty_slot$tick(CallbackInfo ci) {
        SkipEmptySlot.onClientTick();
    }

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void skip_empty_slot$beforeKeys(CallbackInfo ci) {
        SkipEmptySlot.beforeKeybinds();
    }

    @Inject(method = "handleKeybinds", at = @At("RETURN"))
    private void skip_empty_slot$afterKeys(CallbackInfo ci) {
        SkipEmptySlot.afterKeybinds();
    }
}
