package com.yiran.minecraft.gtmqol;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MultiblockMachineBuilder;
import com.gregtechceu.gtceu.common.data.GTCreativeModeTabs;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.mui.GTSingleblockMachinePanels;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.yiran.minecraft.gtmqol.api.generation.GTMQoLMachineBuilder;
import com.yiran.minecraft.gtmqol.api.generation.GTMQoLMultiblockBuilder;
import com.yiran.minecraft.gtmqol.common.assembler.MagicalAssembler;
import com.yiran.minecraft.gtmqol.common.beacon.PersonalBeacon;
import com.yiran.minecraft.gtmqol.common.circuit.ControlCircuits;
import com.yiran.minecraft.gtmqol.common.circuit.UniversalCircuits;
import com.yiran.minecraft.gtmqol.common.crafter.PatternCrafter;
import com.yiran.minecraft.gtmqol.common.crystal.CrystalGrowth;
import com.yiran.minecraft.gtmqol.common.engraving.AdvancedChipEngraving;
import com.yiran.minecraft.gtmqol.common.fishingpond.IndustrialFishingPond;
import com.yiran.minecraft.gtmqol.common.ghost.GhostIngredients;
import com.yiran.minecraft.gtmqol.common.greenhouse.Greenhouse;
import com.yiran.minecraft.gtmqol.common.implosion.ElectricImplosion;
import com.yiran.minecraft.gtmqol.common.modular.ModularMachines;
import com.yiran.minecraft.gtmqol.common.multiblock.GTMQoLMultiblocks;
import com.yiran.minecraft.gtmqol.common.probable.ProbableDevices;
import com.yiran.minecraft.gtmqol.common.singleblock.ComposableTieredMachine;
import com.yiran.minecraft.gtmqol.common.singleblock.SingleblockFeature;
import com.yiran.minecraft.gtmqol.common.steam.AdvancedSteamMachines;
import com.yiran.minecraft.gtmqol.common.voidminer.VoidMiner;
import com.yiran.minecraft.gtmqol.common.wireless.WirelessRecipes;
import com.yiran.minecraft.gtmqol.common.wireless.energy.ae2.WirelessEnergyCellMachine;
import com.yiran.minecraft.gtmqol.config.EarlyConfig;
import com.yiran.minecraft.gtmqol.config.GTMQoLConfig;
import com.yiran.minecraft.gtmqol.data.lang.ConfigurationLang;
import com.yiran.minecraft.gtmqol.data.recipe.EarlyGameRecipes;
import com.yiran.minecraft.gtmqol.data.recipe.LegacyPartRecipes;
import com.yiran.minecraft.gtmqol.data.recipe.MiscRecipes;
import com.yiran.minecraft.gtmqol.gregification.Gregification;
import com.yiran.minecraft.gtmqol.integration.ae2.AE2Machines;
import com.yiran.minecraft.gtmqol.integration.ae2.AEProcessing;
import com.yiran.minecraft.gtmqol.integration.ae2.cablecover.MECableCovers;
import com.yiran.minecraft.gtmqol.integration.ae2.datacenter.MEDataCenter;
import com.yiran.minecraft.gtmqol.integration.ae2.matrix.AssemblingMatrix;
import com.yiran.minecraft.gtmqol.integration.ae2.parts.AEDualParts;
import com.yiran.minecraft.gtmqol.integration.ae2.stickycard.StickyCardItem;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import static com.gregtechceu.gtceu.api.GTValues.VN;

@GTAddon(GTMQoL.MOD_ID)
public final class GTMQoLAddon implements IGTAddon {

    // Listeners are registered from the GTMQoL constructor, on our own mod bus.
    private static final GTRegistrate REGISTRATE = GTRegistrate.create(GTMQoL.MOD_ID, false);

    static {
        // Registrate's default tab is SEARCH: every item would add itself there through the tab contents event,
        // on top of the search tab already listing every tab's items, and NeoForge throws on the duplicate.
        // Same as gtceu's GTRegistration.
        REGISTRATE.defaultCreativeTab((ResourceKey<CreativeModeTab>) null);
    }

    /** {@link #tabVariants}. */
    private static final Map<Supplier<? extends Item>, Supplier<List<ItemStack>>> TAB_VARIANTS = new LinkedHashMap<>();

    /** Lists {@code stacks} in the creative tab in place of {@code item}'s plain stack. */
    public static void tabVariants(Supplier<? extends Item> item, Supplier<List<ItemStack>> stacks) {
        TAB_VARIANTS.put(item, stacks);
    }

    /** GTCEu's listing of everything registered, with the {@link #tabVariants}. */
    private static void tabItems(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        new GTCreativeModeTabs.RegistrateDisplayItemsGenerator("main", REGISTRATE).accept(parameters,
                new CreativeModeTab.Output() {

                    @Override
                    public void accept(ItemStack stack, CreativeModeTab.TabVisibility visibility) {
                        for (var variants : TAB_VARIANTS.entrySet()) {
                            if (!stack.is(variants.getKey().get())) continue;
                            variants.getValue().get().forEach(variant -> output.accept(variant, visibility));
                            return;
                        }
                        output.accept(stack, visibility);
                    }
                });
    }

    private static final String MAIN_TAB_TITLE_KEY = "itemGroup." + GTMQoL.MOD_ID + ".main";

    // Same pattern as GTCreativeModeTabs. Everything registered through REGISTRATE after this line
    // (items, blocks, machine items) is tagged with this tab and listed by the display generator.
    public static final RegistryEntry<CreativeModeTab, CreativeModeTab> MAIN_TAB = REGISTRATE.defaultCreativeTab("main",
            builder -> builder.displayItems(GTMQoLAddon::tabItems)
                    .icon(() -> GTItems.TOOL_DATA_STICK.asStack())
                    .title(Component.translatable(MAIN_TAB_TITLE_KEY)))
            .register();

    static {
        REGISTRATE.creativeModeTab(MAIN_TAB);
        REGISTRATE.addRawLang(MAIN_TAB_TITLE_KEY, "GTM Quality of Life");
        REGISTRATE.addDataGenerator(ProviderType.LANG, ConfigurationLang::init);
    }

    public static GTRegistrate registrate() {
        return REGISTRATE;
    }

    /**
     * Adds one of our items to a tag as an optional entry. Registrate's {@code .tag()} writes a required one, and a
     * tag with a required entry that isn't registered (its feature turned off, AE2 not installed) doesn't load at all:
     * every mod's entries in it are lost.
     */
    // Untested: with circuits.universalCircuits off (or without AE2) the log has no "Couldn't load tag" line and GT's
    // circuit recipes still accept every circuit of the tier
    public static void optionalItemTag(TagKey<Item> tag, String item) {
        REGISTRATE.addDataGenerator(ProviderType.ITEM_TAGS, prov -> prov.addTag(tag).addOptional(GTMQoL.id(item)));
    }

    /** {@link #optionalItemTag} for a block. */
    public static void optionalBlockTag(TagKey<Block> tag, String block) {
        REGISTRATE.addDataGenerator(ProviderType.BLOCK_TAGS, prov -> prov.addTag(tag).addOptional(GTMQoL.id(block)));
    }

    /**
     * Same as {@code registrate().machine(...)}, but returns our builder so {@code dynamicallyGenerated} can be
     * chained.
     */
    public static <M extends MetaMachine> GTMQoLMachineBuilder<MachineDefinition, M> machine(String name,
                                                                                             MachineInstanceFactory<M> factory) {
        return REGISTRATE.entry(name, callback -> new GTMQoLMachineBuilder<>(REGISTRATE, name, callback, factory));
    }

    /**
     * An electric single block like GT's ({@code lv_<name>} etc.): a {@link ComposableTieredMachine} with the given
     * features, GT's single block UI, facing sideways. Then set its recipe type with
     * {@link GTMQoLMachineBuilder#workableTiered}.
     */
    public static GTMQoLMachineBuilder<MachineDefinition, ComposableTieredMachine> tieredMachine(String name, int tier,
                                                                                                 SingleblockFeature... features) {
        return machine(VN[tier].toLowerCase(Locale.ROOT) + "_" + name,
                info -> new ComposableTieredMachine(info, tier, features))
                .tier(tier)
                .ui(GTSingleblockMachinePanels.GENERAL_MACHINE)
                .rotationState(RotationState.NON_Y_AXIS);
    }

    /**
     * Same as {@code registrate().multiblock(...)}, see {@link #machine}.
     */
    public static <M extends MultiblockControllerMachine> GTMQoLMultiblockBuilder<M> multiblock(String name,
                                                                                                MachineInstanceFactory<M> factory) {
        // MultiblockMachineBuilder fixes its SELF type, which is what entry() infers; it is our builder.
        return (GTMQoLMultiblockBuilder<M>) REGISTRATE
                .<MachineDefinition, MultiblockMachineDefinition, GTRegistrate, MultiblockMachineBuilder<M>>entry(
                        name, callback -> new GTMQoLMultiblockBuilder<>(REGISTRATE, name, callback, factory));
    }

    @Override
    public GTRegistrate getRegistrate() {
        return REGISTRATE;
    }

    /** GTCEu generates these into its runtime data pack along with its own recipes. */
    @Override
    public void addRecipes(RecipeOutput provider) {
        GTMQoLConfig config = GTMQoLConfig.get();
        MagicalAssembler.addRecipes(provider);
        GhostIngredients.addRecipes(provider);
        ProbableDevices.addRecipes(provider);
        if (config.wireless.energy) WirelessRecipes.addEnergyRecipes(provider);
        if (config.wirelessFE()) WirelessRecipes.addFERecipes(provider);
        if (config.wireless.steam) WirelessRecipes.addSteamRecipes(provider);
        if (config.wireless.computation) WirelessRecipes.addComputationRecipes(provider);
        if (config.wireless.opticalData) WirelessRecipes.addOpticalRecipes(provider);
        ModularMachines.addRecipes(provider);
        Gregification.addRecipes(provider);
        GTMQoLMultiblocks.addRecipes(provider);
        if (config.voidMiner()) VoidMiner.addRecipes(provider);
        if (config.machines.industrialFishingPond) IndustrialFishingPond.addRecipes(provider);
        if (config.machines.advancedSteamMachines) AdvancedSteamMachines.addRecipes(provider);
        if (config.circuits.universalCircuits) UniversalCircuits.addRecipes(provider);
        if (config.circuits.controlCircuits) ControlCircuits.addRecipes(provider);
        if (config.recipes.miscRecipes) MiscRecipes.addRecipes(provider);
        if (config.recipes.earlyGame) EarlyGameRecipes.addRecipes(provider);
        if (config.recipes.netherStarDust) MiscRecipes.addNetherStarDust(provider);
        if (config.recipes.useLegacyPartRecipes) LegacyPartRecipes.addRecipes(provider);
        if (config.machines.electricImplosionCompressor) ElectricImplosion.addRecipes(provider);
        if (config.machines.advancedChipEngravingFactory) AdvancedChipEngraving.addRecipes(provider);
        if (config.machines.crystalGrowthChamber) CrystalGrowth.addRecipes(provider);
        if (config.machines.greenhouse) Greenhouse.addRecipes(provider);
        if (config.personalBeacon()) PersonalBeacon.addRecipes(provider);
        if (config.machines.patternCrafter) PatternCrafter.addRecipes(provider);
        if (GTCEu.Mods.isAE2Loaded()) {
            if (config.ae2.overclockedPatternBuffer) AE2Machines.addRecipes(provider);
            if (config.wirelessFE()) WirelessEnergyCellMachine.addRecipes(provider);
            if (config.assemblingMatrix()) AssemblingMatrix.addRecipes(provider, config.ae2.processing);
            if (config.ae2.meDataCenter) MEDataCenter.addRecipes(provider, config.ae2.processing);
            if (config.ae2.meCableCover) MECableCovers.addRecipes(provider);
            if (config.ae2.processing) AEProcessing.addRecipes(provider);
            if (config.ae2.dualHatches) AEDualParts.addRecipes(provider, config.ae2.processing);
            if (EarlyConfig.AE2_STICKY_CARD) StickyCardItem.addRecipes(provider, config.ae2.processing);
        }
    }
}
