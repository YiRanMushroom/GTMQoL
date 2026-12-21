package com.yiran.minecraft.gtmqol.common.multiblock;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.OriginOffset;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.FusionReactorMachine;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.network.chat.Component;

import com.yiran.minecraft.gtmqol.GTMQoL;
import com.yiran.minecraft.gtmqol.GTMQoLAddon;
import com.yiran.minecraft.gtmqol.common.assembler.MagicalAssembler;
import com.yiran.minecraft.gtmqol.config.GTMQoLConfig;
import org.jetbrains.annotations.Nullable;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.plateDouble;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.*;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;

/**
 * Smart Assembly Factory, Dimensionally Transcendent Fusion Reactor and Industrial Large Chemical Reactor, ported
 * from the 7.x version.
 */
public final class GTMQoLMultiblocks {

    private static final String SAF_TOOLTIP_KEY = "gtmqol.multiblock.smart_assembly_factory.tooltip";
    private static final String DTFR_TOOLTIP_KEY = "gtmqol.multiblock.dimensionally_transcendent_fusion_reactor.tooltip";
    private static final String ILCR_TOOLTIP_KEY = "gtmqol.multiblock.industrial_large_chemical_reactor.tooltip";

    public static MachineEntry<MultiblockMachineDefinition> SMART_ASSEMBLY_FACTORY;
    public static final int SAF_MAX_DATA_HATCHES = 9;
    public static MachineEntry<MultiblockMachineDefinition> DIMENSIONALLY_TRANSCENDENT_FUSION_REACTOR;
    public static MachineEntry<MultiblockMachineDefinition> INDUSTRIAL_LARGE_CHEMICAL_REACTOR;

    private GTMQoLMultiblocks() {}

    public static void init() {
        GTMQoLConfig.Machines config = GTMQoLConfig.get().machines;
        if (config.smartAssemblyFactory) initSmartAssemblyFactory();
        if (config.dimensionallyTranscendentFusionReactor) initDTFR();
        if (config.industrialLargeChemicalReactor) initIndustrialLargeChemicalReactor();
    }

    public static void addRecipes(RecipeOutput provider) {
        GTMQoLConfig.Machines config = GTMQoLConfig.get().machines;
        if (config.smartAssemblyFactory) addSmartAssemblyFactoryRecipe(provider);
        if (config.dimensionallyTranscendentFusionReactor) addDTFRRecipe(provider);
        if (config.industrialLargeChemicalReactor) addIndustrialLargeChemicalReactorRecipe(provider);
    }

    private static void initSmartAssemblyFactory() {
        SMART_ASSEMBLY_FACTORY = GTMQoLAddon
                .multiblock("smart_assembly_factory", WorkableElectricMultiblockMachine::new)
                .rotationState(RotationState.ALL)
                .recipeType(GTRecipeTypes.ASSEMBLY_LINE_RECIPES)
                .recipeModifiers(PARALLEL_HATCH, OC_PERFECT_SUBTICK, BATCH_MODE)
                .tooltips(Component.translatable("gtceu.multiblock.parallelizable.tooltip"),
                        Component.translatable(SAF_TOOLTIP_KEY, SAF_MAX_DATA_HATCHES))
                .appearanceBlock(CASING_STEEL_SOLID)
                // startOffset is the controller -> first block of the first slice: 5 slices to its left (1 + 4
                // repeats), S is in string 0 and char 0. Without it gtceu guesses from the controller's slice index,
                // which counts the repeatable slice once.
                .pattern(definition -> MultiblockPatternBuilder.start(RIGHT, UP, BACK)
                        .startOffset(OriginOffset.of(LEFT, 5))
                        .slice("XXXXXXX", "XXXXXXX", "XXXXXXX", "XXXXXXX", "XXXXXXX", "XXXXXXX", "XXXXXXX")
                        .sliceRepeatable(4, 4,
                                "XXXXXXX", "RTTTTTR", "RAAAAAR", "GTTTTTG", "RAAAAAR", "RTTTTTR", "XXXXXXX")
                        .slice("SXXXXXX", "RTTTTTR", "RAAAAAR", "GTTTTTG", "RAAAAAR", "RTTTTTR", "XXXXXXX")
                        .sliceRepeatable(4, 4,
                                "XXXXXXX", "RTTTTTR", "RAAAAAR", "GTTTTTG", "RAAAAAR", "RTTTTTR", "XXXXXXX")
                        .slice("XXXXXXX", "XXXXXXX", "XXXXXXX", "XXXXXXX", "XXXXXXX", "XXXXXXX", "XXXXXXX")
                        .where('S', controller(definition))
                        .where('X', blocks(CASING_STEEL_SOLID.get())
                                .and(autoAbilities(definition.getRecipeTypes()))
                                .and(autoAbilities(true, false, true))
                                .and(safDataHatches()))
                        .where('G', blocks(CASING_GRATE.get()))
                        .where('A', blocks(CASING_ASSEMBLY_CONTROL.get()))
                        .where('R', blocks(CASING_LAMINATED_GLASS.get()))
                        .where('T', blocks(CASING_ASSEMBLY_LINE.get()))
                        .build())
                .workableCasingModel(GTCEu.id("block/casings/solid/machine_casing_solid_steel"),
                        GTCEu.id("block/multiblock/assembly_line"))
                .langValue("Smart Assembly Factory")
                .register();

        GTMQoLAddon.registrate().addRawLang(SAF_TOOLTIP_KEY, "Runs Assembly Line recipes. Takes up to %s Data Access " +
                "Hatches and Optical Data Reception Hatches.");
    }

    /**
     * 1 to {@link #SAF_MAX_DATA_HATCHES} data access / optical data hatches, mixed as wanted (gtceu's assembly line
     * takes exactly one). With several, one having the research is enough ({@code WorkableMultiblockMachineMixin}).
     */
    private static @Nullable MultiPredicate safDataHatches() {
        if (!ConfigHolder.INSTANCE.machines.enableResearch) return null;
        return abilities(PartAbility.DATA_ACCESS).or(abilities(PartAbility.OPTICAL_DATA_RECEPTION))
                .setGlobalMinMax(1, SAF_MAX_DATA_HATCHES)
                .setPriority(1);
    }

    public static boolean isSmartAssemblyFactory(MetaMachine machine) {
        return SMART_ASSEMBLY_FACTORY != null && machine.getDefinition() == SMART_ASSEMBLY_FACTORY.get();
    }

    private static void initDTFR() {
        DIMENSIONALLY_TRANSCENDENT_FUSION_REACTOR = GTMQoLAddon
                .multiblock("dimensionally_transcendent_fusion_reactor", DTFRMachine::new)
                .rotationState(RotationState.ALL)
                .recipeType(GTRecipeTypes.FUSION_RECIPES)
                .recipeModifiers(PARALLEL_HATCH, OC_PERFECT_SUBTICK, BATCH_MODE)
                .tooltips(Component.translatable("gtceu.multiblock.parallelizable.tooltip"),
                        Component.translatable(DTFR_TOOLTIP_KEY))
                .appearanceBlock(() -> FusionReactorMachine.getCasingState(UV))
                .pattern(definition -> {
                    var casing = blocks(FusionReactorMachine.getCasingState(UV));
                    return MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                            .slice("###############", "######XGX######", "###############")
                            .slice("######XCX######", "####GGAAAGG####", "######XCX######")
                            .slice("####CC###CC####", "###EAAXGXAAE###", "####CC###CC####")
                            .slice("###C#######C###", "##EKEG###GEKE##", "###C#######C###")
                            .slice("##C#########C##", "#GAE#######EAG#", "##C#########C##")
                            .slice("##C#########C##", "#GAG#######GAG#", "##C#########C##")
                            .slice("#X###########X#", "XAX#########XAX", "#X###########X#")
                            .slice("#C###########C#", "GAG#########GAG", "#C###########C#")
                            .slice("#X###########X#", "XAX#########XAX", "#X###########X#")
                            .slice("##C#########C##", "#GAG#######GAG#", "##C#########C##")
                            .slice("##C#########C##", "#GAE#######EAG#", "##C#########C##")
                            .slice("###C#######C###", "##EKEG###GEKE##", "###C#######C###")
                            .slice("####CC###CC####", "###EAAXGXAAE###", "####CC###CC####")
                            .slice("######XCX######", "####GGAAAGG####", "######XCX######")
                            .slice("###############", "######XSX######", "###############")
                            .where('S', controller(definition))
                            .where('G', blocks(FUSION_GLASS.get()).or(casing))
                            .where('E', casing.and(abilities(PartAbility.INPUT_ENERGY,
                                    PartAbility.SUBSTATION_INPUT_ENERGY, PartAbility.INPUT_LASER)
                                    .setMinGlobalLimited(1).setPreviewCount(16)))
                            .where('C', casing)
                            .where('K', blocks(FusionReactorMachine.getCoilState(UV)))
                            .where('X', casing.and(abilities(PartAbility.EXPORT_FLUIDS))
                                    .and(abilities(PartAbility.IMPORT_FLUIDS))
                                    .and(autoAbilities(false, false, true)))
                            .where('A', air())
                            .where('#', any())
                            .build();
                })
                .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                .model(createWorkableCasingMachineModel(FusionReactorMachine.getCasingType(UV).getTexture(),
                        GTCEu.id("block/multiblock/fusion_reactor"))
                        .andThen(b -> b.addDynamicRenderer(DTFRRingRender::new)))
                .hasBER(true)
                .langValue("Dimensionally Transcendent Fusion Reactor")
                .register();

        GTMQoLAddon.registrate().addRawLang(DTFR_TOOLTIP_KEY,
                "Runs fusion recipes of any tier with no startup energy. Takes energy, substation and laser hatches.");
    }

    private static void initIndustrialLargeChemicalReactor() {
        INDUSTRIAL_LARGE_CHEMICAL_REACTOR = GTMQoLAddon
                .multiblock("industrial_large_chemical_reactor", WorkableElectricMultiblockMachine::new)
                .rotationState(RotationState.ALL)
                .recipeType(GTRecipeTypes.LARGE_CHEMICAL_RECIPES)
                .recipeModifiers(PARALLEL_HATCH,
                        (machine, recipe) -> ModifierFunction.builder().durationMultiplier(1.0 / 64).build(),
                        OC_PERFECT_SUBTICK, BATCH_MODE)
                .tooltips(Component.translatable("gtceu.multiblock.parallelizable.tooltip"),
                        Component.translatable(ILCR_TOOLTIP_KEY),
                        Component.translatable("gtceu.machine.available_recipe_map_1.tooltip",
                                // Untested: the tooltip names the recipe type (it showed a raw key)
                                GTRecipeTypes.LARGE_CHEMICAL_RECIPES.getName()))
                .appearanceBlock(CASING_PTFE_INERT)
                .pattern(definition -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                        .slice("XXXXX", "XXXXX", "XXXXX", "XXXXX", "XXXXX")
                        .slice("XPXPX", "GAAAG", "GAHAG", "GAAAG", "XPXPX")
                        .slice("XPXPX", "GAAAG", "GAHAG", "GAAAG", "XPXPX")
                        .slice("XPXPX", "GAAAG", "GAHAG", "GAAAG", "XPXPX")
                        .slice("XPXPX", "GAAAG", "GAHAG", "GAAAG", "XPXPX")
                        .slice("XPXPX", "GAAAG", "GAHAG", "GAAAG", "XPXPX")
                        .slice("XXXXX", "XGGGX", "XGSGX", "XGGGX", "XXXXX")
                        .where('S', controller(definition))
                        .where('X', blocks(CASING_PTFE_INERT.get()).setMinGlobalLimited(16)
                                .and(autoAbilities(definition.getRecipeTypes()))
                                .and(autoAbilities(true, false, true)))
                        .where('G', blocks(CASING_TEMPERED_GLASS.get()))
                        .where('H', heatingCoils())
                        .where('P', blocks(CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                        .where('A', air())
                        .build())
                .workableCasingModel(GTCEu.id("block/casings/solid/machine_casing_inert_ptfe"),
                        GTCEu.id("block/multiblock/large_chemical_reactor"))
                .langValue("Industrial Large Chemical Reactor")
                .register();

        GTMQoLAddon.registrate().addRawLang(ILCR_TOOLTIP_KEY, "Runs Large Chemical Reactor recipes 64× faster.");
    }

    private static void addSmartAssemblyFactoryRecipe(RecipeOutput provider) {
        MagicalAssembler.RECIPE_TYPE.recipeBuilder(GTMQoL.id("smart_assembly_factory"))
                .inputItems(GTMultiMachines.ASSEMBLY_LINE, 16)
                .inputItems(CustomTags.UV_CIRCUITS, 8)
                .inputItems(plateDouble, Osmiridium, 64)
                .inputItems(GTItems.FIELD_GENERATOR_ZPM, 16)
                .inputItems(GTItems.ELECTRIC_PUMP_UV, 8)
                .inputItems(GTItems.ROBOT_ARM_UV, 8)
                .inputFluids(Europium.getFluid(L * 64))
                .inputFluids(Polybenzimidazole.getFluid(L * 32))
                .inputFluids(Naquadria.getFluid(L * 16))
                .outputItems(SMART_ASSEMBLY_FACTORY)
                .duration(2000)
                .EUt(VA[ZPM])
                .save(provider);
        if (GTMQoLConfig.get().machines.easySAFRecipe) {
            MagicalAssembler.RECIPE_TYPE.recipeBuilder(GTMQoL.id("smart_assembly_factory_easy"))
                    .inputItems(GTMultiMachines.ASSEMBLY_LINE, 16)
                    .circuitMeta(24)
                    .outputItems(SMART_ASSEMBLY_FACTORY)
                    .duration(200)
                    .save(provider);
        }
    }

    private static void addDTFRRecipe(RecipeOutput provider) {
        MagicalAssembler.RECIPE_TYPE.recipeBuilder(GTMQoL.id("dimensionally_transcendent_fusion_reactor"))
                .inputItems(GTMultiMachines.FUSION_REACTOR[UV], 16)
                .inputItems(CustomTags.UHV_CIRCUITS, 8)
                .inputItems(plateDouble, Tritanium, 64)
                .inputItems(GTItems.FIELD_GENERATOR_UV, 16)
                .inputItems(FUSION_COIL.asItem(), 64)
                .inputItems(FUSION_CASING_MK3.asItem(), 64)
                .inputFluids(Duranium.getFluid(L * 64))
                .inputFluids(Polybenzimidazole.getFluid(L * 32))
                .inputFluids(Neutronium.getFluid(L * 16))
                .outputItems(DIMENSIONALLY_TRANSCENDENT_FUSION_REACTOR)
                .duration(2000)
                .EUt(VA[UV])
                .save(provider);
    }

    private static void addIndustrialLargeChemicalReactorRecipe(RecipeOutput provider) {
        MagicalAssembler.RECIPE_TYPE.recipeBuilder(GTMQoL.id("industrial_large_chemical_reactor"))
                .inputItems(GTMultiMachines.LARGE_CHEMICAL_REACTOR, 64)
                .inputFluids(Glue.getFluid(16000))
                .outputItems(INDUSTRIAL_LARGE_CHEMICAL_REACTOR)
                .duration(1200)
                .EUt(VA[HV])
                .save(provider);
    }
}
