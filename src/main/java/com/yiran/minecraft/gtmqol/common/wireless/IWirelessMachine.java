package com.yiran.minecraft.gtmqol.common.wireless;

import com.gregtechceu.gtceu.api.machine.feature.IDataStickInteractable;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** A machine on a wireless network. A data stick copies its binding (Shift-right-click) and pastes it. */
// Untested: energy hatches and accessors get the default amperage when placed
public interface IWirelessMachine extends IDataStickInteractable {

    WirelessBindingTrait getBinding();

    /** Server only: {@code player} placed it. */
    default void onPlacedBy(Player player) {
        getBinding().bind(player.getUUID(), false);
    }

    @Override
    default InteractionResult onDataStickUse(Player player, ItemStack dataStick) {
        return getBinding().onDataStickUse(player, dataStick);
    }

    @Override
    default InteractionResult onDataStickShiftUse(Player player, ItemStack dataStick) {
        return getBinding().onDataStickShiftUse(player, dataStick);
    }
}
