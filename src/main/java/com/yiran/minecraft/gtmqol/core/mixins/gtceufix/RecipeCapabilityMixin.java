package com.yiran.minecraft.gtmqol.core.mixins.gtceufix;

import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.content.Content;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * gtceu 1.20.1 bug (#5783): what a capability shows as stacks in the recipe viewer is asked for with the whole
 * {@link Content} instead of what is in it. Capabilities that refuse unknown objects, as ours do, throw, and EMI drops
 * the rest of GTCEu's plugin: most GT recipes are missing. Not reported upstream (2026-12-21). Remove once fixed.
 */
@Mixin(value = RecipeCapability.class, remap = false)
public class RecipeCapabilityMixin {

    @ModifyArg(method = { "getRecipeViewerStacks(Lcom/gregtechceu/gtceu/api/recipe/content/Content;)Ljava/util/List;",
            "getRecipeViewerFluidStacks(Lcom/gregtechceu/gtceu/api/recipe/content/Content;)Ljava/util/List;" },
               at = @At(value = "INVOKE",
                        target = "Lcom/gregtechceu/gtceu/api/capability/recipe/RecipeCapability;of(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object gtmqol$unwrap(Object content) {
        return ((Content) content).content();
    }
}
