# GTMQoL Current Context (1.20.1)

Handoff for a new session: what is specific to this branch and open right now. Rules, build setup and design are in
the doc index (see `CLAUDE.md`), not here.

## Branches

Features are written on `1.21` first and ported here. Its `context.md` holds the shared to-do
list and open questions; read it too. The 1.21.1 worktree sits next to this one (`..\GTMQoL`); the user works on two
computers, so paths differ (`C:\Users\yiran.wang\IdeaProjects\` or `E:\code\Minecraft\`): check
`git worktree list`, or `git show 1.21:context.md`.

- This branch: `1.20`. Minecraft 1.20.1, Forge 47, Java 17, ModDevGradle legacyForge.
  GTCEu v8 snapshot pinned in `gradle.properties`. Java only.
- Not on this branch: MI gregification (no Forge 1.20.1 build of MI); late regeneration for KubeJS machines.
  Code differences: `build.branch-differences`.
- GTCEu bump (2026-12-20, released in 3.10.0): build 374 / MUI build 31, with GTCEu's lang refactor
  (machine names are `machine.gtmqol.*`, GTCEu's own keys renamed) and EMI, not JEI, in dev: players need JEI
  15.74.0.234 or newer with the new ModularUI, say so in the release notes. Only runData and the client's main menu
  were run; nothing was clicked in game (`status.untested` gtceu-374-*, server-upload-toast). Details: 1.21's
  context.md and `skill.gtceu-upgrade`.

## In progress

- In-game tests (2026-12-22, after 3.11.2): `src/gametest`, 15 tests pass; see `build.game-tests`.
- 3.11.3 (released 2026-12-22): the Pattern Crafter lost a tool's last use(s) for nothing; `crafter.pattern`.
- 3.11.2 (released 2026-12-22): with JEI installed 1.20 crashed on start, then on joining a world (3.10.0 to 3.11.1; two of
  GTCEu's mixins, #5791). Worked around, see `gtceufix.overview`. JEI checked in game 2026-12-22 on 15.74.0.234:
  recipe pages and lookups, chemicals, ghost ingredients, potion fluids, AE2 encoding, Pattern Crafter transfer.

- 3.11.1 (released 2026-12-22; bugs found by running 3.11.0 in game): with Mekanism installed no world could load (its chemical
  ingredient is an interface, `GenericStackLikeRecipeCapability.Serializer.contentClass`); multiblocks in unloaded
  chunks kept the server busy (`MetaMachineMixin`); GT recipes missing in EMI (`RecipeCapabilityMixin`), see
  `gtceufix.overview`. Checked in game after the fixes. What else was checked: 1.21's `context.md`.

## To do

- Untested changes to remind the user of (first client run, in-game checks): `status.untested`, each item linked to
  its `Untested:` comment in the code.
- FE output hatch (`wireless.fe`): no multiblock uses its ability yet, the user has later machines in mind.

## Known bugs, not fixed

- Client resource reload breaks GTCEu bronze/steel themed UIs (seen on 1.21.1; this branch's ModularUI
  `3.3.1-20261026` has the same `ThemeManager` code as `-20261013`, so most likely here too). Details and the possible fix are in
  1.21.1's `context.md` (ModularUI `3.3.1-20261022` not checked).
- Upstream: steam (BRONZE theme) panel title and GT logo squeezed, GTCEu's own steam machines too.
