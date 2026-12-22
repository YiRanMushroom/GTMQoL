# GTMQoL Current Context

Handoff for a new session: general working notes and what is open right now. Rules, build setup and design are in
the doc index (see `CLAUDE.md`), not here.

## Branches

Two long-lived branches, kept in sync with cherry-picks. Features go on both unless marked 1.21 only.

| Branch | Version | Notes |
|---|---|---|
| `1.21` (this checkout, the default branch) | NeoForge 21.1, Java 21 | Features are written here first; the main released version, the one the user tests in game |
| `1.20` | Forge 47, Java 17 | ModDevGradle legacyForge; gets all content, not tested in detail (the user will when there is time) |

- The 1.20.1 worktree sits next to this one (`..\GTMQoL-1.20.1`). The user works on two computers, so paths differ
  (`C:\Users\yiran.wang\IdeaProjects\` or `E:\code\Minecraft\`): check `git worktree list` and the checked-out branch
  before porting.
- 1.21 only: MI gregification (MI has no Forge 1.20.1 build); KubeJS machines' late regeneration (modular and
  electric implosion copies of KubeJS recipes). Other differences: `build.branch-differences`.
- GTCEu v8 snapshot, pinned on both (`gradle.properties`, bumps: `skill.gtceu-upgrade`). Java only.

## In progress

- 3.11.1 (released 2026-12-22): 3.11.0 was run in game on both branches. 1.20 had three bad bugs, fixed there (its
  `context.md`). Both: the beehive's recipe page text ran under the ID button (removed, the machine's tooltip says
  it), the miner's and pond's settings have the name above a number that can be typed. Checked: the PB
  machines, electric tools, matrix giving back its queue, config screen, preview, wireless binding, miner and pond,
  every multiblock's auto-build and window.
- 3.11.3 (released 2026-12-22): the Pattern Crafter lost a tool's last use(s) for nothing; `crafter.pattern`.
- 3.11.2 (released 2026-12-22): an item in hand can be put in anywhere in the matrix's and data center's item window
  (only the filled rows took it). Checked in game 2026-12-22 too: those windows, ME Cable Cover after a chunk reload,
  cake pattern giving 15 buckets for 5 crafts, default amperage, steam accessor toggle. JEI on 1.20: see its
  `context.md` (crashed on start, worked around there).
- In-game tests (2026-12-22, after 3.11.2): `src/gametest`, both branches, 15 tests pass; see `build.game-tests`.
- The Assembling Matrix can't form at auto-build's default size: 3x3x3 has one inner block and it needs two cores.
  One block larger works. Not changed.
- Second improvement pass (2026-12-21), in 3.11.0 (released 2026-12-21): see `plan.improvement-2026-11`,
  in-game checks in `status.untested`. 1.21 also: electric tools can be crafted with charged power units again
  (`gtceufix.tool-recipe-power-unit`, not reported upstream), AEConfigSyncHandlerMixin deleted (ModularUI fixed it).
- Also in 3.11.0: new windows and recipe pages for the five PB machines (`gregification.pb-beehive`),
  ghost slots below a level progress bar, and a guard for the multiblock preview menu crash.
- 3.10.0 (2026-12-20) released the GTCEu bump below. Upstream PR #5660 is approved and waits for its merge.
- Committed and pushed on both branches, not released: tag ghost ingredients (`ghost.tags`; MI fluid marks follow
  the GT fluid), per-recipe recipe viewer slots (`recipeviewer.dynamic-slots`, `DynamicRecipeSlots.ANY` for every
  gregified multiblock), ghost slots by the progress bar (`ghost.recipe-viewer`) and Mark by ID
  (`ghost.list-widget`). The user checked the slots and Mark by ID on 1.21; still to check: `status.untested`
  tag-ghosts, ghost-column (and on 1.20 dynamic-slots, ghost-by-id with JEI).
- 3.7.0 (2026-11-14) released the ME Data Center (`ae2.me-data-center`), the Assembling Matrix's Patterns with
  problems line (`ae2.assembling-matrix`) and short numbers (`NumberText`, `skill.modular-ui`). The user tried all of
  it in game on 1.21; on 1.20 it is untried (`status.untested` there). Not triable: me-data-center-compat.
- GTCEu bump (released as 3.10.0): 1.21 build 165 / MUI 3.3.1-20261125 build 9, 1.20 build
  374 / MUI build 31 (`skill.gtceu-upgrade` has what cost time). 1.21 lost three gtceufix mixins upstream fixed
  (`gtceufix.overview`) and runs 1.20's auto-build now. 1.20 took GTCEu's lang refactor (machine names are
  `machine.gtmqol.*`, GTCEu's own keys renamed) and has EMI, not JEI, in dev: players need JEI 15.74.0.234 or newer
  with the new ModularUI, say so in the release notes. A dedicated server crashed on start before (client-only toast
  class in a mixin): fixed on both. Checked: runData on both, a headless server and a client joining a world on 1.21,
  the client's main menu on 1.20. Nothing was clicked in game (`status.untested` gtceu-165-*, gtceu-374-*,
  server-upload-toast).
- 3.9.2 (2026-11-16): gtceufix `ParallelLogicMixin` puts `Overclocking.room` into every ParallelLogic call, now
  also bounding each multiplied item and fluid amount at int (inputs above 2.1G per run were partly free); the 3.9.1
  room caps at our call sites are gone (`gtceufix.total-runs-overflow`). Untried in game (`status.untested`
  parallel-input-amounts).
- 3.9.1 (2026-11-16) fixed lost chanced outputs and negative total runs above 2^31 crafts per run
  (`gtceufix.total-runs-overflow`); untried in game (`status.untested` total-runs-overflow).
- 3.9.0 (2026-11-16) released `recipes.keepVanillaRecipes` (`recipes.keep-vanilla-recipes`: one option keeps every
  vanilla recipe GTCEu removes and manual compression, in place of keepVanillaTNT / keepManualCompression) and the
  Potion Core Infuser's recipe page and 24 h fix (`multiblock.personal-beacon`). Untried in game on both branches
  (`status.untested` keep-vanilla-recipes, potion-core-infuser-recipes).
- 3.8.0 (2026-11-15) released the Personal Beacon and Potion Core Infuser (`multiblock.personal-beacon`), the ME
  Cable Cover (`ae2.me-cable-cover`), the Assembling Matrix and ME Data Center interfaces connecting on their
  front only, the ME Data Center's stars over its glass and CPU frame overlays on six sides. The user tried all of it in
  game on 1.21 (2026-11-15). On 1.20 all of it is untried (`status.untested` there).
- 3.6.0 (2026-11-12) released the Advanced Chip Engraving Factory (`multiblock.advanced-chip-engraving`) and
  the fix for gregification reading other mods' ingredients while recipes load (`gregification.loading-tags`; the
  dev client crashed at every first world load), with MI distillery/mixer marks and slot counts (`gregification.mi`).
  Nobody has tried them in game yet: `status.untested` advanced-chip-engraving, reload-ingredient-reads,
  chemical-lookup-keys, mi-marks-slots, client-prepare. `plan.improvement-2026-11` lists what is still open
  (structure proposals, small items, the parts no review read).

## Known bugs, not fixed

- Client resource reload breaks GTCEu bronze/steel themed UIs (user: leave it; workaround is to not reload, restart
  if hit). `ClassCastException: IDrawable$2 (NONE) cannot be cast to UITexture` in `MachineUIPanel.<init>`. Cause:
  ModularUI 3.3.1-SNAPSHOT `ThemeManager` merges the java theme with a shallow `addAllOf`, then `parse` writes
  `background: "none"` into GTCEu's registered `GTGuiTheme` JSON (still so in MUI `3.3.1-20261013`). Possible fix:
  a `gtceufix/` client mixin passing `builder.getJson().deepCopy()`.
- Upstream: on steam (BRONZE theme) panels the title and GT logo are pushed right and squeezed, GTCEu's own steam
  machines too.

## To do

- Untested changes to remind the user of (in-game checks): `status.untested`, each item linked to its `Untested:`
  comment in the code.
- Auto-build: substructures (`autobuild.*`).
- Stack-like: external chemical hatches.
- Code review of 2026-11-08: done, see `plan.code-review-2026-11` for what is left;
  in-game checks in `status.untested`.
- FE output hatch (`wireless.fe`): no multiblock uses its ability yet, the user has later machines in mind.

## Open questions for the user

- Two stocking parts of one multiblock can't stock the same key (gtceu's rule, extended to ours by `StockingParts`).
  The user dislikes it but has no better idea: both would see the full network amount and the recipe check would
  count it twice.
