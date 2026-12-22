package com.yiran.minecraft.gtmqol.gametest;

import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.recipe.OverclockingLogic;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.yiran.minecraft.gtmqol.GTMQoL;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** The overclocking overhaul: 4x speed per overclock, at 2x EU/t (perfect) or 4x. */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTMQoL.MOD_ID)
public class OverclockTest {

    /** Recipes of 128-255 ticks one tier up (512-1023 two tiers up) ran without any overclock. */
    @GameTest(template = "empty_5x5")
    public static void perfectOverclockOfLongRecipes(GameTestHelper helper) {
        perfect(helper, GTValues.MV, 200, 50, 2);
        perfect(helper, GTValues.HV, 800, 50, 4);
        helper.succeed();
    }

    private static void perfect(GameTestHelper helper, int tier, int duration, int expected, int eutFactor) {
        var reactor = TestReactor.build(helper, tier, null);
        reactor.fill(Items.COBBLESTONE, 64);
        var running = reactor.controller().fullModifyRecipe(TestReactor.recipe("perfect_oc")
                .inputItems(new ItemStack(Items.COBBLESTONE))
                .outputFluids(new FluidStack(Fluids.WATER, 1))
                .EUt(GTValues.VA[GTValues.LV]).duration(duration).buildRawRecipe());
        helper.assertTrue(running != null && running.duration == expected,
                duration + " ticks at tier " + tier + " became " + (running == null ? "nothing" : running.duration));
        long eut = RecipeHelper.getRealEUt(running).getTotalEU();
        helper.assertTrue(eut == (long) GTValues.VA[GTValues.LV] * eutFactor, "EU/t " + eut);
    }

    /** One 8x overclock per 900K the coils are above the recipe, the others 4x, all at 4x EU/t. */
    @GameTest(template = "empty_5x5")
    public static void coilOverclock(GameTestHelper helper) {
        coil(helper, 1024, 2, 899, 64);
        coil(helper, 1024, 2, 900, 32);
        coil(helper, 1024, 2, 1800, 16);
        // no input for parallels: 1 tick all the same
        coil(helper, 20, 3, 0, 1);
        helper.succeed();
    }

    private static void coil(GameTestHelper helper, int duration, int overclocks, int above, int expected) {
        var result = OverclockingLogic.heatingCoilOC(
                new OverclockingLogic.OCParams(GTValues.VA[GTValues.MV], duration, overclocks, 1),
                GTValues.V[GTValues.EV], 1000, 1000 + above);
        long ticks = Math.round(duration * result.durationMultiplier());
        helper.assertTrue(ticks == expected, duration + " ticks, " + above + "K over: " + ticks);
    }

    /** GTCEu takes 2.5% off per overclock at 4x EU/t. */
    @GameTest(template = "empty_5x5")
    public static void researchHalvesTotalComputationPerOverclock(GameTestHelper helper) {
        var recipe = TestReactor.recipe("research").addData("duration_is_total_cwu", true)
                .EUt(1).duration(4000).buildRawRecipe();
        int once = ModifierFunction.builder().addOCs(1).build().apply(recipe).duration;
        int twice = ModifierFunction.builder().addOCs(2).build().apply(recipe).duration;
        helper.assertTrue(once == 2000 && twice == 1000, "4000 CWU became " + once + " and " + twice);
        helper.succeed();
    }
}
