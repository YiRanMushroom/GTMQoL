+++
title = "In-game tests (GameTest) in src/gametest: how to run and write them, what TestReactor gives"
keys = [ "both branches", "gametest", "runGameTestServer", "TestReactor" ]
updated = "2026-12-22 09:20:00"
checked = "2026-12-22"

[[items]]
name = "package"
value = "The tests and their helper"
path = "src/gametest/java/com/yiran/minecraft/gtmqol/gametest"

[[items]]
name = "reactor"
value = "A formed Large Chemical Reactor for recipes built in a test"
path = "src/gametest/java/com/yiran/minecraft/gtmqol/gametest/TestReactor.java"
+++
`bash .agent-toolkit/gradle.sh <21|20> runGameTestServer`: a server without a window runs every test and exits, exit code = failed tests (about 2 min on 1.21, 4 on 1.20, nearly all of it loading; both may run at once). No EULA, own folder `run/gametest`; results in its `logs/latest.log` (`LogTestReporter`, `GAME TESTS COMPLETE`). For logic that needs the game but no screen; plain JUnit (`src/test`) stays for classes without game classes.

Written as upstream's (`src/test/.../OverclockLogicTest`), but not in `src/test`, as that is JUnit here. The source set is part of the mod in dev runs and not in the jar. Structures are placed in code on the empty 5x5x5 template, not saved as nbt.
- `TestReactor.build(helper, tier, device)`: the machine; `start(recipe)` hands a recipe over as if the search had found it, so no recipe type is registered.
- An item bus gives at most 64 per slot at once: use fluids (`setFluidInTank` takes any amount) for huge runs. Output hatches stop growing at UHV (4,096,000 mB), and their room limits parallels, also for chanced outputs, unless voiding is on.
- Prove a new test: undo the fix, it has to fail (done for the four bug fixes here).
- `TestSingleBlock.place(helper, block, test)`: a single block machine; `test` runs 2 ticks later, as a new block entity has no recipe capabilities before it is loaded. `start(crafts)` takes the recipe the machine finds; overclocking may add parallels, so compare with `getTotalRuns()`, and take an input out if a second run would disturb the count.
