package com.yiran.minecraft.gtmqol.common.voidminer;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

import com.yiran.minecraft.gtmqol.GTMQoL;
import com.yiran.minecraft.gtmqol.GTMQoLAddon;
import com.yiran.minecraft.gtmqol.common.assembler.MagicalAssembler;
import com.yiran.minecraft.gtmqol.common.multiblock.CyclicMultiblockMachine;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.gear;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.plateDouble;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.*;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;

/** The Void Miner's registration, lang and recipe. */
// Untested: miner and fishing pond still form, run and open their popups after the move
public final class VoidMiner {

    public static MachineEntry<MultiblockMachineDefinition> VOID_MINER;

    private VoidMiner() {}

    public static void init() {
        // Shaped like GTCEu's EV Large Miner, in steel.
        VOID_MINER = GTMQoLAddon
                .multiblock("void_miner", VoidMinerMachine::new)
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeType(GTRecipeTypes.DUMMY_RECIPES)
                .tooltips(Component.translatable(VoidMinerMachine.KEY + "tooltip.0"),
                        Component.translatable(VoidMinerMachine.KEY + "tooltip.1",
                                FormattingUtil.formatNumbers(VoidMinerMachine.EU_PER_STACK),
                                VoidMinerMachine.CYCLE_TICKS / 20),
                        Component.translatable(VoidMinerMachine.KEY + "tooltip.2"))
                .appearanceBlock(CASING_STEEL_SOLID)
                .pattern(definition -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                        .slice("XXX", "#F#", "#F#", "#F#", "###", "###", "###")
                        .slice("XXX", "FCF", "FCF", "FCF", "#F#", "#F#", "#F#")
                        .slice("XSX", "#F#", "#F#", "#F#", "###", "###", "###")
                        .where('S', controller(definition))
                        .where('X', blocks(CASING_STEEL_SOLID.get())
                                .and(abilities(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1)))
                        .where('C', blocks(CASING_STEEL_SOLID.get()))
                        .where('F', frames(Steel))
                        .where('#', any())
                        .build())
                .allowExtendedFacing(true)
                .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                .model(createWorkableCasingMachineModel(GTCEu.id("block/casings/solid/machine_casing_solid_steel"),
                        GTCEu.id("block/multiblock/large_miner"))
                        .andThen((ctx, prov, modelBuilder) -> {
                            // same as GTCEu's large miner: the formed model has the drill
                            modelBuilder.replaceForAllStates((state, models) -> {
                                if (!state.getValue(GTMachineModelProperties.IS_FORMED)) {
                                    return models;
                                }
                                var parentModel = prov.models()
                                        .getExistingFile(GTCEu.id("block/machine/large_miner_active"));
                                for (ConfiguredModel model : models) {
                                    ((BlockModelBuilder) model.model).parent(parentModel);
                                }
                                return models;
                            });
                        }))
                .langValue("Void Miner")
                .register();

        var lang = GTMQoLAddon.registrate();
        String key = VoidMinerMachine.KEY;
        lang.addRawLang(key + "tooltip.0",
                "Mines the ores of its dimension's GregTech veins out of thin air, by vein weight.");
        lang.addRawLang(key + "tooltip.1",
                "%s EU per stack from its wireless network, paid up front. %s s per cycle.");
        lang.addRawLang(key + "tooltip.2",
                "Each cycle mines several stacks of one ore. Stopping finishes the current cycle.");
        CyclicMultiblockMachine.addLang(key, "Mining: %s / %s s", "Output full: %s ores left");
        lang.addRawLang(key + "status.no_network", "No wireless network bound");
        lang.addRawLang(key + "status.not_enough_eu", "Not enough EU in the network");
        lang.addRawLang(key + "status.no_ores", "No ore veins in this dimension");
        lang.addRawLang(key + "settings", "%s × %s stacks, %s EU per cycle");
        lang.addRawLang(key + "preview", "Ores");
        lang.addRawLang(key + "config", "Settings");
        lang.addRawLang(key + "preview.title", "Ore chances");
        lang.addRawLang(key + "preview.empty", "No ore veins in this dimension");
        lang.addRawLang(key + "config.title", "Settings (Shift: ±8 / ±64, Ctrl: ×2 / ÷2)");
        lang.addRawLang(key + "config.operations", "Operations: %s");
        lang.addRawLang(key + "config.multiplier", "Stacks per ore: %s");
    }

    public static void addRecipes(RecipeOutput provider) {
        // Makeable at LV without chips (no GaAs in a skyblock).
        MagicalAssembler.RECIPE_TYPE.recipeBuilder(GTMQoL.id("void_miner"))
                .inputItems(GTMachines.MINER[LV], 4)
                .inputItems(CustomTags.LV_CIRCUITS, 16)
                .inputItems(GTItems.ELECTRIC_MOTOR_LV, 16)
                .inputItems(GTItems.ELECTRIC_PISTON_LV, 16)
                .inputItems(GTItems.CONVEYOR_MODULE_LV, 16)
                .inputItems(CASING_STEEL_SOLID.asItem(), 16)
                .inputItems(plateDouble, Steel, 64)
                .inputItems(gear, Steel, 16)
                .outputItems(VOID_MINER)
                .duration(1200)
                .save(provider);
    }
}
