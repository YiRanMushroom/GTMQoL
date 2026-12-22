package com.yiran.minecraft.gtmqol.common.ui;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.IPanelHandler;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.StringValue;
import brachy.modularui.value.sync.GenericListSyncHandler;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.ModularSlot;
import brachy.modularui.widgets.slot.SlotGroup;
import brachy.modularui.widgets.textfield.TextFieldWidget;

import java.util.List;
import java.util.function.Supplier;

import static com.yiran.minecraft.gtmqol.common.ui.PopupWidgets.popup;

/**
 * A window beside the machine's with everything its many inventories hold, as one {@link ItemGridWidget}: search it,
 * take items out, and put them in through one slot. Its lang keys are {@code <key>.search}, {@code .put}, {@code .take}
 * and {@code .empty}.
 */
// Untested: Shift-click takes an item to the inventory; nothing goes in or out while a data center job runs
public final class ItemGridWindow {

    /** Half a machine panel and a gap: the window stays clear of the player's inventory. */
    private static final int OFFSET = 92;

    /** The machine behind the window. Everything but {@link #accepts} is server only. */
    public interface Source {

        List<ItemGridEntry> gridEntries();

        /** Whether an item of this kind may go in. */
        boolean accepts(ItemStack stack);

        boolean hasRoom();

        /** Stores what it can and returns the rest. */
        ItemStack insert(ItemStack stack);

        /** Takes out what the entry at {@code inventory} and {@code slot} stands for; empty when it is gone. */
        ItemStack extract(int inventory, int slot);
    }

    private ItemGridWindow() {}

    /** @param slotOverlay drawn in the slot that takes items */
    public static IPanelHandler create(PanelSyncManager syncManager, Player player, Source source, String id,
                                       String key, Supplier<Component> title, IDrawable slotOverlay) {
        syncManager.registerSyncedAction("take", false, true,
                buf -> take(source, buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), player));
        syncManager.registerSyncedAction("put", false, true, buf -> putCarried(source, player));
        return syncManager.syncedPanel(id, false,
                (manager, handler) -> panel(syncManager, manager, source, id, key, title, slotOverlay));
    }

    private static void take(Source source, int inventory, int slot, boolean toInventory, Player player) {
        ItemStack taken = source.extract(inventory, slot);
        if (taken.isEmpty()) return;
        if (toInventory || !player.containerMenu.getCarried().isEmpty()) {
            player.getInventory().placeItemBackInInventory(taken);
        } else {
            player.containerMenu.setCarried(taken);
        }
    }

    private static void putCarried(Source source, Player player) {
        ItemStack carried = player.containerMenu.getCarried();
        if (source.accepts(carried)) player.containerMenu.setCarried(source.insert(carried));
    }

    private static ModularPanel<?> panel(PanelSyncManager main, PanelSyncManager manager, Source source, String id,
                                         String key, Supplier<Component> title, IDrawable slotOverlay) {
        var list = new GenericListSyncHandler.Builder<RegistryFriendlyByteBuf, ItemGridEntry>()
                .getter(() -> main.isClient() ? List.of() : source.gridEntries())
                .serializer(ItemGridEntry.STREAM_CODEC)
                .deserializer(ItemGridEntry.STREAM_CODEC)
                // entries are never changed, so the cache can hold them as they are
                .immutableCopy()
                .build();
        manager.syncValue("entries", list);
        String slotGroup = id + "_input";
        manager.registerSlotGroup(new SlotGroup(slotGroup, 1).setAllowSorting(false));
        var search = new StringValue("");
        int gridWidth = ItemGridWidget.COLUMNS * ItemGridWidget.CELL;
        var grid = new ItemGridWidget(list::getValue, search::getStringValue,
                (entry, toInventory) -> main.callSyncedAction("take", buf -> {
                    buf.writeVarInt(entry.inventory());
                    buf.writeVarInt(entry.slot());
                    buf.writeBoolean(toInventory);
                }),
                () -> main.callSyncedAction("put", buf -> {}), key + ".empty", key + ".take");
        // not deleteCachedPanel: MUI refuses that with an item slot in the panel
        return popup(id, gridWidth + 24, ItemGridWidget.VISIBLE_ROWS * ItemGridWidget.CELL + 52)
                // beside the machine panel and open while the inventory is in use, items come from there
                .closeOnOutOfBoundsClick(false)
                .leftRel(0.5f, OFFSET, 0f)
                .child(Flow.column()
                        .padding(6)
                        .childPadding(4)
                        .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                        .child(new TextWidget<>(Text.dynamic(title::get)))
                        .child(Flow.row()
                                .size(gridWidth, 18)
                                .childPadding(4)
                                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                                .child(new TextFieldWidget()
                                        .size(gridWidth - 22, 14)
                                        .autoUpdateOnChange(true)
                                        .hintText(Component.translatable(key + ".search"))
                                        .value(search))
                                .child(new ItemSlot()
                                        .slot(new ModularSlot(new DepositHandler(main::isClient,
                                                // the client doesn't know the inventories: the server has the last word
                                                stack -> source.accepts(stack) &&
                                                        (main.isClient() || source.hasRoom()),
                                                source::insert), 0).slotGroup(slotGroup))
                                        .backgroundOverlay(slotOverlay)
                                        .tooltipBuilder(tooltip -> tooltip.addLine(Text.lang(key + ".put")))))
                        .child(new ListWidget<>()
                                .size(gridWidth + 8, ItemGridWidget.VISIBLE_ROWS * ItemGridWidget.CELL)
                                .child(grid)));
    }
}
