package com.yiran.minecraft.gtmqol;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.data.pack.event.RegisterDynamicResourcesEvent;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLLoader;

import com.yiran.minecraft.gtmqol.api.generation.RuntimeGeneration;
import com.yiran.minecraft.gtmqol.client.GTMQoLClient;
import com.yiran.minecraft.gtmqol.common.assembler.MagicalAssembler;
import com.yiran.minecraft.gtmqol.common.autobuild.AutoBuildButton;
import com.yiran.minecraft.gtmqol.common.autobuild.AutoBuilder;
import com.yiran.minecraft.gtmqol.common.beacon.PersonalBeacon;
import com.yiran.minecraft.gtmqol.common.blockprovider.BlockProviderRecipeCapability;
import com.yiran.minecraft.gtmqol.common.circuit.ControlCircuits;
import com.yiran.minecraft.gtmqol.common.circuit.UniversalCircuits;
import com.yiran.minecraft.gtmqol.common.crafter.PatternCrafter;
import com.yiran.minecraft.gtmqol.common.crystal.CrystalGrowth;
import com.yiran.minecraft.gtmqol.common.engraving.AdvancedChipEngraving;
import com.yiran.minecraft.gtmqol.common.feinput.FEInputProvider;
import com.yiran.minecraft.gtmqol.common.fishingpond.IndustrialFishingPond;
import com.yiran.minecraft.gtmqol.common.ghost.GhostIngredientRecipeCapability;
import com.yiran.minecraft.gtmqol.common.ghost.GhostIngredients;
import com.yiran.minecraft.gtmqol.common.greenhouse.Greenhouse;
import com.yiran.minecraft.gtmqol.common.implosion.ElectricImplosion;
import com.yiran.minecraft.gtmqol.common.modular.ModularMachines;
import com.yiran.minecraft.gtmqol.common.multiblock.GTMQoLMultiblocks;
import com.yiran.minecraft.gtmqol.common.potion.PotionContainers;
import com.yiran.minecraft.gtmqol.common.probable.ProbableDevices;
import com.yiran.minecraft.gtmqol.common.stacklike.GenericStackLikeRecipeCapability;
import com.yiran.minecraft.gtmqol.common.stacklike.ae2.AEStackLikeBridges;
import com.yiran.minecraft.gtmqol.common.stacklike.ae2.AppMekChemicalBridge;
import com.yiran.minecraft.gtmqol.common.stacklike.mekanism.ChemicalStackLike;
import com.yiran.minecraft.gtmqol.common.steam.AdvancedSteamMachines;
import com.yiran.minecraft.gtmqol.common.steam.SteamTweaks;
import com.yiran.minecraft.gtmqol.common.test.IntegrationTests;
import com.yiran.minecraft.gtmqol.common.test.MixinTargetCheck;
import com.yiran.minecraft.gtmqol.common.ui.PopupWidgets;
import com.yiran.minecraft.gtmqol.common.ui.RecipeTypeLayouts;
import com.yiran.minecraft.gtmqol.common.voidminer.VoidMiner;
import com.yiran.minecraft.gtmqol.common.wireless.WirelessCovers;
import com.yiran.minecraft.gtmqol.common.wireless.WirelessNetworks;
import com.yiran.minecraft.gtmqol.common.wireless.channel.ChannelMachines;
import com.yiran.minecraft.gtmqol.common.wireless.energy.WirelessEnergyMachines;
import com.yiran.minecraft.gtmqol.common.wireless.energy.WirelessFEMachines;
import com.yiran.minecraft.gtmqol.common.wireless.energy.ae2.WirelessEnergyCellMachine;
import com.yiran.minecraft.gtmqol.common.wireless.steam.WirelessSteamMachines;
import com.yiran.minecraft.gtmqol.config.EarlyConfig;
import com.yiran.minecraft.gtmqol.config.GTMQoLConfig;
import com.yiran.minecraft.gtmqol.data.recipe.LegacyPartRecipes;
import com.yiran.minecraft.gtmqol.data.tag.MaterialAliasTags;
import com.yiran.minecraft.gtmqol.gregification.Gregification;
import com.yiran.minecraft.gtmqol.gregification.LoadingTags;
import com.yiran.minecraft.gtmqol.gregification.create.CreateGregification;
import com.yiran.minecraft.gtmqol.gregification.hostilenetworks.HostileNetworksGregification;
import com.yiran.minecraft.gtmqol.gregification.mekanism.MekanismGregification;
import com.yiran.minecraft.gtmqol.gregification.productivebees.ProductiveBeesGregification;
import com.yiran.minecraft.gtmqol.integration.ae2.AE2Machines;
import com.yiran.minecraft.gtmqol.integration.ae2.AEProcessing;
import com.yiran.minecraft.gtmqol.integration.ae2.cablecover.MECableCovers;
import com.yiran.minecraft.gtmqol.integration.ae2.crafting.PatternBatch;
import com.yiran.minecraft.gtmqol.integration.ae2.datacenter.MEDataCenter;
import com.yiran.minecraft.gtmqol.integration.ae2.matrix.AssemblingMatrix;
import com.yiran.minecraft.gtmqol.integration.ae2.matrix.AssemblingMatrixUploadMessage;
import com.yiran.minecraft.gtmqol.integration.ae2.parts.AEDualParts;
import com.yiran.minecraft.gtmqol.integration.ae2.patternbuffer.PatternBufferReturn;
import com.yiran.minecraft.gtmqol.integration.ae2.stickycard.StickyCardItem;
import com.yiran.minecraft.gtmqol.integration.kubejs.GTMQoLKubeJSPlugin;
import com.yiran.minecraft.gtmqol.integration.productivebees.LegacyCapabilityAliases;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(GTMQoL.MOD_ID)
public final class GTMQoL {

    public static final String MOD_ID = "gtmqol";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    private static final ResourceLocation TEMPLATE_LOCATION = ResourceLocation.fromNamespaceAndPath(MOD_ID, "");

    public GTMQoL(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        GTMQoLConfig config = GTMQoLConfig.get();
        GTMQoLAddon.registrate().registerEventListeners(modBus);
        WirelessNetworks.init();
        if (config.misc.feInput) FEInputProvider.init();
        // always: the button itself checks config.misc.autoBuild
        AutoBuilder.init();
        // constants only, see ModularMachines
        var registrate = GTMQoLAddon.registrate();
        registrate.addRawLang(ModularMachines.TOOLTIP_KEY,
                "A 3×3×3 box: buses and hatches go anywhere in it, the rest can be any blocks.");
        registrate.addRawLang(ModularMachines.MACHINE_TOOLTIP_KEY, "Recipes run 8× faster.");
        registrate.addRawLang(ModularMachines.GENERATOR_TOOLTIP_KEY, "Fuel lasts 8× as long.");
        if (config.circuits.universalCircuits) UniversalCircuits.init();
        if (config.circuits.controlCircuits) ControlCircuits.init();
        if (config.recipes.useLegacyPartRecipes) LegacyPartRecipes.init();
        MaterialAliasTags.init();
        PotionContainers.init(modBus);
        if (config.personalBeacon()) PersonalBeacon.init(modBus);
        RecipeTypeLayouts.init(modBus);
        SteamTweaks.init(modBus);
        AutoBuildButton.init();
        // always: KubeJS scripts may use it with any recipe type
        BlockProviderRecipeCapability.init();
        GhostIngredients.init();
        ProbableDevices.init();
        // here, not in the Jade plugin: that class needs Jade, the lang datagen doesn't
        GTMQoLAddon.registrate().addRawLang("config.jade.plugin_gtmqol.stack_like_recipe_output",
                "Recipe Output (Chemicals)");
        if (ModList.get().isLoaded("mekanism")) ChemicalStackLike.init();
        // before our own listeners, so ModularMachines sees the gregified recipe types
        LoadingTags.init();
        RenamedIds.init();
        Gregification.init(modBus);
        if (config.gregification.mekanism && ModList.get().isLoaded("mekanism")) {
            Gregification.addSource(MekanismGregification::types);
        }
        if (config.gregification.create && ModList.get().isLoaded("create")) {
            Gregification.addSource(CreateGregification::types);
        }
        if (config.gregification.hostileNeuralNetworks && ModList.get().isLoaded("hostilenetworks")) {
            Gregification.addSource(HostileNetworksGregification::types);
            HostileNetworksGregification.init();
        }
        if (config.gregification.productiveBees && ModList.get().isLoaded("productivebees")) {
            Gregification.addSource(ProductiveBeesGregification::types);
            ProductiveBeesGregification.init(modBus);
        }
        if (GTCEu.Mods.isAE2Loaded() && hasAssemblingMatrix(config)) AssemblingMatrixUploadMessage.register();
        if (GTCEu.Mods.isAE2Loaded() && config.ae2.processing) {
            AEProcessing.initItems();
        }
        if (GTCEu.Mods.isAE2Loaded() && EarlyConfig.AE2_STICKY_CARD) {
            StickyCardItem.init();
            modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(StickyCardItem::registerUpgrades));
        }
        if (config.recipes.useLegacyPartRecipes) {
            modBus.addGenericListener(TagPrefix.class, LegacyPartRecipes::onRegisterTagPrefixes);
        }
        // gtceu only posts it with KubeJS installed; the plugin class needs KubeJS to load
        // Untested: with KubeJS, a crystal_growth script recipe with a block input should load
        if (ModList.get().isLoaded("kubejs")) modBus.addListener(GTMQoLKubeJSPlugin::registerRecipeKeys);
        modBus.addGenericListener(RecipeCapability.class, this::onRegisterRecipeCapabilities);
        modBus.addGenericListener(GTRecipeType.class, this::onRegisterRecipeTypes);
        modBus.addGenericListener(CoverDefinition.class, this::onRegisterCovers);
        modBus.addGenericListener(MachineDefinition.class, this::onRegisterMachines);
        modBus.addListener(this::onRegisterDynamicResources);
        if (FMLLoader.getLaunchHandler().isData()) {
            modBus.addListener((GatherDataEvent event) -> MixinTargetCheck.run());
        }

        if (FMLEnvironment.dist.isClient()) {
            GTMQoLClient.init(modBus);
        }
    }

    /**
     * Same as {@code GTCEu.id}: {@code "ns:path"} is parsed as is, anything else goes under {@code gtmqol},
     * with camelCase converted to snake_case.
     */
    public static ResourceLocation id(String path) {
        if (path.isBlank()) {
            return TEMPLATE_LOCATION;
        }

        int i = path.indexOf(':');
        if (i > 0) {
            return ResourceLocation.parse(path);
        } else if (i == 0) {
            path = path.substring(i + 1);
        }
        // only convert it to camel_case if it has any uppercase to begin with
        if (FormattingUtil.hasUpperCase(path)) {
            path = FormattingUtil.toLowerCaseUnderscore(path);
        }
        return TEMPLATE_LOCATION.withPath(path);
    }

    /** Posted by {@code GTRecipeCapabilities.init()} before it freezes the capability registry. */
    private void onRegisterRecipeCapabilities(GTCEuAPI.RegisterEvent<ResourceLocation, RecipeCapability<?>> event) {
        GenericStackLikeRecipeCapability.registerAll(event);
        BlockProviderRecipeCapability.register(event);
        GhostIngredientRecipeCapability.register(event);
        if (ModList.get().isLoaded("productivebees")) LegacyCapabilityAliases.register();
    }

    private void onRegisterRecipeTypes(GTCEuAPI.RegisterEvent<ResourceLocation, GTRecipeType> event) {
        MagicalAssembler.initRecipeType();
        if (GTMQoLConfig.get().machines.electricImplosionCompressor) ElectricImplosion.initRecipeType();
        if (GTMQoLConfig.get().machines.advancedChipEngravingFactory) AdvancedChipEngraving.initRecipeType();
        if (GTMQoLConfig.get().machines.crystalGrowthChamber) CrystalGrowth.initRecipeType();
        if (GTMQoLConfig.get().machines.greenhouse) Greenhouse.initRecipeType();
        if (GTMQoLConfig.get().machines.patternCrafter) PatternCrafter.initRecipeType();
        if (GTMQoLConfig.get().personalBeacon()) PersonalBeacon.initRecipeType();
        if (GTCEu.Mods.isAE2Loaded() && GTMQoLConfig.get().ae2.processing) {
            AEProcessing.initRecipeTypes();
        }
    }

    /**
     * Posted by {@code GTCovers.init()} before it freezes the cover registry; {@code IGTAddon.registerCovers}
     * is deprecated.
     */
    private void onRegisterCovers(GTCEuAPI.RegisterEvent<ResourceLocation, CoverDefinition> event) {
        GTMQoLConfig config = GTMQoLConfig.get();
        if (config.wireless.energy) WirelessCovers.initEnergy();
        if (config.wireless.steam) WirelessCovers.initSteam();
        // here, not in the constructor: GTItems.attach loads GTItems, which needs the materials
        if (config.machines.patternCrafter) PatternCrafter.initItems();
        if (GTCEu.Mods.isAE2Loaded()) {
            if (config.ae2.meCableCover) MECableCovers.init();
            PatternBatch.init();
            if (hasAssemblingMatrix(config)) AssemblingMatrix.initBlocks();
        }
    }

    private static boolean hasAssemblingMatrix(GTMQoLConfig config) {
        return config.assemblingMatrix();
    }

    /**
     * GTCEu posts this at the end of {@code GTMachines.init()}, right before it freezes the machine
     * registry. {@code IGTAddon.initializeAddon()} runs after that, so machines registered there fail with
     * "registry gtceu:machine has been frozen".
     *
     */
    private void onRegisterMachines(GTCEuAPI.RegisterEvent<ResourceLocation, MachineDefinition> event) {
        GTMQoLConfig config = GTMQoLConfig.get();
        MagicalAssembler.initMachines();
        GTMQoLMultiblocks.init();
        PopupWidgets.addLang();
        if (config.voidMiner()) VoidMiner.init();
        if (config.machines.industrialFishingPond) IndustrialFishingPond.init();
        GhostIngredients.registerMachines();
        ProbableDevices.registerMachines();
        if (config.machines.electricImplosionCompressor) ElectricImplosion.initMachine();
        if (config.machines.advancedChipEngravingFactory) AdvancedChipEngraving.initMachine();
        if (config.machines.crystalGrowthChamber) CrystalGrowth.initMachine();
        if (config.machines.greenhouse) Greenhouse.initMachines();
        if (config.personalBeacon()) PersonalBeacon.initMachines();
        if (config.machines.patternCrafter) PatternCrafter.initMachines();
        if (config.machines.advancedSteamMachines) AdvancedSteamMachines.init();
        if (config.wireless.steam) WirelessSteamMachines.init();
        if (config.wireless.energy) WirelessEnergyMachines.init();
        if (config.wirelessFE()) WirelessFEMachines.init();
        if (config.wireless.computation) ChannelMachines.initComputation();
        if (config.wireless.opticalData) ChannelMachines.initOptical();
        if (GTCEu.Mods.isAE2Loaded()) {
            // Before any machine exists: the universal parts attach one handler per bridge when constructed.
            if (ModList.get().isLoaded("mekanism") && ModList.get().isLoaded("appmek")) {
                AEStackLikeBridges.register(AppMekChemicalBridge.INSTANCE);
            }
            if (config.ae2.overclockedPatternBuffer) AE2Machines.init();
            if (config.wirelessFE()) WirelessEnergyCellMachine.init();
            if (hasAssemblingMatrix(config)) AssemblingMatrix.initMachines();
            if (config.ae2.meDataCenter) MEDataCenter.init();
            if (config.ae2.processing) AEProcessing.initMachines();
            if (config.ae2.dualHatches) AEDualParts.init();
            PatternBufferReturn.addLang();
        }
        // do not run integration tests in data generation, They are only for testing in a running game.
        if (config.integrationTests.enabled && !FMLLoader.getLaunchHandler().isData()) {
            IntegrationTests.registerExampleMachines();
        }
    }

    /**
     * GTCEu fires this from its {@code ModelManager} mixin, in mod order, right before models are
     * baked. This is the only point where adding to {@code GTDynamicResourcePack} still has effect.
     */
    private void onRegisterDynamicResources(RegisterDynamicResourcesEvent event) {
        RuntimeGeneration.generateAll();
    }
}
