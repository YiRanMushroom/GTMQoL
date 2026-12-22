package com.yiran.minecraft.gtmqol.core.mixins.gtceufix;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.yiran.minecraft.gtmqol.common.overclock.Overclocking;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * gtceu bug: {@code getTotalRuns} multiplies parallels, subtick parallels and batch parallels as ints, so above 2^31
 * crafts it wraps to a negative number: the chance rolls of a negative number of runs give no chanced outputs, and
 * the machine window shows negative total runs. Saturate at {@link Overclocking#MAX_PARALLELS} instead: a fallback,
 * as {@code ParallelLogicMixin} keeps the product below it ({@link Overclocking#room}). Remove once gtceu fixes it.
 */
@Mixin(value = GTRecipe.class, remap = false)
public abstract class GTRecipeMixin {

    @ModifyReturnValue(method = "getTotalRuns", at = @At("RETURN"))
    private int gtmqol$saturate(int wrapped) {
        return Overclocking.crafts((GTRecipe) (Object) this);
    }
}
