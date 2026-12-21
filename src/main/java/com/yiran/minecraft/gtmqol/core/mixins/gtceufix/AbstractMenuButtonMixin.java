package com.yiran.minecraft.gtmqol.core.mixins.gtceufix;

import brachy.modularui.widgets.menu.AbstractMenuButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Crash in GTCEu's multiblock preview ("ContextMenuButton#MutableBlockPos{...} is not in a valid state"): clicking the
 * block already selected rebuilds its candidate button under the same name, and the menu of the old one stays. The next
 * click closes that menu, and its button, no longer in the window, looks for the menu it is in. A removed button is in
 * none; {@code Menu.checkClose} has closed its own menu already. GTCEu has a TODO about it in
 * {@code MultiblockPreviewWidget.createSelectedBlockMenu}. Remove this mixin once that or ModularUI is fixed.
 */
// Untested: in the multiblock preview, click a block with several candidates twice, open its menu, click elsewhere
@Mixin(value = AbstractMenuButton.class, remap = false)
public class AbstractMenuButtonMixin {

    @Inject(method = "checkClose", at = @At("HEAD"), cancellable = true)
    private void gtmqol$skipRemovedButton(boolean soft, boolean requireNoHover, CallbackInfo ci) {
        if (!((AbstractMenuButton<?>) (Object) this).isValid()) ci.cancel();
    }
}
