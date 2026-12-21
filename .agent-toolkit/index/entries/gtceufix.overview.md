+++
title = "Upstream bug workarounds in core/mixins/gtceufix: rules, which exist on which branch, recheck after bumps"
keys = [ "1.20.1", "both branches", "modularui bug", "remove once fixed" ]
updated = "2026-11-17 05:06:55"
checked = "2026-11-17"

[[items]]
name = "folder"
value = "the gtceufix mixins folder (the 1.21 list above); stale when a fix is added or removed"
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/gtceufix"
dir = [ "AABBHighlightColorMixin.java", "AABBHighlightSeeThroughMixin.java", "AbstractMenuButtonMixin.java", "AbstractWidgetMenuMixin.java", "BaseSchemaRendererMixin.java", "BlockEntityWithBERModelRendererMixin.java", "BloomSafeModeMixin.java", "DummyChunkSourceMixin.java", "EmiCallWrapperMixin.java", "EnergyContainerListMixin.java", "FluidRecipeCapabilityMixin.java", "GTRecipeMixin.java", "ItemDataComponentMapIngredientMixin.java", "MEPatternBufferInternalSlotMixin.java", "MachineModelVariantOrderMixin.java", "ParallelLogicMixin.java", "RecipeLogicMixin.java", "RecipeRunnerMixin.java", "ToolRecipeHandlerMixin.java", "jei/" ]

[[items]]
name = "jei-config"
value = "own mixin config for jei/JeiRecipeSlotMixin"
path = "src/main/resources/gtmqol.jeifix.mixins.json"
snippet = "\"package\": \"com.yiran.minecraft.gtmqol.core.mixins.gtceufix.jei\","
+++
Mixins in `core/mixins/gtceufix/` work around bugs in GTCEu, ModularUI, JEI or NeoForge interplay. Each class javadoc says what it fixes and ends with "Remove once ... fixes it": delete it when upstream does (check on every GTCEu / MUI bump, see skill.gtceu-upgrade).

Branch membership (checked 2026-11-08, GTCEu 1.21 build 139 / 1.20 build 337):
- On **both** branches: `AbstractMenuButtonMixin`, `AbstractWidgetMenuMixin`, `BaseSchemaRendererMixin`, `DummyChunkSourceMixin`, `EnergyContainerListMixin`, `FluidRecipeCapabilityMixin` (and `GTEmiRecipeMixin` on 1.20.1 only since 2026-12-20: fluid outputs keep their NBT in EMI), `MachineModelVariantOrderMixin`, `GTRecipeMixin` and `ParallelLogicMixin` (gtceufix.total-runs-overflow), `RecipeLogicMixin`, `RecipeRunnerMixin` (the 1.20.1 one merges GTCEu 1.20's `SizedIngredient`/`FluidIngredient`, the 1.21 one NeoForge's sized ingredients).
- **1.21 only** (bugs absent in 1.20.1's GTCEu or MUI/JEI setup): `AABBHighlightColorMixin`, `AABBHighlightSeeThroughMixin`, `BlockEntityWithBERModelRendererMixin` (gtceufix.ber-render-box), `BloomSafeModeMixin`, `EmiCallWrapperMixin`, `ItemDataComponentMapIngredientMixin`, `MEPatternBufferInternalSlotMixin`, `ToolRecipeHandlerMixin` (gtceufix.tool-recipe-power-unit), `jei/JeiRecipeSlotMixin` (own config `gtmqol.jeifix.mixins.json`).
- Deleted after the 2026-10-14 GTCEu bump (fixed upstream): `GTMuiWidgetsMixin` (empty circuit slot couldn't take a ghost circuit, GTCEu #5540) and `GTRecipeTypeMixin` (custom recipe logic not copied into the type, #5541).
- Deleted after the 2026-11-08 bump (1.21 build 139): `GameDataMixin` (the duplicate `gtceu:recipe_type` RegisterEvent that crashed SuperMartijn642's Core Lib and CyclopsCore: GTCEu #5621 removed the fake registry, and the vanilla recipe type registry no longer moves in front of ATTRIBUTE) and `GTRecipeCategoryMixin` (default categories showed raw `recipe_category.*` keys: GTCEu now uses the recipe type's key for them).
- Deleted after the 2026-12-20 bump (1.21 build 165, GTCEu #5688 "Fix potion brewing recipes"): `GTRecipeBuilderMixin` and the 1.21 `GTEmiRecipeMixin` (fluid outputs keep their data components now: `RecipeHelper.makeOutputSizedFluidIngredient`, `NeoForgeEmiStack.of`) and `PotionFluidTypeMixin` (potion fluids are named with the potion item's keys). Nothing was fixed on 1.20 (build 374).

Per-fix entries: gtceufix.*.

Upstream check 2026-11-16 (GregTech-Modern 1.20.1 d24b74a, 1.21 d5bafc8; clone in E:/code/Minecraft/GregTech-Modern/<branch>, issues from #2096 and PRs from #3954 searched): every mixin here is still needed, none fixed upstream and no open PR fixes one. Reported upstream without a PR: AEConfigSyncHandler (#5567), EnergyContainerList.hasPrimeFactorGreaterThanTwo (#3697, since 2025-08), maybe the bloom crash (#5449, no stack trace in the text). Not reported: all others. ModularUI's own bugs (AbstractWidget menu, BaseSchemaRenderer, DummyChunkSource, RecipeSlotAccessor) belong to brachy.modularui, whose tracker was not checked.

Upstream check 2026-12-20 (1.20.1 c076f1c, 1.21 2d08027; the old 1.21 head was d5bafc8, the tag `pre-bump-20261220` in the 1.21 clone points at the 1.20.1 commit by mistake): the diff of every patched class since the old pin was read. Still needed: all that remain. `FluidRecipeCapabilityMixin` is unchanged upstream (inputs are still a component ingredient over the fluid tag).

Deleted 2026-12-21: `AEConfigSyncHandlerMixin` (#5567). ModularUI 3.3.1-20261125 build 9 writes a sync packet when `syncToClient` is called, not when it is encoded.
