package com.yiran.minecraft.gtmqol.gametest;

import com.gregtechceu.gtceu.api.machine.WorkableTieredMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

/** A charged single block machine, to hand it recipes of its own type at any number of parallels. */
record TestSingleBlock(GameTestHelper helper, WorkableTieredMachine machine) {

    /** Places the machine and calls {@code test} once it is loaded, which a new block entity is a tick later. */
    static void place(GameTestHelper helper, Block block, Consumer<TestSingleBlock> test) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, block);
        helper.runAfterDelay(2, () -> {
            var machine = new TestSingleBlock(helper, TestReactor.machine(helper, pos));
            machine.charge();
            test.accept(machine);
        });
    }

    void charge() {
        machine.energyContainer.setEnergyStored(machine.energyContainer.getEnergyCapacity());
    }

    void fill(ItemStack... stacks) {
        for (int i = 0; i < stacks.length; i++) machine.importItems.storage.setStackInSlot(i, stacks[i]);
    }

    ItemStack input(int slot) {
        return machine.importItems.storage.getStackInSlot(slot);
    }

    int outputCount() {
        int count = 0;
        for (int i = 0; i < machine.exportItems.storage.getSlots(); i++) {
            count += machine.exportItems.storage.getStackInSlot(i).getCount();
        }
        return count;
    }

    /** Starts what the machine finds for its inputs, as a short run of {@code crafts}; returns it as it runs. */
    GTRecipe start(int crafts) {
        var logic = machine.getRecipeLogic();
        GTRecipe found = null;
        for (var recipes = logic.searchRecipe(); found == null && recipes.hasNext();) found = recipes.next();
        helper.assertTrue(found != null, "no recipe found");
        ContentModifier times = ContentModifier.multiplier(crafts);
        GTRecipe recipe = ModifierFunction.builder().inputModifier(times).outputModifier(times)
                .subtickParallels(crafts).build().apply(found);
        recipe.duration = 10;
        boolean started = logic.checkMatchedRecipeAvailable(recipe);
        var reason = logic.getBestFailureReason();
        helper.assertTrue(started, "the recipe doesn't start: " + (reason == null ? "" : reason.getString()));
        return logic.getLastRecipe();
    }
}
