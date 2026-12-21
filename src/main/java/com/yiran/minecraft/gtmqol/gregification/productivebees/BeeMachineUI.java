package com.yiran.minecraft.gtmqol.gregification.productivebees;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeTypeUILayout;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;
import com.gregtechceu.gtceu.api.recipe.gui.ProgressBarTextureSet;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.ColorType;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.UITexture;
import brachy.modularui.drawable.progress.ProgressDrawable;
import brachy.modularui.integration.recipeviewer.RecipeViewerSlotWidget;
import brachy.modularui.integration.recipeviewer.entry.fluid.FluidStackList;
import brachy.modularui.integration.recipeviewer.entry.item.ItemStackList;
import brachy.modularui.value.sync.FluidSlotSyncHandler;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.slot.FluidSlot;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.ModularSlot;
import brachy.modularui.widgets.slot.SlotGroup;
import com.yiran.minecraft.gtmqol.GTMQoL;

import java.util.Locale;
import java.util.function.BiConsumer;

import static com.gregtechceu.gtceu.api.recipe.gui.RecipeUIModifier.textLine;

/**
 * The windows and recipe viewer pages of the bee machines, arranged after Productive Bees' own screens: every slot
 * shows what goes into it, and each machine has its own progress bar. One {@link Arrangement} per machine makes both
 * the window and the page. Slot numbers are the order the machine's logic puts things into its recipes.
 */
// Untested: windows and recipe viewer pages of the five PB machines: slots in place, icons, tooltips on empty slots,
// progress bars filling, shift-click
final class BeeMachineUI {

    static final String BEEHIVE_INFO = "gtmqol.recipe.pb_beehive.info";

    static final int BEEHIVE_UPGRADES = 4;

    private static final int GAP = 4;

    private static final UITexture PLUS = texture("overlay/pb/plus");

    /** The genes in the order {@link GeneExtractorLogic} gives them, after the cage. */
    private static final Icon[] GENES = { Icon.TYPE, Icon.COMB_PRODUCTIVITY, Icon.ENDURANCE, Icon.TEMPER,
            Icon.BEHAVIOR, Icon.WEATHER };

    private BeeMachineUI() {}

    /** What a slot is for: its picture, and its tooltip while it is empty. */
    enum Icon {

        BEE("bee", "Caged bee"),
        CAGE("cage", "Empty cage"),
        FOOD("food", "Breeding item"),
        FLOWER("flower", "Flower"),
        FLOWER_FLUID("treat", "Flower fluid"),
        UPGRADE("upgrade", "Upgrade"),
        EGG("egg", "Egg or caged baby bee"),
        TREAT("treat", "Honey treat"),
        COMB("comb", "Comb or comb block"),
        TYPE("type", "Type gene"),
        COMB_PRODUCTIVITY("comb", "Productivity gene"),
        ENDURANCE("endurance", "Endurance gene"),
        TEMPER("temper", "Temper gene"),
        BEHAVIOR("behavior", "Behavior gene"),
        WEATHER("weather", "Weather tolerance gene");

        private final UITexture texture;
        private final String key = "gtmqol.gui.pb_slot." + name().toLowerCase(Locale.ROOT);
        private final String english;

        Icon(String texture, String english) {
            this.texture = texture("overlay/pb/" + texture);
            this.english = english;
        }
    }

    static void addLanguage(BiConsumer<String, String> lang) {
        lang.accept(BEEHIVE_INFO, "Works like Productive Bees' Advanced Beehive");
        for (Icon icon : Icon.values()) lang.accept(icon.key, icon.english);
    }

    // The machines

    /** Two parents side by side, each with its breeding item below, then the cage for the offspring. */
    static GTRecipeTypeUILayout.Builder breeder(GTRecipeTypeUILayout.Builder builder) {
        return layout(builder, progress("hearts", ProgressDrawable.Direction.RIGHT), (slots, inputs, outputs) -> {
            inputs.child(column().childPadding(2)
                    .child(row().childPadding(2)
                            .child(column().child(slots.input(0, Icon.BEE)).child(slots.input(3, Icon.FOOD)))
                            .child(PLUS.asWidget().size(8))
                            .child(column().child(slots.input(1, Icon.BEE)).child(slots.input(4, Icon.FOOD))))
                    .child(slots.input(2, Icon.CAGE)));
            outputs.child(grid(slots, 0, 4, 4, (Icon[]) null));
        });
    }

    /** The bee over what it flies to, with the upgrades beside it. */
    static GTRecipeTypeUILayout.Builder beehive(GTRecipeTypeUILayout.Builder builder) {
        return layout(builder, progress("honeycomb", ProgressDrawable.Direction.RIGHT), (slots, inputs, outputs) -> {
            Flow bee = column().childPadding(GAP)
                    .child(slots.input(0, Icon.BEE))
                    .child(row().child(slots.input(1, Icon.FLOWER)).child(slots.fluid(IO.IN, Icon.FLOWER_FLUID)));
            Flow inputRow = row().childPadding(GAP);
            // the recipe viewer's recipes have no upgrades
            if (slots.isMachine()) {
                Flow upgrades = column();
                for (int i = 0; i < BEEHIVE_UPGRADES; i++) upgrades.child(slots.input(2 + i, Icon.UPGRADE));
                inputRow.child(upgrades);
            }
            inputs.child(inputRow.child(bee));
            outputs.child(grid(slots, 0, 3, 2, (Icon[]) null));
        }).addRecipeUIModifier(textLine(Text.lang(BEEHIVE_INFO)));
    }

    /** The bee over the cage it leaves behind, and a slot for each gene. */
    static GTRecipeTypeUILayout.Builder geneExtractor(GTRecipeTypeUILayout.Builder builder) {
        return layout(builder, progress("dna", ProgressDrawable.Direction.RIGHT), (slots, inputs, outputs) -> {
            inputs.child(column().childPadding(GAP)
                    .child(slots.input(0, Icon.BEE))
                    .child(slots.output(0, Icon.CAGE)));
            outputs.child(grid(slots, 1, 3, 2, GENES));
        });
    }

    static GTRecipeTypeUILayout.Builder incubator(GTRecipeTypeUILayout.Builder builder) {
        return layout(builder, progress("egg", ProgressDrawable.Direction.UP), (slots, inputs, outputs) -> {
            inputs.child(row().child(slots.input(1, Icon.TREAT)).child(slots.input(0, Icon.EGG)));
            outputs.child(slots.output(0, null));
        });
    }

    static GTRecipeTypeUILayout.Builder centrifuge(GTRecipeTypeUILayout.Builder builder) {
        return layout(builder, progress("honey", ProgressDrawable.Direction.RIGHT), (slots, inputs, outputs) -> {
            inputs.child(slots.input(0, Icon.COMB));
            outputs.child(row().childPadding(GAP)
                    .child(grid(slots, 0, 2, 2, (Icon[]) null))
                    .child(slots.fluid(IO.OUT, null)));
        });
    }

    // Shared

    @FunctionalInterface
    private interface Arrangement {

        void arrange(Slots slots, Flow inputs, Flow outputs);
    }

    /** Makes the slots of a machine's window or of a recipe viewer page. */
    private interface Slots {

        IWidget item(IO io, int index, Icon icon);

        /** The machine's one tank on that side. */
        IWidget fluid(IO io, Icon icon);

        boolean isMachine();

        default IWidget input(int index, Icon icon) {
            return item(IO.IN, index, icon);
        }

        default IWidget output(int index, Icon icon) {
            return item(IO.OUT, index, icon);
        }
    }

    /**
     * GTCEu asks for the slots of each capability and side on their own; the arrangement places all of them when it asks
     * for the item inputs, which every bee machine has.
     */
    private static GTRecipeTypeUILayout.Builder layout(GTRecipeTypeUILayout.Builder builder,
                                                       ProgressBarTextureSet progressBar, Arrangement arrangement) {
        return builder.setProgressBar(progressBar)
                .setMachineCapabilityLayoutBuilder(ItemRecipeCapability.CAP, (machine, layout, widget, io) -> {
                    if (io == IO.IN) {
                        arrangement.arrange(new MachineSlots(machine), widget.inputColumn, widget.outputColumn);
                    }
                })
                .setMachineCapabilityLayoutBuilder(FluidRecipeCapability.CAP, (machine, layout, widget, io) -> {})
                .setRecipeViewerLayoutCapabilityLayoutBuilder(ItemRecipeCapability.CAP, (layout, widget, io) -> {
                    if (io == IO.IN) {
                        arrangement.arrange(new ViewerSlots(), widget.inputColumn, widget.outputColumn);
                    }
                })
                .setRecipeViewerLayoutCapabilityLayoutBuilder(FluidRecipeCapability.CAP, (layout, widget, io) -> {});
    }

    private static Flow row() {
        return Flow.row().coverChildren();
    }

    private static Flow column() {
        return Flow.col().coverChildren();
    }

    /** Output slots from {@code first} on; {@code icons} is one for all, one each, or null. */
    private static Flow grid(Slots slots, int first, int width, int height, Icon... icons) {
        Flow grid = column();
        for (int y = 0; y < height; y++) {
            Flow row = row();
            for (int x = 0; x < width; x++) {
                int i = y * width + x;
                Icon icon = icons == null ? null : icons[icons.length == 1 ? 0 : i];
                row.child(slots.output(first + i, icon));
            }
            grid.child(row);
        }
        return grid;
    }

    private static UITexture texture(String path) {
        return UITexture.fullImage(GTMQoL.id("textures/gui/" + path + ".png"), ColorType.DEFAULT);
    }

    /** The empty bar over the full one, 20 x 20 each. */
    private static ProgressBarTextureSet progress(String name, ProgressDrawable.Direction direction) {
        return new ProgressBarTextureSet(20, direction, UITexture.builder()
                .location(GTMQoL.id("textures/gui/progress_bar/pb/progress_bar_" + name + ".png"))
                .imageSize(20, 40)
                .build());
    }

    private static final class MachineSlots implements Slots {

        private final MetaMachine machine;
        private final SlotGroup inputs = new SlotGroup("item_in", 2);
        private final SlotGroup outputs = new SlotGroup("item_out", 3);

        private MachineSlots(MetaMachine machine) {
            this.machine = machine;
        }

        @Override
        public IWidget item(IO io, int index, Icon icon) {
            var handler = ItemRecipeCapability.CAP.getCapabilityHandlers(machine, io).get(0);
            var slot = new ItemSlot().slot(new ModularSlot(handler.storage, index)
                    .slotGroup(io == IO.IN ? inputs : outputs)
                    .accessibility(io == IO.IN, true));
            if (icon == null) return slot;
            return slot.backgroundOverlay(icon.texture)
                    .tooltip(tooltip -> tooltip.addLine(Component.translatable(icon.key)));
        }

        @Override
        public IWidget fluid(IO io, Icon icon) {
            var tank = FluidRecipeCapability.CAP.getCapabilityHandlers(machine, io).get(0);
            var slot = new FluidSlot().syncHandler(new FluidSlotSyncHandler(tank.getStorages()[0])
                    .canFillSlot(io == IO.IN)
                    .canDrainSlot(true)
                    .controlsAmount(true));
            return icon == null ? slot : slot.backgroundOverlay(icon.texture);
        }

        @Override
        public boolean isMachine() {
            return true;
        }
    }

    private static final class ViewerSlots implements Slots {

        @Override
        public IWidget item(IO io, int index, Icon icon) {
            return RecipeViewerSlotWidget.create(ItemStack.class).value(ItemStackList.of(ItemStack.EMPTY))
                    .background(GuiTextures.SLOT_ITEM, icon == null ? IDrawable.EMPTY : icon.texture)
                    .name(GTRecipeViewerWidget.capabilityWidgetName(ItemRecipeCapability.CAP, io, index));
        }

        @Override
        public IWidget fluid(IO io, Icon icon) {
            return RecipeViewerSlotWidget.create(FluidStack.class).value(FluidStackList.of(FluidStack.EMPTY))
                    .background(GuiTextures.SLOT_FLUID, icon == null ? IDrawable.EMPTY : icon.texture)
                    .name(GTRecipeViewerWidget.capabilityWidgetName(FluidRecipeCapability.CAP, io, 0));
        }

        @Override
        public boolean isMachine() {
            return false;
        }
    }
}
