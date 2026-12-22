package com.yiran.minecraft.gtmqol.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.yiran.minecraft.gtmqol.GTMQoL;
import com.yiran.minecraft.gtmqol.common.crafter.CraftingPattern;
import com.yiran.minecraft.gtmqol.common.crafter.ICrafterPattern;
import com.yiran.minecraft.gtmqol.common.crafter.PatternCrafter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTMQoL.MOD_ID)
public class PatternWearTest {

    /** A run of 10 with a hammer that has 3 uses left makes 3, and the hammer is gone. */
    @GameTest(template = "empty_5x5", timeoutTicks = 100)
    public static void runStopsAtLastToolUse(GameTestHelper helper) {
        var level = helper.getLevel();
        ItemStack hammer = ToolHelper.get(GTToolType.HARD_HAMMER, GTMaterials.Iron);
        List<ItemStack> grid = new ArrayList<>(Collections.nCopies(CraftingPattern.SLOTS, ItemStack.EMPTY));
        grid.set(0, hammer);
        grid.set(3, new ItemStack(Items.IRON_INGOT));
        grid.set(6, new ItemStack(Items.IRON_INGOT));
        CraftingPattern encoded = CraftingPattern.encode(CraftingPattern.Mode.CRAFTING, grid, 0, false, true, false,
                level);
        helper.assertTrue(encoded != null, "no crafting recipe for a plate");
        ItemStack item = PatternCrafter.PATTERN.asStack();
        encoded.write(item, level.registryAccess());

        ICrafterPattern pattern = ICrafterPattern.decode(item, level);
        var inputs = pattern.itemInputs();
        int tool = 0;
        while (!inputs.get(tool).changes()) tool++;
        List<ItemStack> worn = new ArrayList<>();
        for (ItemStack now = hammer; !now.isEmpty(); now = pattern.afterCraft(tool, now.copy())) worn.add(now);

        TestSingleBlock.place(helper, PatternCrafter.MACHINES[GTValues.MV].getBlock(), crafter -> {
        crafter.fill(item, worn.get(worn.size() - 3), new ItemStack(Items.IRON_INGOT, 64));
        GTRecipe running = crafter.start(10);
        helper.assertTrue(running.getTotalRuns() == 3, "crafts in the run: " + running.getTotalRuns());
        helper.runAfterDelay(running.duration + 2, () -> {
            helper.assertTrue(crafter.outputCount() == 3, "plates: " + crafter.outputCount());
            helper.assertTrue(crafter.input(1).isEmpty(), "the hammer is still there");
            helper.assertTrue(crafter.input(2).getCount() == 58, "ingots left: " + crafter.input(2).getCount());
            helper.succeed();
        });
        });
    }
}
