package com.yiran.minecraft.gtmqol.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.feature.IVoidable;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.yiran.minecraft.gtmqol.GTMQoL;
import com.yiran.minecraft.gtmqol.common.overclock.Overclocking;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Runs of about as many crafts as an int holds: subtick parallels at max voltage times batch mode. With fluids, as an
 * item bus gives at most a stack per slot at once; items from an ME network go through the same limit.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTMQoL.MOD_ID)
public class ParallelLimitTest {

    private static final int FULL = Integer.MAX_VALUE;

    /** GTCEu multiplied the parallels as ints: the runs went negative and nothing came out. */
    @GameTest(template = "empty_5x5", timeoutTicks = 200)
    public static void chancedOutputsComeOutAtHugeParallels(GameTestHelper helper) {
        run(helper, "huge_parallels", 1, Overclocking.MAX_PARALLELS);
    }

    /** With 2 per craft a run took at most 2.1 billion mB, whatever its crafts needed. */
    @GameTest(template = "empty_5x5", timeoutTicks = 200)
    public static void inputsAreFullyTakenAtHugeParallels(GameTestHelper helper) {
        run(helper, "huge_inputs", 2, FULL / 2);
    }

    private static void run(GameTestHelper helper, String id, int perCraft, int maxCrafts) {
        var reactor = TestReactor.build(helper, GTValues.MAX,
                GTMachines.FLUID_IMPORT_HATCH_4X[GTValues.EV].getBlock());
        reactor.controller().setBatchEnabled(true);
        // else the room in the output hatch limits the parallels
        reactor.controller().setVoidingMode(IVoidable.VoidingMode.VOID_FLUIDS);
        FluidHatchPartMachine input = TestReactor.machine(helper, TestReactor.DEVICE);
        for (int i = 0; i < 2; i++) input.tank.setFluidInTank(i, new FluidStack(Fluids.LAVA, FULL));
        GTRecipe running = reactor.start(TestReactor.recipe(id)
                .inputFluids(new FluidStack(Fluids.LAVA, perCraft))
                .chancedOutput(new FluidStack(Fluids.WATER, 1), 10)
                .EUt(1).duration(1).build());

        long crafts = running.getTotalRuns();
        helper.assertTrue(crafts > maxCrafts / 2 && crafts <= maxCrafts, "crafts in the run: " + crafts);
        long taken = 2L * FULL;
        for (int i = 0; i < 2; i++) taken -= input.tank.getFluidInTank(i).getAmount();
        helper.assertTrue(taken == crafts * perCraft, crafts + " crafts took " + taken + " mB");
        helper.runAfterDelay(running.duration + 2, () -> {
            long expected = crafts / 1000;
            int out = reactor.outputAmount();
            helper.assertTrue(Math.abs(out - expected) < expected / 20, "0.1% of " + crafts + " crafts gave " + out);
            helper.succeed();
        });
    }
}
