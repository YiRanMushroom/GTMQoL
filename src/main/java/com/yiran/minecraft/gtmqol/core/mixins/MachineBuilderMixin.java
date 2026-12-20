package com.yiran.minecraft.gtmqol.core.mixins;

import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MachineBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MultiblockMachineBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.yiran.minecraft.gtmqol.api.generation.IDynamicGenerationHandler;
import com.yiran.minecraft.gtmqol.api.generation.RuntimeGeneration;
import com.yiran.minecraft.gtmqol.api.machine.MachineFeatures;
import com.yiran.minecraft.gtmqol.common.modular.ModularMachines;

import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = MachineBuilder.class, remap = false)
public abstract class MachineBuilderMixin implements IDynamicGenerationHandler {

    /** Recipe types are only resolved when the definition is created, in the machine registry event. */
    @Shadow
    @Final
    protected List<DeferredHolder<RecipeType<?>, GTRecipeType>> unresolvedRecipeTypes;

    @Shadow
    protected MachineInstanceFactory<? extends MetaMachine> instanceFactory;

    @Unique
    private boolean gtmqol$dynamicGenerated;

    @Override
    public void gtmqol$setDynamicallyGenerated(boolean dynamicGenerated) {
        this.gtmqol$dynamicGenerated = dynamicGenerated;
    }

    // Untested: with gtceu build 165 (the builder keeps no copy of the name), modular and gregified machines still
    // get their English names
    @Unique
    @Nullable
    private String gtmqol$langValue;

    @Override
    public @Nullable String gtmqol$langValue() {
        return gtmqol$langValue;
    }

    @Inject(method = "langValue", at = @At("HEAD"))
    private void gtmqol$keepLangValue(@Nullable String langValue, CallbackInfoReturnable<?> cir) {
        gtmqol$langValue = langValue;
    }

    /** Every machine this builder makes gets its {@link MachineFeatures} right after it is built. */
    @Inject(method = "register()Lcom/gregtechceu/gtceu/api/registry/registrate/entry/MachineEntry;",
            at = @At("HEAD"))
    private void gtmqol$addMachineFeatures(CallbackInfoReturnable<MachineEntry<?>> cir) {
        instanceFactory = MachineFeatures.wrap(instanceFactory);
    }

    // Full descriptor: there is also a synthetic bridge from Registrate's AbstractBuilder.register().
    // MultiblockMachineBuilder doesn't override register(), so multiblocks land here too.
    @Inject(method = "register()Lcom/gregtechceu/gtceu/api/registry/registrate/entry/MachineEntry;",
            at = @At("RETURN"))
    private void gtmqol$queueDynamicGeneration(CallbackInfoReturnable<MachineEntry<?>> cir) {
        MachineBuilder<?, ?, ?> self = (MachineBuilder<?, ?, ?>) (Object) this;
        if (gtmqol$dynamicGenerated) {
            RuntimeGeneration.addMachine(self, cir.getReturnValue());
        }
        if (!(self instanceof MultiblockMachineBuilder<?>)) {
            ModularMachines.queue(self.getOwner().getModid(), self.getName(), self.properties().tier(),
                    gtmqol$langValue, cir.getReturnValue(), unresolvedRecipeTypes);
        }
    }
}
