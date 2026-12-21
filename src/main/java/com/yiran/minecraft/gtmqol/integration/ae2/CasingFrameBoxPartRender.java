package com.yiran.minecraft.gtmqol.integration.ae2;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.client.model.machine.IControllerModelRenderer;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.gregtechceu.gtceu.client.util.RenderUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.model.data.ModelData;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Formed parts of a {@link CasingFrameBox} drawn as the casing of its frame. A machine's own part textures are fixed per
 * definition, this frame's tier isn't. Only with AE2 loaded.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CasingFrameBoxPartRender extends DynamicRender<MultiblockControllerMachine, CasingFrameBoxPartRender>
                                      implements IControllerModelRenderer {

    public static final MapCodec<CasingFrameBoxPartRender> CODEC = MapCodec.unit(CasingFrameBoxPartRender::new);
    public static final DynamicRenderType<MultiblockControllerMachine, CasingFrameBoxPartRender> TYPE = new DynamicRenderType<>(CODEC);

    @Override
    public DynamicRenderType<MultiblockControllerMachine, CasingFrameBoxPartRender> getType() {
        return TYPE;
    }

    @Override
    public void render(MultiblockControllerMachine machine, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {}

    @Override
    public boolean shouldRender(MultiblockControllerMachine machine, Vec3 cameraPos) {
        return false;
    }

    @Override
    public boolean isBlockEntityRenderer() {
        return false;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void renderPartModel(List<BakedQuad> quads, MultiblockControllerMachine controller,
                                MultiblockPartMachine part, Direction frontFacing, @Nullable Direction side,
                                RandomSource rand, ModelData modelData, @Nullable RenderType renderType) {
        if (!(controller instanceof CasingFrameBoxMachine box)) return;
        BlockState casing = box.casingState();
        quads.addAll(RenderUtil.getModelForState(casing).getQuads(casing, side, rand, ModelData.EMPTY, renderType));
    }
}
