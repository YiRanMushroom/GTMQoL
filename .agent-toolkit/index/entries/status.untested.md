+++
title = "Untested changes the user still has to check in game; each item is linked to its Untested: comment"
kind = "status"
keys = [ "in-game check", "remind", "untested" ]
updated = "2026-11-17 05:07:27"

[[items]]
name = "legacy-parts-no-unification"
value = "Legacy part recipes no longer skip NO_UNIFICATION materials (as on 1.21): look for extra extruder recipes on such materials (recipes.legacy-parts)."
path = "src/main/java/com/yiran/minecraft/gtmqol/data/recipe/LegacyPartRecipes.java"
snippet = "// Untested: NO_UNIFICATION materials are no longer skipped (as on 1.21); check for extra extruder recipes"

[[items]]
name = "rotor-amount"
value = "Rotor material amount (M*4) now set from the TagPrefix RegisterEvent: a rotor's material info should show 4 units."
path = "src/main/java/com/yiran/minecraft/gtmqol/data/recipe/LegacyPartRecipes.java"
snippet = "// Untested: moved from IGTAddon.registerTagPrefixes; a rotor's material info should show 4 units"

[[items]]
name = "kubejs-recipe-keys"
value = "KubeJS recipe keys now come from a KJSRecipeKeyEvent listener: with KubeJS, a crystal_growth script recipe with a block input should load (multiblock.kubejs-capabilities)."
path = "src/main/java/com/yiran/minecraft/gtmqol/GTMQoL.java"
snippet = "// Untested: with KubeJS, a crystal_growth script recipe with a block input should load"

[[items]]
name = "ldlib-repo"
value = "LDLib's maven repo removed from build.gradle (build passes): if runClient can't resolve a dependency, put it back."
path = "build.gradle"
snippet = "// Untested: LDLib's maven repo was removed (v8 has no LDLib); if runClient can't resolve a dependency, put it back"

[[items]]
name = "client-run"
value = "First client run under ModDevGradle legacyForge (migration 3b63374; compileJava and runData pass): run config and args from build.gradle runs."
path = "build.gradle"
snippet = "// Untested: the client run under ModDevGradle (only the data run has been used so far)"

[[items]]
name = "evalex-runtime"
value = "EvalEx (jar-in-jar of ModularUI, used by GTCEu's PipeBlock) is plain runtimeOnly: no NoClassDefFoundError com/ezylang/evalex, gtceu:*_wire entries register."
path = "build.gradle"
snippet = "// Untested: in a client run, no NoClassDefFoundError com/ezylang/evalex and gtceu:*_wire entries register"

[[items]]
name = "productivelib"
value = "ProductiveLib (jar-in-jar in Productive Bees, published nowhere) isn't declared: does the dev client load it from PB's jar, or does PB fail to start?"
path = "build.gradle"
snippet = "// Untested: whether the dev client loads ProductiveLib from PB's jar or PB fails to start"

[[items]]
name = "jade-this0"
value = "Loom needed nameSyntheticMembers = true or Jade's StringRenderOutputMixin failed (@Shadow this$0 in Font$StringRenderOutput); MDG/parchment has no such switch: check Jade loads."
path = "build.gradle"
snippet = "// Untested: Jade loads (Loom needed nameSyntheticMembers for its this$0 @Shadow; MDG has no such switch)"

[[items]]
name = "autobuild-abilities"
value = "Abilities now recognized by machine block, not predicate name (GTCEu #5337 renamed them): auto-build leaves hatch/bus/muffler spots empty and places casings elsewhere."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/autobuild/StructurePlanner.java"
snippet = "// Untested: abilities by machine block"

[[items]]
name = "autobuild-5337"
value = "Planner reworked for GTCEu #5337 (predicate filtering instead of count overrides): auto-build a fixed and an expandable multiblock, and one with a block choice (autobuild.planner)."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/autobuild/StructurePlanner.java"
snippet = "// Untested: filtering for GTCEu #5337"

[[items]]
name = "autobuild-preview"
value = "Auto-build settings are now GTCEu's multiblock preview (autobuild.panel): opens inside the machine UI, turned like the controller; layers, sizes, block per char and per clicked position are used by the build; Reset clears them. The old preview was buggy, see if #5337 fixed it."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/autobuild/AutoBuildPanel.java"
snippet = "// Untested: GTCEu's preview inside our machine UI panel"

[[items]]
name = "mui-25"
value = "ModularUI build 25 (with GTCEu 327): no NoSuchMethodError from brachy.modularui; fluid slots update while a tank fills"
path = "gradle.properties"
snippet = "# Untested: build 25 (only FluidSlotSyncHandler changed"

[[items]]
name = "dummy-chunk-clear"
value = "DummyChunkSourceMixin without the clear() wrapper (1.20.1 MUI has none): client starts without its mixin error, multiblock preview renders"
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/gtceufix/DummyChunkSourceMixin.java"
snippet = " * Untested: the client starts without a mixin error for DummyChunkSourceMixin"

[[items]]
name = "research-oc"
value = "Research OC (oc.research): a research station one tier above the recipe shows (EMI) and takes half the total CWU at 4x EU/t."
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/ResearchOverclockMixin.java"
snippet = "// Untested: a research station one tier above the recipe shows and takes half the total CWU at 4x EU/t"

[[items]]
name = "wireless-channels"
value = "Wireless channels (wireless.channels): channel list (any length, scrolls), create/edit/delete, private/team/public; HPCA -> research station over a channel; 2nd receiver refused without router, allowed with; data bank -> assembly line; bindings survive reload."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/wireless/channel/ChannelMachines.java"
snippet = "// Untested: channel UI (list, create/edit/delete, private/team/public); an HPCA's wireless"

[[items]]
name = "coil-oc"
value = "Coil OC: coils 900K over the recipe give one 8x OC and the rest 4x (1800K: two), at 4x EU/t each; an EBF with inputs for few parallels still goes to 1 tick"
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/OverclockingLogicMixin.java"
snippet = "// Untested: coils 900K over the recipe give one 8x OC and the rest 4x (1800K: two); still 1 tick with few parallels"

[[items]]
name = "pending-output-bulk"
value = "Fishing pond treasure (multiblock.pending-output): thousands of pending unstackables on an ME output bus no longer lag."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/multiblock/PendingOutputTrait.java"
snippet = "// Untested: a treasure fishing pond with thousands of pending unstackables on an ME output bus no longer lags"

[[items]]
name = "void-miner-limits"
value = "Void miner (multiblock.void-miner): settings go up to the config limits (64/4096), Ctrl doubles/halves."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/multiblock/VoidMinerMachine.java"
snippet = "// Untested: the settings popup goes up to the config limits (64 / 4096 by default); Ctrl doubles/halves"

[[items]]
name = "pattern-crafter"
value = "Everything of the pattern crafter on 1.20 (only compiled and loaded in data generation): encoding window, EMI/JEI fill, crafting, AE2 patterns"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/crafter/PatternCrafter.java"
snippet = "// Untested: everything on 1.20: encoding window"

[[items]]
name = "wireless-fe"
value = "Energy cube side squares, overlays and FE in/out, wireless energy cell on an ME network (several cells count once, overlay gone on connected sides), new recipes"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/wireless/energy/WirelessFEMachines.java"
snippet = "// Untested: the cube's side squares and overlays"

[[items]]
name = "matrix-cancel"
value = "Assembling Matrix cancel button gives back the inputs of crafts not done"
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/matrix/AssemblingMatrixWork.java"
snippet = "// Untested: Shift-click on the controller's cancel button"

[[items]]
name = "partial-push"
value = "AE2's CPU pushes part of a batch: a chain's next step starts as the step before delivers; a batch needing more power than the network stores goes in parts; the rest shows in the CPU list and survives a restart"
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/ae2/CraftingCpuLogicBatchMixin.java"
snippet = "// Untested: a chain's next step starts with part of a batch as the step before delivers"

[[items]]
name = "matrix-controller-broken"
value = "Break the Assembling Matrix controller mid-job: undone crafts' inputs and finished items go to the network, what it can't take is gone"
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/matrix/AssemblingMatrixWork.java"
snippet = "// Untested: breaking the controller mid-job sends undone crafts' inputs and finished items to the network"

[[items]]
name = "machine-features"
value = "Steam single blocks keep circuit slot and tanks (also after reload), steam input bus circuit slot, auto-build button on controllers, now through MachineFeatures"
path = "src/main/java/com/yiran/minecraft/gtmqol/api/machine/MachineFeatures.java"
snippet = "// Untested: steam single blocks still get the circuit slot and extra tanks and keep them after a reload, the steam"

[[items]]
name = "potion-logic-runners"
value = "Brewery still brews splash/lingering potion fluids; JEI/EMI show those and the canner potion recipes"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/potion/PotionMixBrewingLogic.java"
snippet = "// Untested: the brewery still brews splash and lingering potion fluids, and EMI still shows those recipes and the"

[[items]]
name = "recipe-type-layouts"
value = "Recipe viewer still shows chemical, block and ghost item slots and the potion any-mod hint"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/ui/RecipeTypeLayouts.java"
snippet = "// Untested: recipe viewer pages still show chemical, block and ghost item slots, and potion inputs still flash the"

[[items]]
name = "decoded-patterns"
value = "Pattern decode cache: crafters, matrix, tooltips as before; /reload with changed recipe updates patterns"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/crafter/DecodedPatterns.java"
snippet = "// Untested: Pattern Crafters, the Assembling Matrix and pattern tooltips work as before, and after a /reload that"

[[items]]
name = "shift-drag"
value = "Shift + drag moves stacks in and out of GTCEu machine UIs; held-stack spreading unchanged"
path = "src/main/java/com/yiran/minecraft/gtmqol/client/ShiftDragQuickMove.java"
snippet = "// Untested: Shift + drag over the inventory moves stacks into a GTCEu machine, and over machine slots back out;"

[[items]]
name = "patterns-window-speed"
value = "Assembling Matrix: patterns window fast with thousands of patterns; since 2026-11-14 (shared ItemGridWidget, CasingFrameBox) the matrix still forms and its window still takes and puts patterns"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/ui/ItemGridWidget.java"
snippet = "// Untested: the patterns window opens and updates quickly"

[[items]]
name = "matrix-fe-flush"
value = "Matrix speed/FE as before; short FE on shared-network hatches slows it instead of unpaid crafts; refused products arrive later"
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/matrix/AssemblingMatrixWork.java"
snippet = "    // Untested: crafting speed and FE use as before; with too little FE on hatches sharing one wireless network the"

[[items]]
name = "energy-cell-output-only"
value = "Wireless Energy Cell only gives power: an energy acceptor's power on the same ME network fills AE2's energy cells, not the wireless network; the ME network still runs from the wireless network"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/wireless/energy/ae2/WirelessEnergyCellMachine.java"
snippet = "// Untested: an energy acceptor's power on the same ME network goes into AE2's energy cells, not the wireless network"

[[items]]
name = "matrix-upload-toast"
value = "Shift-click Encode uploads with a toast over the terminal; a duplicate or no room says so and the pattern stays; a plain click doesn't upload; scrolled-down patterns window then a search shows the matches"
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/matrix/AssemblingMatrixUploadToast.java"
snippet = "// Untested: Shift-clicking encode uploads and shows the toast over the terminal; a copy or no room says so and the"

[[items]]
name = "potion-emi-exact"
value = "EMI: recipes for a splash potion fluid don't list the plain or lingering one's; filling a splash recipe into a Pattern Encoding Terminal takes the splash fluid"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/potion/PotionEmi.java"
snippet = "// Untested: in EMI, recipes for a splash potion fluid don't list the plain or lingering one's, and filling a splash"

[[items]]
name = "potion-jei-subtype"
value = "JEI without EMI: recipes for a splash potion fluid don't list the plain or lingering one's"
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/PotionFluidSubtypeInterpreterMixin.java"
snippet = "// Untested: with JEI (no EMI), recipes for a splash potion fluid don't list the plain or lingering one's"

[[items]]
name = "pattern-shift-icon"
value = "Holding Shift shows Crafting Patterns as what they craft (inventory, pattern crafter, patterns window); chests keep the pattern look; releasing Shift brings the pattern back"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/crafter/CraftingPatternModel.java"
snippet = "// Untested: holding Shift shows Crafting Patterns as what they craft (inventory, pattern crafter, patterns window)"

[[items]]
name = "pattern-wear-modular"
value = "The modular pattern crafter wears tools like the single block; a run stops at the last usable tool (worn-out reason shown)"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/crafter/PatternWear.java"
snippet = "// Untested: the modular pattern crafter wears tools like the single block, and a run stops at the last usable tool"

[[items]]
name = "hnn-training"
value = "HNN simulation chamber (and modular): N parallels add N data when the run ends (not when interrupted), predictions average the accuracy per craft also with many parallels, circuit 1 trains from Faulty on without a matrix up to max tier; EMI/JEI show the learning line"
path = "src/main/java/com/yiran/minecraft/gtmqol/gregification/hostilenetworks/SimulationTraining.java"
snippet = "// Untested: in the simulation chamber (and its modular multiblock), a run of several parallels adds as many data to"

[[items]]
name = "hnn-loot-fabricator"
value = "HNN loot fabricator: the ghost mark picks the drop, single-drop models need none; the recipe viewer shows both machines' recipes; crafting recipes exist"
path = "src/main/java/com/yiran/minecraft/gtmqol/gregification/hostilenetworks/LootFabricatorLogic.java"
snippet = "// Untested: a prediction becomes the marked drop (a model with one drop needs no mark), EMI lists every model's drops"

[[items]]
name = "pattern-recipe-fallback"
value = "Crafting Pattern of a KubeJS recipe without an id still works after rejoining when ids swap; smithing substitutes take other templates/additions the recipe accepts, the base stays exact"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/crafter/CraftingPattern.java"
snippet = "// Untested: a pattern for a KubeJS recipe without an id (ATM10's netherite template duplication) keeps working after"

[[items]]
name = "steam-hatch-fluid-input"
value = "Wireless steam input hatch as a fluid input hatch: an electric multiblock forms with it and runs a recipe using steam; steam multiblocks still take it"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/wireless/steam/WirelessSteamMachines.java"
snippet = "// Untested: an electric multiblock forms with it in a fluid input spot and runs a recipe that uses steam"

[[items]]
name = "max-parallels"
value = "Parallel limit capped at 2e9 (GT's getMaxByInput took Integer.MAX_VALUE for no capabilities): gregified rotary condensentrator, UHV max amps, input fluid over 2.1G mB runs"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/overclock/Overclocking.java"
snippet = "// Untested: the gregified rotary condensentrator at UHV max amperage with over 2.1G mB of input fluid runs"

[[items]]
name = "me-output-hatch-buffer"
value = "GT ME output hatch buffers more than 2.1G mB of one fluid (network full or offline) and the machine keeps running"
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/ae2/MEOutputHatchBufferMixin.java"
snippet = "// Untested: an ME output hatch buffers more than 2.1G mB of one fluid (ME network full or offline) and the machine"

[[items]]
name = "optional-tags"
value = "Our entries in shared tags are optional: with circuits.universalCircuits off, or without AE2, no \"Couldn't load tag\" in the log and circuit recipes still take every circuit of the tier"
path = "src/main/java/com/yiran/minecraft/gtmqol/GTMQoLAddon.java"
snippet = "// Untested: with circuits.universalCircuits off (or without AE2) the log has no \"Couldn't load tag\" line and GT's"

[[items]]
name = "ghost-type-registration"
value = "Ghost ingredient types registered in init: a Ghost Ingredient Hatch keeps its marked items and fluids after rejoining"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/ghost/GhostIngredients.java"
snippet = "// Untested: a Ghost Ingredient Hatch keeps its marked items and fluids after rejoining the world"

[[items]]
name = "perfect-oc-gap"
value = "Perfect overclock: a recipe of 128-255 ticks one tier above its own (512-1023 two tiers, ...) is overclocked again; it ran at base speed (Smart Assembly Factory, modular machines)"
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/OverclockingLogicMixin.java"
snippet = "// Untested: a perfect-overclock machine (e.g. the Smart Assembly Factory) one tier above a 128-255 tick"

[[items]]
name = "me-assembler-machines"
value = "ME Assembler / ME Circuit Slicer are now named \"ME ...\" and registered through our tiered machine: ones placed before keep their contents and work"
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/AEProcessing.java"
snippet = "// Untested: ME Assemblers and ME Circuit Slicers placed before 3.5 keep their contents and still work"

[[items]]
name = "modular-names"
value = "Modular machines are named after their single block (\"Modular ME Assembler\", \"Modular HNN Simulation Chamber\") and have a tooltip (3x3x3, 8x faster / fuel lasts 8x)"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/modular/ModularMachines.java"
snippet = "// Untested: modular machines are named after their single block (\"Modular ME Assembler\") and say"

[[items]]
name = "universal-input-paste"
value = "ME Universal / Dual Input: pasting another configuration with a Data Stick while it works never makes a recipe consume the new item for the old one"
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/parts/MEUniversalInputPartMachine.java"
snippet = "// Untested: pasting another configuration with a Data Stick onto a working ME Universal / Dual Input never"

[[items]]
name = "matrix-reload"
value = "Assembling Matrix after /reload with a changed recipe offers and crafts the new result; Shift-cancel gives inputs back at once; a non-wearing Crafting Pattern job above 2.1G crafts starts"
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/matrix/AssemblingMatrixMachine.java"
snippet = "// Untested: after /reload with a changed recipe, an Assembling Matrix offers and crafts the new result"

[[items]]
name = "wireless-hatch-window"
value = "Wireless energy hatch window: closing it untouched keeps amperage and overclock (another player's change survives); changing them and closing or Save still applies"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/wireless/energy/WirelessEnergyHatchPartMachine.java"
snippet = "// Untested: closing a wireless energy hatch's window without touching anything keeps amperage and overclock,"

[[items]]
name = "stacklike-simulated"
value = "Recipes taking chemicals from an ME Universal Input or a pattern buffer still start and run (inputs are now simulated against the storage)"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/stacklike/GenericStackLikeNotifiableHandler.java"
snippet = "// Untested: recipes taking chemicals from an ME Universal Input or a pattern buffer still start and run"

[[items]]
name = "energy-cell-max"
value = "Wireless Energy Cell on an ME network with normal energy cells: stored / maximum power look sensible, also after the wireless cell is removed"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/wireless/energy/ae2/WirelessEnergyCellMachine.java"
snippet = "// Untested: an ME network with the cell and normal energy cells shows a sensible stored / maximum power, also"

[[items]]
name = "proxy-output-marks"
value = "ME Pattern Buffer Proxy of an Overclocked ME Pattern Buffer with Mark Pattern Outputs on: two patterns with the same inputs and different outputs each run their own recipe in the proxy's multiblock (ae2.pattern-output-marks)."
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/ae2/MEPatternBufferProxyStackLikeMixin.java"
snippet = "// Untested: a multiblock fed through an ME Pattern Buffer Proxy"

[[items]]
name = "circuit-tags-runtime"
value = "With Mekanism: GT recipes take Mekanism's control circuits and Mekanism's take GT circuits of the tier; mekanismCircuitTags off + /reload ends it (recipes.circuit-tags)."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/circuit/CircuitTags.java"
snippet = "// Untested:"

[[items]]
name = "wireless-settings-permission"
value = "A player outside the bound player's team can't change a wireless hatch's amperage/overclock, a cube's sides, an accessor's or cover's amperage, the steam accessor's auto output (action bar message, old value back); owner, team member, op can."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/wireless/WirelessBindingTrait.java"
snippet = "// Untested: a player outside the bound player's team"

[[items]]
name = "channel-stale-endpoint"
value = "A computation/data channel without a router whose only transmitter was lost with its region (deleted/regenerated chunk) takes a new transmitter once the old position is loaded, instead of 'router needed'."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/wireless/channel/ChannelSavedData.java"
snippet = "// Untested: a channel whose only transmitter was lost"

[[items]]
name = "steam-cover-tag"
value = "An output Wireless Steam Cover drains another mod's steam (any fluid in the steam tag) into the network, not only GT's steam."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/wireless/steam/WirelessSteamCover.java"
snippet = "// Untested: an output Wireless Steam Cover also drains"

[[items]]
name = "advanced-chip-engraving"
value = "Advanced Chip Engraving Factory forms (preview, auto build); EMI shows the product as a ghost ingredient; Silicon Wafer + marked ILC Wafer gives 4 in 4x the time, a non-wafer input 1x in 1x; nothing runs unmarked"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/engraving/AdvancedChipEngraving.java"
snippet = "// Untested: the Advanced Chip Engraving Factory forms"

[[items]]
name = "reload-ingredient-reads"
value = "Launch and load a world: Mek enrichment chamber / metallurgic infuser take iron ore / iron ingot, Create saw takes tagged inputs; EMI lists gregified Mek recipes with tag inputs"
path = "src/main/java/com/yiran/minecraft/gtmqol/gregification/LoadingTags.java"
snippet = "// Untested: launch the game and load a world: Mekanism's enrichment chamber and metallurgic infuser take tagged"

[[items]]
name = "chemical-lookup-keys"
value = "Launch, load a world: the gregified metallurgic infuser runs carbon and redstone infusing (tagged infuse types) with the right amounts"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/stacklike/mekanism/ChemicalStackLike.java"
snippet = "// Untested: after launching and loading a world, the gregified metallurgic infuser runs carbon and redstone"

[[items]]
name = "client-prepare"
value = "On a dedicated server, EMI shows the ghost mark of Create saw recipes that share inputs (the client never ran MarkCoveredRecipes.prepare before; tags may arrive after recipes on 1.20)"
path = "src/main/java/com/yiran/minecraft/gtmqol/gregification/client/GregificationClient.java"
snippet = "// Untested: on a dedicated server, EMI shows the ghost mark of Create saw recipes that share inputs"

[[items]]
name = "dynamic-slots"
value = "EMI and JEI show every gregified multiblock recipe with its own slots, 3 per row: Create crushing horse armor's 5 outputs, Mekanism chemicals; no empty slot for a kind a recipe lacks"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/ui/DynamicRecipeSlots.java"
snippet = "// Untested: EMI (and JEI on 1.20) shows every gregified multiblock recipe with its own slots, three to a row: all"

[[items]]
name = "ghost-column"
value = "Recipes with a ghost ingredient (Create saw, Advanced Chip Engraving Factory) show it below the progress bar, the bar still level with the slots beside it, faded and slowly pulsing, inside the recipe's bounds, with its tooltip on hover"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/ghost/GhostIngredientRecipeViewer.java"
snippet = "// Untested: a recipe with a ghost ingredient (Create saw, MI assembler, Advanced Chip Engraving Factory) shows it"

[[items]]
name = "tag-ghosts"
value = "A KubeJS recipe with a \"#c:...\" ghost input runs with any item of the tag marked; EMI/JEI show the tag's items in its ghost slot"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/ghost/TagGhostIngredient.java"
snippet = "// Untested: a recipe with a tag ghost runs with any item or fluid of the tag marked (a gregified MI distillery"

[[items]]
name = "ghost-by-id"
value = "Clicking the + row of a ghost mark list empty-handed opens Mark by ID (hatch and single block popup); for minecraft:water only Add as fluid is active and shows water, an unknown id greys both buttons out and says so, Enter adds when only one kind matches, adding closes the popup"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/ghost/GhostIdPanel.java"
snippet = "// Untested: clicking the + row empty-handed opens it"

[[items]]
name = "me-data-center"
value = "ME Data Center in game: forms; one CPU per job plus one with the free storage; storage returns when a job ends; credits; locked while a job runs; broken casing pauses, reforming resumes; job survives a reload; breaking the controller cancels and returns items"
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/datacenter/MEDataCenterMachine.java"
snippet = "// Untested: in game, a formed ME Data Center with crafting units"

[[items]]
name = "me-data-center-stars"
value = "ME Data Center: the stars cover the glass of every side from just outside it, at any size and facing; CPU frames don't show through from far away; frames have their overlay on all six sides"
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/datacenter/MEDataCenterStarsRender.java"
snippet = "// Untested: a formed ME Data Center's glass is covered by the End portal's stars"

[[items]]
name = "me-data-center-compat"
value = "An AE2 lacking a member the ME Data Center uses: the probe throws a LinkageError and the controller shows \"This AE2 version is not supported\"; cannot be tried with the supported AE2"
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/datacenter/MEDataCenterCompat.java"
snippet = "// Untested: with an AE2 that lacks one of these"

[[items]]
name = "matrix-problems"
value = "Assembling Matrix: a Crafting Pattern whose catalyst is missing or worn out shows as a red Patterns with problems line in the controller (tooltip names it), the line leaves a few seconds after the catalyst is back or the job is cancelled, and the window keeps its layout when the line appears"
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/matrix/AssemblingMatrixMachine.java"
snippet = "// Untested: a pattern whose catalyst is missing or worn out shows under Patterns with problems in the"

[[items]]
name = "number-text"
value = "Short numbers (NumberText): ME Data Center storage, Assembling Matrix speed/crafting/stored, wireless network stored energy and monitor rates read like 232G with the full number in the tooltip; the +/- credit buttons say Locked while a job runs"

[[items]]
name = "interface-front"
value = "Assembling Matrix and ME Data Center interfaces connect to the ME network on their front only (before: all sides), also after a wrench turns them and after a reload; worlds with a cable on another side need rewiring"
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/matrix/AssemblingMatrixInterfaceMachine.java"
snippet = "// Untested: the Assembling Matrix and ME Data Center interfaces take a cable on their front only, also after a"

[[items]]
name = "me-cable-cover"
value = "ME Cable Cover: on a plain machine cables on any sides connect through it and channels pass (32 by default); on an ME hatch or pattern buffer cables connect on all sides, still after a wrench turn, front only again once removed; survives a reload; one per machine, not on a Machine Hull"
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/cablecover/MECableCover.java"
snippet = "// Untested: on a machine without an ME connection, cables on any sides connect through it and channels pass (32"

[[items]]
name = "personal-beacon-structure"
value = "Personal Beacon: forms on 1 and on 7 layers, also on a titanium floor; parts only on a layer's outer ring; preview and auto-build offer only the layer count; controller is a see-through beacon on a titanium base; creative tab has a Potion Beacon Core per effect"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/beacon/PersonalBeacon.java"
snippet = "// Untested: the beacon forms with the controller alone on top of 1 and of 7 layers"

[[items]]
name = "personal-beacon-effects"
value = "Personal Beacon: bound online players get the effects every 15 s at their hatch levels, other dimensions too; Not enough FE without FE"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/beacon/PersonalBeaconMachine.java"
snippet = "// Untested: a bound online player gets the effects every 15 s"

[[items]]
name = "beacon-chunk-loading"
value = "Personal Beacon Chunk Loader keeps the beacon working with nobody near; released when broken; again after restart"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/beacon/PersonalBeaconMachine.java"
snippet = "// Untested: with a chunk loader the beacon keeps working"

[[items]]
name = "beacon-flight"
value = "Flight effect lets survival players fly and ends cleanly; Flight Speed per level, speed resets after it ends and after death"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/beacon/BeaconEffects.java"
snippet = "// Untested: Flight lets a survival player fly"

[[items]]
name = "potion-core-infuser"
value = "Potion Core Infuser: potions turn into time at 1A EV (strong ×2 per level, lingering ×4), wrong potions refused, core at 24 h, Clear"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/beacon/PotionCoreInfuserMachine.java"
snippet = "// Untested: a potion piped or poured in turns into time"

[[items]]
name = "beacon-beam"
value = "Personal Beacon beam above a working beacon, coloured by its effects"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/beacon/PersonalBeaconBeamRender.java"
snippet = "// Untested: the beam shows above a working beacon"

[[items]]
name = "beacon-socket-core"
value = "Personal Beacon Core Socket shows a white core on all six sides, and the core in its effect's colour once one is in"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/beacon/PersonalBeaconCoreSocketMachine.java"
snippet = "// Untested: a socket shows a white core on all six sides"

[[items]]
name = "beacon-effect-icons"
value = "Flight shows the elytra as its effect icon, Flight Speed three elytras stacked"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/beacon/BeaconEffects.java"
snippet = "// Untested: Flight lets a survival player fly"

[[items]]
name = "personal-beacon-reform"
value = "Personal Beacon: breaking a lower-layer block leaves a smaller working beacon, the parts of the lost layers are plain again; after adding a layer, Check structure takes it in; any structure change stops the running cycle and the next counts only the parts still there"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/beacon/PersonalBeaconMachine.java"
snippet = "// Untested: breaking a block of a lower layer leaves a smaller beacon"

[[items]]
name = "beacon-sound"
value = "Personal Beacon: hums like a vanilla beacon while working, with the activate and deactivate sounds; the beam starts inside the controller and is there in every cycle, also after a restart and a structure change"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/beacon/PersonalBeaconMachine.java"
snippet = "// Untested: a working beacon hums like a vanilla one"

[[items]]
name = "certainty-parallels"
value = "Probable Certainty Device with parallels: each chanced output comes out once per parallel (before: once per recipe, so 1/parallels of it)"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/probable/ProbableDevicePartMachine.java"
snippet = "// Untested: with parallels, a Probable Certainty Device gives every chanced output once per parallel"

[[items]]
name = "potion-core-infuser-recipes"
value = "Potion Core Infuser: EMI page with every potion (plain, lingering) and how much makes a core; a core from exactly 24 h clears the stored effect"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/beacon/PotionCoreInfuserRecipes.java"
snippet = "// Untested: EMI shows a Potion Core Infuser page with each potion, plain and lingering, and the amount that makes a"

[[items]]
name = "keep-vanilla-recipes"
value = "recipes.keepVanillaRecipes on: vanilla TNT, sand -> glass, bucket, paper, charcoal, flint and steel craftable next to GTCEu's harder recipes; 3x3 compression of GT materials still works; off: GTCEu removes them again"
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/RecipeRemovalMixin.java"
snippet = "// Untested: with recipes.keepVanillaRecipes on"

[[items]]
name = "total-runs-overflow"
value = "Batch mode on a multiblock with a huge parallel hatch and subtick parallels (above 2.1 billion crafts before): chanced outputs come out, total runs positive (at most 2,000,000,000)"
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/gtceufix/GTRecipeMixin.java"
snippet = "// Untested: a batch-mode multiblock with a huge parallel hatch"

[[items]]
name = "parallel-input-amounts"
value = "A multiblock fed from an ME network with over 2.1 billion of an input it uses 2+ per craft, at parallels needing more than 2.1 billion of it per run: the full amount is taken (before: at most 2.1 billion)"
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/gtceufix/ParallelLogicMixin.java"
snippet = "// Untested: a multiblock fed from an ME network with over 2.1 billion of an input it uses 2 or more of per craft, with"

[[items]]
name = "gtceu-374-lang"
value = "1.20 on GTCEu build 374 (lang refactor #3246): every machine of ours shows its name (keys are machine.gtmqol.* now), recipe types show theirs in the recipe viewer, and the GTCEu texts we reuse (network status, auto-pull, part sharing, parallel, voltage lines, per tick) are not raw keys."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/wireless/energy/WirelessEnergyMachines.java"
snippet = "GTCommonComponents.Tooltips.voltage(IO.IN, tier)"

[[items]]
name = "gtceu-374-jei"
value = "1.20 on GTCEu build 374: nothing through JEI has run (dev has EMI now; players need JEI 15.74.0.234 or newer with the new ModularUI): recipe lookups, stack-like slots in GT recipes, pattern encoding from JEI leaving out not consumed inputs, the Pattern Crafter's transfer."
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/ae2/EncodePatternTransferHandlerMixin.java"
snippet = "// Untested: with gtceu build 374"

[[items]]
name = "server-upload-toast"
value = "A dedicated server should start again (AssemblingMatrixUploadToast lost @OnlyIn; only 1.21's headless dev server was run): on a server, Shift-clicking encode still uploads the pattern to the Assembling Matrix and shows the toast."
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/matrix/AssemblingMatrixUploadToast.java"
snippet = "// No @OnlyIn:"

[[items]]
name = "config-labels"
value = "Config screen: options show readable names (AE2, ME, FE spelled right)."
path = "src/main/java/com/yiran/minecraft/gtmqol/data/lang/ConfigurationLang.java"
snippet = "// Untested: the config screen shows"

[[items]]
name = "item-grid-window"
value = "Assembling Matrix patterns window and ME Data Center storage window: search, put in, take out, locked slots."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/ui/ItemGridWindow.java"
snippet = "// Untested: the matrix and data center windows"

[[items]]
name = "wireless-machine-interface"
value = "Every wireless machine binds to the placer, energy hatches and accessors get the default amperage, a data stick copies and pastes the binding."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/wireless/IWirelessMachine.java"
snippet = "// Untested: every wireless machine binds"

[[items]]
name = "cable-cover-tick"
value = "ME Cable Cover still connects when placed and after a world reload."
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/cablecover/MECableCover.java"
snippet = "// Untested: still connects after a reload"

[[items]]
name = "voidminer-fishingpond-move"
value = "Void Miner and Industrial Fishing Pond: form, run, open their popups; a pond with an energy hatch in an unloaded chunk stops drawing from it."
path = "src/main/java/com/yiran/minecraft/gtmqol/common/voidminer/VoidMiner.java"
snippet = "// Untested: miner and fishing pond"

[[items]]
name = "matrix-break-order"
value = "Assembling Matrix with queued work: break a casing, then the controller; items still go to the network."
path = "src/main/java/com/yiran/minecraft/gtmqol/integration/ae2/matrix/AssemblingMatrixMachine.java"
snippet = "// Untested: breaking a casing first"

[[items]]
name = "split-batches"
value = "A big job on AE2's own CPU cut into equal batches finishes with the right counts."
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/ae2/CraftingCpuLogicBatchMixin.java"
snippet = "// Untested: a job cut into several equal batches"

[[items]]
name = "pb-machine-ui"
value = "Windows and recipe viewer pages of the five PB machines: slots in place, icons, tooltips on empty slots, progress bars filling, shift-click"
path = "src/main/java/com/yiran/minecraft/gtmqol/gregification/productivebees/BeeMachineUI.java"
snippet = "// Untested: windows and recipe viewer pages of the five PB machines"

[[items]]
name = "preview-menu-crash"
value = "Multiblock preview: click a block with several candidates twice, open its menu, click elsewhere: no crash"
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/gtceufix/AbstractMenuButtonMixin.java"
snippet = "// Untested: in the multiblock preview, click a block with several candidates twice"
+++
Remind the user of these at the start of a session. Once one is checked: delete its Untested: comment; the item goes stale, then remove it (index_update remove_items).