package com.yiran.minecraft.gtmqol.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.yiran.minecraft.gtmqol.GTMQoL;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.Nullable;

/**
 * A formed Large Chemical Reactor (perfect overclock, subtick parallels, batch mode) with full energy, to run recipes
 * built in the test. They are handed to the machine directly, so no recipe type has to be made for them.
 */
record TestReactor(GameTestHelper helper, WorkableElectricMultiblockMachine controller, ItemBusPartMachine input,
                   FluidHatchPartMachine output, EnergyHatchPartMachine energy) {

    static final BlockPos DEVICE = new BlockPos(2, 3, 1);

    /** @param device a part in place of one casing, or null */
    static TestReactor build(GameTestHelper helper, int tier, @Nullable Block device) {
        for (BlockPos pos : BlockPos.betweenClosed(1, 1, 1, 3, 3, 3)) {
            helper.setBlock(pos, GTBlocks.CASING_PTFE_INERT.get());
        }
        helper.setBlock(new BlockPos(2, 2, 2), GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get());
        helper.setBlock(new BlockPos(2, 2, 3), GTBlocks.COIL_CUPRONICKEL.get());
        BlockPos input = new BlockPos(1, 1, 1);
        BlockPos output = new BlockPos(3, 1, 1);
        BlockPos energy = new BlockPos(1, 3, 1);
        BlockPos controller = new BlockPos(2, 2, 1);
        place(helper, input, GTMachines.ITEM_IMPORT_BUS[GTValues.LV].getBlock());
        place(helper, output, GTMachines.FLUID_EXPORT_HATCH[GTValues.MAX].getBlock());
        place(helper, energy, GTMachines.ENERGY_INPUT_HATCH[tier].getBlock());
        place(helper, new BlockPos(3, 3, 1), GTMachines.AUTO_MAINTENANCE_HATCH.getBlock());
        if (device != null) place(helper, DEVICE, device);
        place(helper, controller, GTMultiMachines.LARGE_CHEMICAL_REACTOR.getBlock());

        var reactor = new TestReactor(helper, machine(helper, controller), machine(helper, input),
                machine(helper, output), machine(helper, energy));
        reactor.controller.checkAndFormStructure();
        helper.assertTrue(reactor.controller.isFormed(), "the reactor doesn't form");
        reactor.charge();
        return reactor;
    }

    private static void place(GameTestHelper helper, BlockPos pos, Block block) {
        helper.setBlock(pos, block);
        MetaMachine machine = machine(helper, pos);
        machine.setFrontFacing(Direction.NORTH);
    }

    @SuppressWarnings("unchecked")
    static <T extends MetaMachine> T machine(GameTestHelper helper, BlockPos pos) {
        return (T) MetaMachine.getMachine(helper.getLevel(), helper.absolutePos(pos));
    }

    static GTRecipeBuilder recipe(String id) {
        return GTRecipeTypes.LARGE_CHEMICAL_RECIPES.recipeBuilder(GTMQoL.id("gametest/" + id));
    }

    void charge() {
        energy.energyContainer.setEnergyStored(energy.energyContainer.getEnergyCapacity());
    }

    /** Starts the recipe as if the search had found it, and returns it as it runs. */
    GTRecipe start(GTRecipe recipe) {
        var logic = controller.getRecipeLogic();
        boolean started = logic.checkMatchedRecipeAvailable(recipe);
        var reason = logic.getBestFailureReason();
        helper.assertTrue(started, "the recipe doesn't start: " + (reason == null ? "" : reason.getString()));
        return logic.getLastRecipe();
    }

    void fill(Item item, int... counts) {
        for (int i = 0; i < counts.length; i++) input.getInventory().setStackInSlot(i, new ItemStack(item, counts[i]));
    }

    long inputCount() {
        long count = 0;
        for (int i = 0; i < input.getInventory().getSlots(); i++) {
            count += input.getInventory().getStackInSlot(i).getCount();
        }
        return count;
    }

    int outputAmount() {
        return output.tank.getFluidInTank(0).getAmount();
    }
}
