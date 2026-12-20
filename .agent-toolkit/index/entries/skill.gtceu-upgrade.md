+++
title = "GTCEu upgrade: bump the pinned GTCEu v8 snapshot (and ModularUI) and what to recheck; use when upgrading GTCEu"
keys = [ "1.21", "gtceu_min_version", "gtceu_version", "mixin targets", "modularui_version", "mui", "require", "sources jar", "version pin" ]
updated = "2026-11-08 19:54:12"
checked = "2026-11-08"

[[items]]
name = "pinned-version"
value = "The pinned GTCEu snapshot coordinate (bumped by hand)."
path = "gradle.properties"
snippet = "gtceu_version="

[[items]]
name = "mui-version"
value = "The pinned MUI snapshot, bumped with GTCEu."
path = "gradle.properties"
snippet = "modularui_version="

[[items]]
name = "require-count"
value = "Step 3 example: a require count that crashes at load when GTCEu changes its calls (the large boiler's two setExactLimit calls)."
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/GTMachineUtilsMixin.java"
snippet = "require = 2)"

[[items]]
name = "manual-compression"
value = "Method list to compare with GTCEu's uses of disableManualCompression."
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/ManualCompressionMixin.java"
snippet = "@ModifyExpressionValue(method = { \"disableManualCompression\", \"init\", \"processNugget\", \"processBlock\","
+++
gradle.properties pins `gtceu_version` to a timestamped snapshot (1.20.1 artifact) and `modularui_version`; both are bumped by hand. 1.21.1 does the same with its own artifact.

Steps:
1. Pick the newest build from maven.gtceu.com `.../8.0.0-SNAPSHOT/maven-metadata.xml`.
2. Check upstream `gradle/forge.versions.toml` / `libs.versions.toml` on GTCEu's `1.20.1` branch (registrate, configuration, AE2, EMI, JEI, `mui`). Even with `mui = 3.3.1-SNAPSHOT` unchanged the MUI snapshot moves: take the MUI build current when the GTCEu snapshot was published, or MUI mismatches show up as `NoSuchMethodError` at runtime.
3. Diff the old and new sources jars (unpacked in `.gtceu-src`; MUI sources in `.mui-src`; re-extract both on every bump, a stale copy hides changes: the build number of a snapshot doesn't say which commits it holds, so diff the jars rather than the GitHub commit range) and reread every mixin target, including constructors that start delegating with this(...) (an `<init>*` injection then runs twice, as build 327 did to `SimpleSteamMachine`; features on existing machines go through MachineFeatures, api.machine-features, which isn't affected): injection points, `require =` counts (grep `require =`; e.g. `GTMachineUtilsMixin` 2 for the large boiler, `MEPatternBufferPartMachineMixin` 5; a wrong count crashes at load), regex lambda selectors (`GTMultiMachinesMixin`, `GTMachineUtilsMixin`, `GTSingleblockMachinePanelsMixin`) and fixed javac lambda names (`ResearchOverclockMixin` `lambda$build$1`; RecipeDB's in step 7). Then run `runData`: `MixinTargetCheck` (common/test, data runs only) loads every class our mixins target and fails the run on any mixin that doesn't apply; a data run alone never loads machine UIs, screens or recipe viewers, which is how `MachineUIPanelBuilderMixin` missed `build` getting a `PosGuiData` argument. The log line `Mixin targets loaded: n of m` shows it ran.
4. For `gtceufix/` mixins check whether upstream fixed the bug and delete them then (gtceufix.overview). The MUI targets (`AbstractWidgetMenuMixin`, `BaseSchemaRendererMixin`, `DummyChunkSourceMixin`) need a check against the new MUI snapshot too.
5. `ManualCompressionMixin`: grep GTCEu for `disableManualCompression` and compare with its method list (steam.manual-compression). Same for `removeVanillaTNTRecipe` / `hardGlassRecipes` in `RecipeRemovalMixin`.
6. Check APIs we rely on (build 337: `SyncDataHolder.markClientSyncFieldDirty` warns for names that aren't `@SyncToClient` fields, persistent traits mark the `traitHolder` field dirty; 2026-10 examples: `ChemicalHelper.getItem` returns null instead of AIR, `MultiPredicate.getParent` removed by the predicate rework #5342/#5407).
7. RecipeDB grouped search: `RecipeDB.fromHolder`, `getNext`, the lambda name, `SearchFrame.index`, the buffer's `workers` / `Worker.slot` (accessor mixins), and the `RecipeRunner` grouping rules `canFollow` mirrors (recipedb.v8-handler-groups).
8. Look for new upstream features overlapping ours.

`gtceu_min_version` (mods.toml lower bound, `8.0.0-SNAPSHOT`) stays separate from the pinned coordinate because GTCEu reports `8.0.0-SNAPSHOT+<commit>` at runtime.

2026-12-20 bump (1.21 build 165, 1.20 build 374), what cost time:
- A compile that passes says nothing about mixins: `runData` (MixinTargetCheck) found three stale targets. Read the failures one at a time, each run stops at the first.
- GTCEu's own lang keys: collect the `gtceu` keys we use in Java and look each up in upstream's generated `en_us.json`; for a missing one, find the old English text in the old `en_us.json` and the key that has that text now. Nothing fails at compile or load for a renamed key.
- A headless dedicated server checks loading in a minute and found a client-only class in a mixin: in the run directory set `level-name` to a throwaway world and another port in `server.properties` (put the file back after), start `runServer` with `JAVA_TOOL_OPTIONS=-Djava.awt.headless=true`, wait for `Done (`, read the log, kill the process that listens on the port. 1.20's run directory has no `eula.txt`: the user accepts that, not the agent.
- A client without clicking: move the server's throwaway world into `run/saves` and start `runClient --args="@<repo>/build/moddev/clientRunProgramArgs.txt --quickPlaySingleplayer <world>"` (`--args` replaces the arguments, so the args file comes first); the log shows the join and EMI's plugins loading. The game window takes no background clicks, so anything clicked needs full-screen control, which the user finds slow.
