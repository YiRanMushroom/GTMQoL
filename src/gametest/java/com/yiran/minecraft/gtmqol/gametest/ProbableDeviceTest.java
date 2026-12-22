package com.yiran.minecraft.gtmqol.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.yiran.minecraft.gtmqol.GTMQoL;
import com.yiran.minecraft.gtmqol.common.probable.ProbableDevices;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTMQoL.MOD_ID)
public class ProbableDeviceTest {

    /** Once per parallel; it was once per run. */
    @GameTest(template = "empty_5x5", timeoutTicks = 200)
    public static void certaintyGivesChancedOutputsPerParallel(GameTestHelper helper) {
        var reactor = TestReactor.build(helper, GTValues.EV, ProbableDevices.CERTAINTY.getBlock());
        reactor.fill(Items.COBBLESTONE, 64);
        GTRecipe running = reactor.start(TestReactor.recipe("certainty")
                .inputItems(new ItemStack(Items.COBBLESTONE))
                .chancedOutput(new FluidStack(Fluids.WATER, 10), 1)
                .EUt(1).duration(1).build());
        int crafts = running.getTotalRuns();
        helper.assertTrue(crafts == 64, "crafts in the run: " + crafts);
        helper.runAfterDelay(running.duration + 2, () -> {
            helper.assertTrue(reactor.outputAmount() == 640, "64 crafts gave " + reactor.outputAmount() + " mB");
            helper.succeed();
        });
    }

    @GameTest(template = "empty_5x5", timeoutTicks = 200)
    public static void improbabilityNeverTakesChancedInputs(GameTestHelper helper) {
        var reactor = TestReactor.build(helper, GTValues.LV, ProbableDevices.IMPROBABILITY.getBlock());
        reactor.fill(Items.COBBLESTONE, 64);
        GTRecipe running = reactor.start(TestReactor.recipe("improbability")
                .chancedInput(new ItemStack(Items.COBBLESTONE), 9999)
                .outputFluids(new FluidStack(Fluids.WATER, 10))
                .EUt(GTValues.VA[GTValues.LV]).duration(2).build());
        helper.runAfterDelay(running.duration + 2, () -> {
            helper.assertTrue(reactor.outputAmount() > 0, "the recipe didn't finish");
            helper.assertTrue(reactor.inputCount() == 64, reactor.inputCount() + " of 64 items left");
            helper.succeed();
        });
    }
}
