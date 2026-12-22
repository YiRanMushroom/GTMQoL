package com.yiran.minecraft.gtmqol.gametest;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;
import com.yiran.minecraft.gtmqol.GTMQoL;
import dev.shadowsoffire.hostilenetworks.Hostile;
import dev.shadowsoffire.hostilenetworks.data.DataModel;
import dev.shadowsoffire.hostilenetworks.data.DataModelRegistry;
import dev.shadowsoffire.hostilenetworks.data.ModelTierRegistry;
import dev.shadowsoffire.hostilenetworks.item.DataModelItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTMQoL.MOD_ID)
public class SimulationTrainingTest {

    /** The first tier HNN simulates, with much to learn before the next. */
    private static ItemStack model() {
        DataModel dataModel = DataModelRegistry.INSTANCE.getValues().iterator().next();
        var tier = ModelTierRegistry.getSortedTiers().stream().filter(t -> t.canSim()).findFirst().orElseThrow();
        ItemStack stack = new ItemStack(Hostile.Items.DATA_MODEL);
        DataModelItem.setStoredModel(stack, dataModel);
        DataModelItem.setData(stack, dataModel.getRequiredData(tier));
        return stack;
    }

    private static void learns(GameTestHelper helper, int crafts, ItemStack second, boolean predictions) {
        TestSingleBlock.place(helper, BuiltInRegistries.BLOCK.get(GTMQoL.id("ev_hnn_simulation_chamber")), chamber -> {
            ItemStack model = model();
            int before = DataModelItem.getData(model);
            chamber.fill(model, second);
            GTRecipe running = chamber.start(crafts);
            // overclocking adds parallels of its own
            int runs = running.getTotalRuns();
            helper.assertTrue(runs >= crafts, "crafts in the run: " + runs);
            // no second run
            chamber.fill(chamber.input(0), ItemStack.EMPTY);
            helper.runAfterDelay(running.duration + 2, () -> {
                int learnt = DataModelItem.getData(chamber.input(0)) - before;
                helper.assertTrue(learnt == runs, runs + " crafts taught " + learnt);
                helper.assertTrue(chamber.outputCount() > 0 == predictions, "outputs: " + chamber.outputCount());
                helper.succeed();
            });
        });
    }

    /** With circuit 1 the model only learns, once per parallel. */
    @GameTest(template = "empty_5x5", timeoutTicks = 100)
    public static void trainingTeachesOncePerParallel(GameTestHelper helper) {
        learns(helper, 4, IntCircuitBehaviour.stack(1), false);
    }

    /** With prediction matrices it learns as much, and makes the drops. */
    @GameTest(template = "empty_5x5", timeoutTicks = 100)
    public static void simulationTeachesOncePerParallel(GameTestHelper helper) {
        learns(helper, 4, new ItemStack(Hostile.Items.PREDICTION_MATRIX, 4), true);
    }
}
