/*
 * Skip Empty Slot by Mya - MIT License
 */
package jp.mya.skipemptyslot.mixin;

import jp.mya.skipemptyslot.SettingsScreen;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 「操作設定」の一番下に「Skip Empty Slot」の項目を足す */
@Mixin(ControlsScreen.class)
public abstract class ControlsScreenMixin extends OptionsSubScreen {
    protected ControlsScreenMixin(Screen lastScreen, Options options, Component title) {
        super(lastScreen, options, title);
    }

    @Inject(method = "addOptions", at = @At("TAIL"))
    private void skip_empty_slot$addEntry(CallbackInfo ci) {
        if (this.list == null) return;
        Screen self = this;
        Button button = Button.builder(Component.literal("Skip Empty Slot"),
                b -> SettingsScreen.open(new SettingsScreen(self))).bounds(0, 0, 150, 20).build();
        this.list.addSmall(button, null);
    }
}
