package com.yiran.minecraft.gtmqol.core;

import com.yiran.minecraft.gtmqol.config.EarlyConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.Set;

/**
 * Skips the overclocking overhaul mixins of {@code gtmqol.mixins.json} when
 * {@link EarlyConfig#OVERCLOCKING_OVERHAUL} is off. Everything else in that config always applies and checks
 * {@code GTMQoLConfig} at runtime. Mixins in {@code mekanism/} and {@code jei/} target that mod's classes and only
 * apply when it is loaded.
 */
public class GTMQoLMixinPlugin extends GTMQoLMixinConfigPlugin {

    private static final Logger LOGGER = LogManager.getLogger("GTMQoL");

    private static final String PACKAGE = "com.yiran.minecraft.gtmqol.core.mixins.";
    private static final Set<String> OVERCLOCKING_MIXINS = Set.of(
            PACKAGE + "OverclockingLogicMixin",
            PACKAGE + "GTRecipeViewerWidgetMixin",
            PACKAGE + "GTRecipeModifiersMixin",
            PACKAGE + "ResearchOverclockMixin");

    @Override
    public void onLoad(String mixinPackage) {
        LOGGER.info("Overclocking overhaul {}", EarlyConfig.OVERCLOCKING_OVERHAUL ? "enabled" : "disabled");
        Mixins.registerErrorHandlerClass(JeiMixinErrorHandler.class.getName());
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.startsWith(PACKAGE + "mekanism.")) {
            return isModLoading("mekanism");
        }
        if (mixinClassName.startsWith(PACKAGE + "jei.")) {
            return isModLoading("jei");
        }
        return EarlyConfig.OVERCLOCKING_OVERHAUL || !OVERCLOCKING_MIXINS.contains(mixinClassName);
    }

    /** See {@code FluidTankRendererMixin}: runs before any mixin changes the class. */
    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (!mixinClassName.equals(PACKAGE + "jei.FluidTankRendererMixin")) return;
        for (var method : targetClass.methods) {
            if (!method.name.equals("render")) continue;
            int free = method.maxLocals;
            for (var instruction : method.instructions) {
                if (instruction instanceof VarInsnNode variable && variable.var == 0 &&
                        (variable.getOpcode() == Opcodes.ILOAD || variable.getOpcode() == Opcodes.ISTORE)) {
                    variable.var = free;
                    method.maxLocals = free + 1;
                }
            }
        }
    }
}
