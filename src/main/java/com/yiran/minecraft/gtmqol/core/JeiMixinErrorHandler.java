package com.yiran.minecraft.gtmqol.core;

import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.mixin.extensibility.IMixinErrorHandler;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Turns the failure of GTCEu's {@code jei.FluidHelperMixin} into a warning. ModularUI needs JEI 15.74.0.234 or newer,
 * where {@code FluidHelper.getTooltip} takes a list, but the mixin is written for JEI 15.20's tooltip builder, so the
 * game crashed on start with JEI installed. Without it, fluids in JEI lack the lines GTCEu adds (formula, temperature).
 * <p>
 * Remove once GTCEu fixes it (#5791).
 */
public class JeiMixinErrorHandler implements IMixinErrorHandler {

    private static final String BROKEN_MIXIN = "com.gregtechceu.gtceu.core.mixins.jei.FluidHelperMixin";

    @Override
    public ErrorAction onPrepareError(IMixinConfig config, Throwable th, IMixinInfo mixin, ErrorAction action) {
        return action;
    }

    @Override
    public ErrorAction onApplyError(String targetClassName, Throwable th, IMixinInfo mixin, ErrorAction action) {
        return mixin.getClassName().equals(BROKEN_MIXIN) ? ErrorAction.WARN : action;
    }
}
