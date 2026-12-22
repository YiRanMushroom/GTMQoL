package com.yiran.minecraft.gtmqol.core.mixins.jei;

import com.yiran.minecraft.gtmqol.core.GTMQoLMixinPlugin;
import mezz.jei.library.render.FluidTankRenderer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * GTCEu's mixin of the same name draws at the end of {@code render}, but JEI 15.74's bytecode keeps a number where
 * {@code this} was by then, so the class failed to load and joining a world crashed. Empty: it only makes
 * {@link GTMQoLMixinPlugin#preApply} run for this class, which moves the number to a variable of its own.
 * <p>
 * Remove once GTCEu fixes it (#5791).
 */
@Mixin(value = FluidTankRenderer.class, remap = false)
public class FluidTankRendererMixin {}
