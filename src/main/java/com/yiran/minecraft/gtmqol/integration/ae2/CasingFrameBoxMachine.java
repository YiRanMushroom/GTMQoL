package com.yiran.minecraft.gtmqol.integration.ae2;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.error.PatternStringError;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.StringSyncValue;
import brachy.modularui.widgets.TextWidget;
import it.unimi.dsi.fastutil.ints.IntList;

import java.util.Locale;
import java.util.function.Supplier;

/** Controller of a {@link CasingFrameBox}: checks the box when it forms, and shows its casing on itself and its parts. */
public abstract class CasingFrameBoxMachine extends MultiblockControllerMachine implements IMuiMachine {

    private String size = "";

    protected CasingFrameBoxMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    /** Prefix of this machine's lang keys, ending with a dot. */
    protected abstract String langKey();

    /** The box is centered and of one casing tier; only now is the structure formed. */
    protected abstract void onBoxFormed(PatternState state, IntList bounds, int tier);

    @Override
    public void formStructure(String substructureName) {
        super.formStructure(substructureName);
        if (!isFormed()) return;
        PatternState state = patternStates.get(substructureName);
        var bounds = CasingFrameBox.bounds().apply(getLevel(), getBlockPos().mutable(), getFrontFacing(),
                getUpwardsFacing());
        if (!CasingFrameBox.isCentered(bounds)) {
            state.setError(new PatternStringError(Component.translatable("multiblock.gtceu.pattern_error.cleanroom.not_centered")));
            invalidateStructure();
            return;
        }
        int tier = CasingFrameBox.tier(state);
        if (tier == CasingFrameBox.MIXED) {
            state.setError(new PatternStringError(Component.translatable(langKey() + "error.mixed_casings")));
            invalidateStructure();
            return;
        }
        size = String.format(Locale.ROOT, "%d x %d x %d", bounds.getInt(2) + bounds.getInt(3) + 1,
                bounds.getInt(0) + 1, bounds.getInt(5) + 1);
        setRenderState(getRenderState().setValue(CasingFrameBox.CASING_TIER, tier));
        onBoxFormed(state, bounds, tier);
    }

    /** The casing of the frame, which is what its parts show. */
    public BlockState casingState() {
        return CasingFrameBox.casings().get(getRenderState().getValue(CasingFrameBox.CASING_TIER)).getDefaultState();
    }

    protected void setStatus(RecipeLogic.Status status) {
        var renderState = getRenderState();
        if (renderState.getValue(GTMachineModelProperties.RECIPE_LOGIC_STATUS) != status) {
            setRenderState(renderState.setValue(GTMachineModelProperties.RECIPE_LOGIC_STATUS, status));
        }
    }

    // ---------- UI ----------

    protected static TextWidget<?> line(Supplier<Component> text) {
        return new TextWidget<>(Text.dynamic(text::get));
    }

    /** Casing tier and size of the formed box. */
    protected Supplier<Component> frameText(PanelSyncManager syncManager) {
        var tier = new IntSyncValue(() -> getRenderState().getValue(CasingFrameBox.CASING_TIER));
        var sizeValue = new StringSyncValue(() -> size);
        syncManager.syncValue("tier", tier);
        syncManager.syncValue("size", sizeValue);
        return () -> Component.translatable(langKey() + "frame", GTValues.VNF[tier.getIntValue()],
                sizeValue.getStringValue());
    }
}
