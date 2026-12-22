+++
title = "Upstream bug workarounds in core/mixins/gtceufix: rules, which exist on 1.20.1 vs 1.21.1, recheck after bumps"
keys = [ "both branches", "modularui bug", "remove once fixed" ]
updated = "2026-11-17 05:07:27"
checked = "2026-11-17"

[[items]]
name = "package"
value = "The gtceufix mixins (directory link: stale when one is added or removed)"
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/gtceufix"
dir = [ "AbstractMenuButtonMixin.java", "AbstractWidgetMenuMixin.java", "BaseSchemaRendererMixin.java", "DummyChunkSourceMixin.java", "EnergyContainerListMixin.java", "FluidRecipeCapabilityMixin.java", "GTEmiRecipeMixin.java", "GTRecipeMixin.java", "MachineModelVariantOrderMixin.java", "MetaMachineMixin.java", "ParallelLogicMixin.java", "RecipeCapabilityMixin.java", "RecipeLogicMixin.java", "RecipeRunnerMixin.java" ]

[[items]]
name = "mixin-config-common"
value = "Common gtceufix mixins in gtmqol.mixins.json"
path = "src/main/resources/gtmqol.mixins.json"
snippet = "\"gtceufix.RecipeRunnerMixin\""

[[items]]
name = "mixin-config-client"
value = "Client gtceufix mixins in gtmqol.mixins.json"
path = "src/main/resources/gtmqol.mixins.json"
snippet = "\"gtceufix.DummyChunkSourceMixin\""

[[items]]
name = "canner-feature"
value = "Feature mixin kept outside gtceufix"
path = "src/main/java/com/yiran/minecraft/gtmqol/common/potion/PotionCanningLogic.java"
snippet = "public enum PotionCanningLogic implements GTRecipeType.ICustomRecipeLogic {"
+++
Mixins in `core/mixins/gtceufix/` work around bugs in GTCEu or ModularUI. Each class javadoc says what it fixes and ends with "Remove once ... fixes it": delete it when upstream does (check on every GTCEu / MUI bump, see skill.gtceu-upgrade). All of them are listed in `gtmqol.mixins.json` (no separate config on 1.20.1).

On 1.20.1 (checked 2026-10-29 against GTCEu 327 / MUI 25: none of their targets changed upstream), all also on 1.21.1:
- common: `AbstractMenuButtonMixin`, `AbstractWidgetMenuMixin`, `EnergyContainerListMixin`, `FluidRecipeCapabilityMixin`, `GTRecipeMixin` and `ParallelLogicMixin` (gtceufix.total-runs-overflow), `RecipeLogicMixin`, `RecipeRunnerMixin`, `MachineModelVariantOrderMixin` (only matters in data generation)
- client: `GTEmiRecipeMixin`, `BaseSchemaRendererMixin`, `DummyChunkSourceMixin`
AbstractWidgetMenu, BaseSchemaRenderer, EnergyContainerList and RecipeLogic are byte-identical to 1.21.1 apart from imports; DummyChunkSource lacks 1.21.1's clear() wrapper (1.20.1's MUI has no clear); FluidRecipeCapability, GTEmiRecipe and RecipeRunner use NBT / GTCEu 1.20 ingredients where 1.21.1 uses data components / NeoForge sized ingredients.

1.21.1 only (bug absent on 1.20.1's GTCEu / MUI / JEI setup): AABB highlight color and see-through, BloomSafeMode, EmiCallWrapper, GameData (duplicate recipe_type RegisterEvent), GTRecipeBuilder (fluid output components), GTRecipeCategory lang, ItemDataComponentMapIngredient, MEPatternBufferInternalSlot, AEConfigSyncHandler, PotionFluidType, JEI RecipeSlot (own config), BlockEntityWithBERModelRenderer (dynamic renders culled with the controller's block: 1.21's renderer doesn't forward the model's render box, 1.20's MetaMachine.getRenderBoundingBox does). If one of these symptoms shows up on 1.20.1, port the fix from 1.21.1 rather than assuming it's absent.

Deleted after the 2026-10-14 GTCEu bump (fixed upstream, GTCEu #5540 ghost circuit into empty circuit slot, #5541 custom recipe logic copied into the type): GTMuiWidgetsMixin, GTRecipeTypeMixin.

`PotionCanningLogic` (canner potion representative recipes) is a feature, not a fix, and lives outside `gtceufix/`.

Per-fix entries: gtceufix.*.

Upstream check 2026-11-16 (GregTech-Modern 1.20.1 d24b74a, 1.21 d5bafc8; clone in E:/code/Minecraft/GregTech-Modern/<branch>, issues from #2096 and PRs from #3954 searched): every mixin here is still needed, none fixed upstream and no open PR fixes one. Reported upstream without a PR: AEConfigSyncHandler (#5567), EnergyContainerList.hasPrimeFactorGreaterThanTwo (#3697, since 2025-08), maybe the bloom crash (#5449, no stack trace in the text). Not reported: all others. ModularUI's own bugs (AbstractWidget menu, BaseSchemaRenderer, DummyChunkSource, RecipeSlotAccessor) belong to brachy.modularui, whose tracker was not checked.

Upstream check 2026-12-20 (GTCEu 1.20.1 build 374, c076f1c): nothing here is fixed upstream; every mixin stays. On 1.21 build 165 fixed the fluid output components (#5688), so `GTEmiRecipeMixin` is 1.20.1 only now.

1.20.1 only, found in game 2026-12-21 (both absent on 1.21's GTCEu):
- `MetaMachineMixin`: a formed multiblock in an unloading chunk loaded the chunk again (`setRenderState` -> `scheduleRenderUpdate` -> `getBlockState`), forever: 120 multiblocks left behind made 400 ms ticks. 1.21 has the check (#5032).
- `RecipeCapabilityMixin`: `getRecipeViewerStacks` / `getRecipeViewerFluidStacks` (#5783) pass the `Content` instead of its ingredient to `of(...)`; our stack-like capabilities throw and GTCEu's EMI plugin stops midway, so later GT recipes are missing.
- JEI (found in game 2026-12-22): GTCEu build 374 is written for JEI 15.20, ModularUI needs 15.74.0.234 or newer, and there two of GTCEu's mixins crash the game: `jei.FluidHelperMixin` on start (wrong descriptor; `core/JeiMixinErrorHandler.java` turns it into a warning, JEI's fluids lack GTCEu's extra lines) and `jei.FluidTankRendererMixin` on joining a world (VerifyError; `preApply` in `core/GTMQoLMixinPlugin.java` moves an int out of `this`'s slot, triggered by our empty `core/mixins/jei/FluidTankRendererMixin.java`). Delete all three once GTCEu merges #5791.
