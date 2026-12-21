package com.yiran.minecraft.gtmqol.integration.ae2.matrix;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEItemKey;
import com.yiran.minecraft.gtmqol.GTMQoL;
import com.yiran.minecraft.gtmqol.integration.ae2.matrix.AssemblingMatrixUpload.Outcome;

/**
 * Tells the player who encoded a pattern what became of the upload: it went into an Assembling Matrix, a matrix already
 * has it, or none had room. The encoding terminal's window covers the action bar, so nothing else would show it.
 */
public record AssemblingMatrixUploadMessage(ItemStack icon, Outcome outcome) implements CustomPacketPayload {

    public static final Type<AssemblingMatrixUploadMessage> TYPE = new Type<>(GTMQoL.id("assembling_matrix_upload"));
    private static final StreamCodec<RegistryFriendlyByteBuf, AssemblingMatrixUploadMessage> CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, AssemblingMatrixUploadMessage::icon,
            ByteBufCodecs.idMapper(i -> Outcome.values()[i], Outcome::ordinal), AssemblingMatrixUploadMessage::outcome,
            AssemblingMatrixUploadMessage::new);

    public static void register(IEventBus modBus) {
        modBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1")
                .playToClient(TYPE, CODEC, (message, context) -> AssemblingMatrixUploadToast.show(message.icon, message.outcome)));
    }

    /** With the pattern's product as the icon, or the pattern itself when it can't be decoded. */
    public static void send(ServerPlayer player, ItemStack pattern, Outcome outcome) {
        IPatternDetails details = PatternDetailsHelper.decodePattern(pattern, player.level());
        ItemStack icon = details != null && details.getPrimaryOutput().what() instanceof AEItemKey item ?
                item.toStack() : pattern.copy();
        PacketDistributor.sendToPlayer(player, new AssemblingMatrixUploadMessage(icon, outcome));
    }

    @Override
    public Type<AssemblingMatrixUploadMessage> type() {
        return TYPE;
    }
}
