package com.yiran.minecraft.gtmqol.common.ui;

import com.gregtechceu.gtceu.common.mui.widgets.PopupPanel;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import brachy.modularui.api.IPanelHandler;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.MouseData;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import com.mojang.blaze3d.platform.InputConstants;
import com.yiran.minecraft.gtmqol.GTMQoLAddon;

/** Shared look of our popups (open/close them with {@code IPanelHandler.togglePanel}). */
public final class PopupWidgets {

    private static final String RANGE_KEY = "gtmqol.gui.counter.range";
    private static final String STEP_KEY = "gtmqol.gui.counter.step";

    private PopupWidgets() {}

    public static void addLang() {
        var lang = GTMQoLAddon.registrate();
        lang.addRawLang(RANGE_KEY, "1 to %s");
        lang.addRawLang(STEP_KEY, "Shift: ±%s, Ctrl: ×2 / ÷2");
    }

    /** GTCEu's popup (background, close button top right), movable, the main UI stays usable. */
    public static PopupPanel popup(String name, int width, int height) {
        return PopupPanel.createPopupPanel(name, width, height)
                .disablePanelsBelow(false)
                .draggable(true)
                .closeOnOutOfBoundsClick(true);
    }

    /** A text button that opens and closes {@code panel}. */
    public static ButtonWidget<?> openButton(IPanelHandler panel, int width, String langKey) {
        return toggles(panel, new ButtonWidget<>())
                .size(width, 18)
                .overlay(Text.lang(langKey));
    }

    /** An icon button that opens and closes {@code panel}; the lang keys are its tooltip's lines. */
    public static ButtonWidget<?> openButton(IPanelHandler panel, IDrawable icon, String... tooltipKeys) {
        return toggles(panel, new ButtonWidget<>())
                .size(18)
                .overlay(icon.asIcon().size(16))
                .tooltipBuilder(tooltip -> {
                    for (String key : tooltipKeys) tooltip.addLine(Text.lang(key));
                });
    }

    private static ButtonWidget<?> toggles(IPanelHandler panel, ButtonWidget<?> button) {
        return button.onMousePressed((context, mouseButton) -> {
            if (mouseButton != InputConstants.MOUSE_BUTTON_LEFT) return false;
            panel.togglePanel();
            return true;
        });
    }

    /**
     * The label, and {@code [-] number [+]} below it. The number can be typed, 1 to {@code max}; Shift steps by
     * {@code shiftStep}, Ctrl doubles or halves.
     */
    public static Flow counter(IntSyncValue value, int max, int shiftStep, String langKey) {
        return Flow.column()
                .coverChildrenHeight()
                .childPadding(2)
                .child(Text.lang(langKey).asWidget())
                .child(Flow.row()
                        .height(18)
                        .childPadding(4)
                        .child(stepButton(value, max, shiftStep, false))
                        .child(new TextFieldWidget()
                                .expanded()
                                .height(18)
                                .setTextAlignment(Alignment.CENTER)
                                .setNumbers(1, max)
                                .setDefaultNumber(1)
                                .value(value)
                                .tooltip(tooltip -> tooltip.addLine(Component.translatable(RANGE_KEY, max))))
                        .child(stepButton(value, max, shiftStep, true)));
    }

    private static ButtonWidget<?> stepButton(IntSyncValue value, int max, int shiftStep, boolean up) {
        return new ButtonWidget<>()
                .size(18)
                .overlay(Text.str(up ? "+" : "-"))
                .tooltip(tooltip -> tooltip.addLine(Component.translatable(STEP_KEY, shiftStep)))
                .onMousePressed((context, button) -> {
                    MouseData mouse = MouseData.create(button);
                    int current = value.getIntValue();
                    int next;
                    if (mouse.ctrl()) {
                        next = up ? current * 2 : current / 2;
                    } else {
                        int step = mouse.shift() ? shiftStep : 1;
                        next = current + (up ? step : -step);
                    }
                    next = Mth.clamp(next, 1, max);
                    value.setIntValue(next, true, true);
                    return true;
                });
    }
}
