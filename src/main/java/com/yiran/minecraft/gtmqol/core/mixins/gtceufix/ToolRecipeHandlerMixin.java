package com.yiran.minecraft.gtmqol.core.mixins.gtceufix;

import com.gregtechceu.gtceu.api.capability.IElectricItem;
import com.gregtechceu.gtceu.data.recipe.generated.ToolRecipeHandler;

import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * gtceu 1.21 bug: a charged power unit couldn't be crafted into an electric tool. Reading a stack's electric item
 * writes an empty charge component to it, and {@code addElectricToolRecipe} uses that same stack as the ingredient,
 * which then asks for exactly that component. Not reported upstream (2026-12-21). Remove once gtceu fixes it.
 */
// Untested: a charged and an empty power unit both craft an electric drill, which keeps the charge
@Mixin(value = ToolRecipeHandler.class, remap = false)
public class ToolRecipeHandlerMixin {

    @WrapOperation(method = "addElectricToolRecipe",
                   at = @At(value = "INVOKE",
                            target = "Lcom/gregtechceu/gtceu/api/capability/GTCapabilityHelper;getElectricItem(Lnet/minecraft/world/item/ItemStack;)Lcom/gregtechceu/gtceu/api/capability/IElectricItem;"))
    private static IElectricItem gtmqol$readFromCopy(ItemStack powerUnit, Operation<IElectricItem> original) {
        return original.call(powerUnit.copy());
    }
}
