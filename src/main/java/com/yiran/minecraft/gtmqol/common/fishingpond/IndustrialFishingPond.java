package com.yiran.minecraft.gtmqol.common.fishingpond;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.OriginOffset;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.network.chat.Component;

import com.yiran.minecraft.gtmqol.GTMQoL;
import com.yiran.minecraft.gtmqol.GTMQoLAddon;
import com.yiran.minecraft.gtmqol.common.assembler.MagicalAssembler;
import com.yiran.minecraft.gtmqol.common.multiblock.CyclicMultiblockMachine;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.plateDouble;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.*;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;

/** The Industrial Fishing Pond's registration, lang and recipe. */
public final class IndustrialFishingPond {

    public static MachineEntry<MultiblockMachineDefinition> INDUSTRIAL_FISHING_POND;

    private IndustrialFishingPond() {}

    public static void init() {
        // GTCEu's Large Chemical Bath, widened: a 5 × 5 × 4 cavity (vanilla's open water check), open on top.
        INDUSTRIAL_FISHING_POND = GTMQoLAddon
                .multiblock("industrial_fishing_pond", IndustrialFishingPondMachine::new)
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeType(GTRecipeTypes.DUMMY_RECIPES)
                .tooltips(
                        Component.translatable(IndustrialFishingPondMachine.KEY + "tooltip.0",
                                IndustrialFishingPondMachine.CYCLE_TICKS / 20),
                        Component.translatable(IndustrialFishingPondMachine.KEY + "tooltip.1",
                                FormattingUtil.formatNumbers(IndustrialFishingPondMachine.EU_PER_FISH),
                                IndustrialFishingPondMachine.TREASURE_COST_MULTIPLIER),
                        Component.translatable(IndustrialFishingPondMachine.KEY + "tooltip.2"),
                        Component.translatable(IndustrialFishingPondMachine.KEY + "tooltip.3"))
                .appearanceBlock(GCYMBlocks.CASING_WATERTIGHT)
                // startOffset is the controller -> first block of the first slice: the back wall is 6 slices behind
                // (1 + 5 repeats), S is in string 1 and char 3. Without it gtceu guesses from the controller's slice
                // index, which counts the repeatable slice once.
                .pattern(definition -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                        .startOffset(OriginOffset.of(BACK, 6).move(DOWN, 1).move(LEFT, 3))
                        .slice("XXXXXXX", "XXXXXXX", "XXXXXXX", "XXXXXXX", "XXXXXXX")
                        .sliceRepeatable(5, 5, "XXXXXXX", "X     X", "X     X", "X     X", "X     X")
                        .slice("XXXXXXX", "XXXSXXX", "XXXXXXX", "XXXXXXX", "XXXXXXX")
                        .where('S', controller(definition))
                        .where('X', blocks(GCYMBlocks.CASING_WATERTIGHT.get()).setMinGlobalLimited(100)
                                .and(abilities(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                                .and(abilities(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1).setPreviewCount(1)))
                        .where(' ', air())
                        .build())
                .hasBER(true)
                .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                .model(createWorkableCasingMachineModel(GTCEu.id("block/casings/gcym/watertight_casing"),
                        GTCEu.id("block/multiblock/gcym/large_chemical_bath"))
                        .andThen(b -> b.addDynamicRenderer(IndustrialFishingPondWaterRender::new)))
                .langValue("Industrial Fishing Pond")
                .register();

        var lang = GTMQoLAddon.registrate();
        String key = IndustrialFishingPondMachine.KEY;
        lang.addRawLang(key + "tooltip.0",
                "Fishes with the rod in its controller every %s s. The rod takes no damage.");
        lang.addRawLang(key + "tooltip.1",
                "%s EU per roll, %s× in treasure mode. Lure lowers the cost, Luck of the Sea applies.");
        lang.addRawLang(key + "tooltip.2",
                "Uses all the energy its Energy Hatches deliver: twice the energy, twice the loot.");
        lang.addRawLang(key + "tooltip.3", "Never loses progress for lack of power.");
        CyclicMultiblockMachine.addLang(key, "Fishing: %s / %s s", "Output full: %s items left");
        lang.addRawLang(key + "status.no_rod", "No fishing rod");
        lang.addRawLang(key + "buffer", "Buffer: %s / %s EU");
        lang.addRawLang(key + "settings", "%s rolls per cycle, %s");
        lang.addRawLang(key + "mode.normal", "no treasure");
        lang.addRawLang(key + "mode.treasure", "with treasure");
        lang.addRawLang(key + "rod", "Fishing rod");
        lang.addRawLang(key + "config", "Settings");
        lang.addRawLang(key + "treasure.on", "Treasure mode: on. Treasure loot at 4× EU");
        lang.addRawLang(key + "treasure.off", "Treasure mode: off");
        lang.addRawLang(key + "config.title", "Settings (Shift: ±8, Ctrl: ×2 / ÷2)");
        lang.addRawLang(key + "config.rolls", "Rolls per cycle: %s");
    }

    public static void addRecipes(RecipeOutput provider) {
        MagicalAssembler.RECIPE_TYPE.recipeBuilder(GTMQoL.id("industrial_fishing_pond"))
                .inputItems(GTMachines.FISHER[EV], 4)
                .inputItems(CustomTags.EV_CIRCUITS, 8)
                .inputItems(GTItems.ELECTRIC_PUMP_EV, 8)
                .inputItems(GTItems.ROBOT_ARM_EV, 4)
                .inputItems(GCYMBlocks.CASING_WATERTIGHT.asItem(), 32)
                .inputItems(plateDouble, Titanium, 32)
                .inputItems(GTMachines.RESERVOIR_HATCH)
                .outputItems(INDUSTRIAL_FISHING_POND)
                .duration(1200)
                .EUt(VA[EV])
                .save(provider);
    }
}
