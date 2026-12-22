package com.yiran.minecraft.gtmqol.common.crafter;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.feature.IRecipeLogicModifierTrait;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.yiran.minecraft.gtmqol.api.machine.MachineFeatures;
import com.yiran.minecraft.gtmqol.common.overclock.Overclocking;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Inputs that change with every craft, like tools: they stay in the machine's inputs and each craft of a run, parallels
 * included, is really simulated on them. After overclocking, a run is cut down to what the inputs still allow; the
 * trait wears them when a run starts, which also covers GT repeating the same recipe. Only patterns with such inputs
 * get here (the recipe holds the pattern), others never simulate. Every machine running the pattern crafter's recipe
 * type gets it, the modular multiblock too.
 * <p>
 * Only single items are worn, a stack of several has nowhere to put the changed one.
 */
public final class PatternWear extends MachineTrait implements IRecipeLogicModifierTrait {

    /** The name it is saved under; it saves nothing, but worlds have it in their machines. */
    private static final String NAME = "patternWear";

    static final String PATTERN_KEY = "crafter_pattern";
    static final String WORN_OUT_KEY = "gtmqol.machine.pattern_crafter.worn_out";

    // Untested: the modular pattern crafter wears tools like the single block
    static void init() {
        MachineFeatures.onRecipeType(() -> PatternCrafter.RECIPE_TYPE,
                machine -> machine.attachPersistentTrait(NAME, new PatternWear()));
    }

    /** Cuts a run down to the crafts the inputs still allow. */
    @Override
    public @Nullable GTRecipe modifyRecipe(GTRecipe recipe) {
        ICrafterPattern pattern = pattern(recipe, getMachine().getLevel());
        if (pattern == null) return recipe;
        int crafts = Overclocking.crafts(recipe);
        int possible = simulate(buses((IRecipeCapabilityHolder) getMachine()), pattern, crafts).crafts;
        if (possible >= crafts) return recipe;
        if (possible == 0) {
            // 1.20.1's trait interface has no failure reason of its own
            RecipeLogic.putFailureReason(getMachine(), recipe, Component.translatable(WORN_OUT_KEY));
            return null;
        }
        // a little over: contents are cut down to whole numbers
        ContentModifier cut = ContentModifier.multiplier((possible + 1e-9) / crafts);
        GTRecipe limited = ModifierFunction.builder().inputModifier(cut).outputModifier(cut).build().apply(recipe);
        if (limited == null) return null;
        limited.parallels = 1;
        limited.batchParallels = 1;
        limited.subtickParallels = possible;
        return limited;
    }

    private record Simulation(int crafts, List<Runnable> writes) {}

    private static @Nullable ICrafterPattern pattern(GTRecipe recipe, Level level) {
        if (!recipe.data.contains(PATTERN_KEY)) return null;
        CompoundTag tag = recipe.data.getCompound(PATTERN_KEY);
        return ICrafterPattern.decode(ItemStack.of(tag), level);
    }

    private static List<NotifiableItemStackHandler> buses(IRecipeCapabilityHolder holder) {
        List<NotifiableItemStackHandler> buses = new ArrayList<>();
        for (var handlerList : holder.getCapabilitiesForIO(IO.IN)) {
            for (var handler : handlerList.getCapability(ItemRecipeCapability.CAP)) {
                if (handler instanceof NotifiableItemStackHandler items) buses.add(items);
            }
        }
        return buses;
    }

    /** Whether the inputs that change are there for one craft; they aren't among the recipe's inputs. */
    static boolean canRun(IRecipeCapabilityHolder holder, ICrafterPattern pattern) {
        return simulate(buses(holder), pattern, 1).crafts > 0;
    }

    /**
     * Wears the inputs of {@code pattern} that change, found among {@code buses}, by {@code crafts} crafts.
     *
     * @return false, leaving them as they are, when they can't do that many
     */
    public static boolean wear(List<NotifiableItemStackHandler> buses, ICrafterPattern pattern, int crafts) {
        Simulation simulation = simulate(buses, pattern, crafts);
        if (simulation.crafts < crafts) return false;
        simulation.writes.forEach(Runnable::run);
        return true;
    }

    /** Up to {@code wanted} crafts on copies; {@code writes} puts the result in the machine. */
    private static Simulation simulate(List<NotifiableItemStackHandler> buses, ICrafterPattern pattern, int wanted) {
        int possible = wanted;
        List<Runnable> writes = new ArrayList<>();
        var inputs = pattern.itemInputs();
        for (int input = 0; input < inputs.size(); input++) {
            if (!inputs.get(input).changes()) continue;
            int done = 0;
            for (NotifiableItemStackHandler items : buses) {
                for (int slot = 0; slot < items.storage.getSlots() && done < wanted; slot++) {
                    ItemStack stack = items.storage.getStackInSlot(slot);
                    if (stack.getCount() != 1 || !inputs.get(input).ingredient().test(stack)) continue;
                    ItemStack current = stack;
                    // what changes may stop matching (exact patterns: one craft per tool)
                    while (done < wanted && !current.isEmpty() && inputs.get(input).ingredient().test(current)) {
                        ItemStack next = pattern.afterCraft(input, current.copy());
                        // a tool that can't wear does any number; one that can may just have been lucky
                        done = !current.isDamageableItem() && ItemStack.matches(next, current) ? wanted : done + 1;
                        current = next;
                    }
                    int written = slot;
                    ItemStack result = current;
                    writes.add(() -> items.storage.setStackInSlot(written, result));
                }
            }
            possible = Math.min(possible, done);
        }
        return new Simulation(possible, writes);
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        if (recipe == null) return true;
        ICrafterPattern pattern = pattern(recipe, getMachine().getLevel());
        if (pattern == null) return true;
        var machine = (IRecipeLogicMachine) getMachine();
        int crafts = Overclocking.crafts(recipe);
        Simulation simulation = simulate(buses(machine), pattern, crafts);
        if (simulation.crafts < crafts) {
            // a repeated recipe that no longer fits: look for it again, modifyRecipe cuts it down
            machine.getRecipeLogic().markLastRecipeDirty();
            return false;
        }
        simulation.writes.forEach(Runnable::run);
        return true;
    }
}
