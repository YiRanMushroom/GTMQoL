package com.yiran.minecraft.gtmqol.core.mixins.gtceufix;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * gtceu 1.20.1 bug: a formed multiblock whose chunk unloads updates its parts' looks, which reads their blocks and so
 * loads the chunk again; it unloads and loads forever, and every multiblock the players left takes server time (2 TPS
 * with 120 of them). 1.21 checks for it (#5032). Remove once that is in 1.20.1.
 */
@Mixin(value = MetaMachine.class, remap = false)
public class MetaMachineMixin {

    @WrapWithCondition(method = "setRenderState",
                       at = @At(value = "INVOKE",
                                target = "Lcom/gregtechceu/gtceu/api/machine/MetaMachine;scheduleRenderUpdate()V"))
    private boolean gtmqol$notWhileUnloading(MetaMachine machine) {
        if (!(machine.getLevel() instanceof ServerLevel level)) return true;
        var pos = machine.getBlockPos();
        return level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()),
                SectionPos.blockToSectionCoord(pos.getZ())) != null;
    }
}
