package com.yiran.minecraft.gtmqol.common.autobuild;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.chars.Char2ObjectArrayMap;
import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

/**
 * What to build, as edited in GTCEu's multiblock preview ({@link AutoBuildPanel}): slice repeats, the expandable
 * pattern's dimensions, a block per pattern char, and a block per position in the controller's layout (only for the
 * controller they were picked on). The server only treats this as a wish: {@link StructurePlanner} clamps it to the
 * pattern and drops what doesn't fit.
 * <p>
 * Empty means the pattern's defaults: minimum repeats, minimum bounds, GTCEu's first candidates.
 */
// Untested: on 1.21 (gtceu build 165, the settings window is gtceu's preview now): a fixed and an expandable multiblock
// and one with a block choice build as set, and the settings survive closing the window
public record BuildSettings(Int2IntMap sliceRepeats, IntList dimensions, Char2ObjectMap<BlockState> blocks,
                            Object2ObjectMap<BlockPos, BlockState> positions) {

    public static BuildSettings create() {
        return new BuildSettings(new Int2IntArrayMap(), new IntArrayList(), new Char2ObjectArrayMap<>(),
                new Object2ObjectOpenHashMap<>());
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(sliceRepeats.size());
        for (var entry : sliceRepeats.int2IntEntrySet()) {
            buf.writeVarInt(entry.getIntKey());
            buf.writeVarInt(entry.getIntValue());
        }
        buf.writeVarInt(dimensions.size());
        for (int i = 0; i < dimensions.size(); i++) buf.writeVarInt(dimensions.getInt(i));
        buf.writeVarInt(blocks.size());
        for (var entry : blocks.char2ObjectEntrySet()) {
            buf.writeChar(entry.getCharKey());
            buf.writeVarInt(Block.getId(entry.getValue()));
        }
        buf.writeVarInt(positions.size());
        for (var entry : positions.object2ObjectEntrySet()) {
            buf.writeBlockPos(entry.getKey());
            buf.writeVarInt(Block.getId(entry.getValue()));
        }
    }

    public static BuildSettings read(RegistryFriendlyByteBuf buf) {
        BuildSettings settings = create();
        int repeats = buf.readVarInt();
        for (int i = 0; i < repeats; i++) settings.sliceRepeats.put(buf.readVarInt(), buf.readVarInt());
        int dimensions = buf.readVarInt();
        for (int i = 0; i < dimensions; i++) settings.dimensions.add(buf.readVarInt());
        int blocks = buf.readVarInt();
        for (int i = 0; i < blocks; i++) settings.blocks.put(buf.readChar(), Block.stateById(buf.readVarInt()));
        int positions = buf.readVarInt();
        for (int i = 0; i < positions; i++) settings.positions.put(buf.readBlockPos(), Block.stateById(buf.readVarInt()));
        return settings;
    }
}
