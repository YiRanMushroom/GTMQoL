package com.yiran.minecraft.gtmqol.core.mixins.ae2;

import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import appeng.api.storage.ITerminalHost;
import appeng.menu.me.common.MEStorageMenu;
import appeng.menu.me.items.PatternEncodingTermMenu;
import appeng.menu.slot.RestrictedInputSlot;
import com.yiran.minecraft.gtmqol.integration.ae2.matrix.AssemblingMatrixUpload;
import com.yiran.minecraft.gtmqol.integration.ae2.matrix.AssemblingMatrixUpload.Outcome;
import com.yiran.minecraft.gtmqol.integration.ae2.matrix.AssemblingMatrixUploadMessage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A pattern encoded with Shift goes right to an Assembling Matrix, and a toast tells the player what became of it; a
 * pattern the matrix already has, or with no room, stays in the terminal. The client says whether Shift was held with
 * an action of its own on this menu, right before AE2's encode action. Before anything ExtendedAE Plus does on the same
 * method, which then finds the slot empty: a matrix on the network comes first.
 */
@Mixin(value = PatternEncodingTermMenu.class, remap = false, priority = 500)
public abstract class PatternEncodingTermMenuUploadMixin extends MEStorageMenu {

    @Unique
    private static final String GTMQOL$ACTION_UPLOAD = "gtmqol_upload";

    @Shadow
    @Final
    private RestrictedInputSlot encodedPatternSlot;

    /** Server only: the next encode is to be uploaded. */
    @Unique
    private boolean gtmqol$upload;

    private PatternEncodingTermMenuUploadMixin(MenuType<?> menuType, int id, Inventory inventory,
                                               ITerminalHost host) {
        super(menuType, id, inventory, host);
    }

    @Inject(method = "<init>(Lnet/minecraft/world/inventory/MenuType;ILnet/minecraft/world/entity/player/Inventory;Lappeng/helpers/IPatternTerminalMenuHost;Z)V",
            at = @At("TAIL"))
    private void gtmqol$registerUpload(CallbackInfo ci) {
        registerClientAction(GTMQOL$ACTION_UPLOAD, Boolean.class, upload -> gtmqol$upload = upload);
    }

    @Inject(method = "encode", at = @At("HEAD"))
    private void gtmqol$sayIfUpload(CallbackInfo ci) {
        if (isClientSide()) sendClientAction(GTMQOL$ACTION_UPLOAD, GTUtil.isShiftDown());
    }

    @Inject(method = "encode", at = @At("TAIL"))
    private void gtmqol$uploadToMatrix(CallbackInfo ci) {
        if (!gtmqol$upload || !(getPlayer() instanceof ServerPlayer player)) return;
        var node = getNetworkNode();
        ItemStack pattern = encodedPatternSlot.getItem();
        if (node == null || pattern.isEmpty()) return;
        Outcome outcome = AssemblingMatrixUpload.upload(node.getGrid(), pattern);
        if (outcome == Outcome.NOT_OURS) return;
        if (outcome == Outcome.TAKEN) encodedPatternSlot.set(ItemStack.EMPTY);
        AssemblingMatrixUploadMessage.send(player, pattern, outcome);
    }
}
