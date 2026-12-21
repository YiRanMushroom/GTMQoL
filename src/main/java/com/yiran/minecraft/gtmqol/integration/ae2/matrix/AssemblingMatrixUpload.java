package com.yiran.minecraft.gtmqol.integration.ae2.matrix;

import net.minecraft.world.item.ItemStack;

import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import com.yiran.minecraft.gtmqol.common.crafter.PatternCrafter;

import java.util.ArrayList;
import java.util.List;

/**
 * Takes patterns right out of an encoding terminal, into the assembling matrices on its network that have it switched
 * on, when the player Shift-clicks the encode button.
 */
public final class AssemblingMatrixUpload {

    public enum Outcome {
        /** Not a pattern the matrix runs: nothing to say. */
        NOT_OURS,
        TAKEN,
        /** A matrix has this very pattern; the copy stays in the terminal. */
        ALREADY_THERE,
        /** No matrix with auto upload on, or all full; it stays in the terminal. */
        NO_ROOM
    }

    private AssemblingMatrixUpload() {}

    public static Outcome upload(IGrid grid, ItemStack pattern) {
        if (AssemblingMatrix.CONTROLLER == null || !PatternCrafter.isPattern(pattern)) return Outcome.NOT_OURS;
        List<InternalInventory> inventories = new ArrayList<>();
        for (AssemblingMatrixInterfaceMachine machine : grid.getMachines(AssemblingMatrixInterfaceMachine.class)) {
            InternalInventory inventory = machine.uploadInventory();
            if (inventory != null) inventories.add(inventory);
        }
        for (InternalInventory inventory : inventories) {
            for (ItemStack stack : inventory) {
                if (ItemStack.isSameItemSameComponents(stack, pattern)) return Outcome.ALREADY_THERE;
            }
        }
        for (InternalInventory inventory : inventories) {
            if (inventory.addItems(pattern.copy()).isEmpty()) return Outcome.TAKEN;
        }
        return Outcome.NO_ROOM;
    }
}
