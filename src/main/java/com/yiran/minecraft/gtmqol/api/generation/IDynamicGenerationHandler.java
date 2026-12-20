package com.yiran.minecraft.gtmqol.api.generation;

import org.jetbrains.annotations.Nullable;

/**
 * Mixed into every GTCEu {@code MachineBuilder} (see {@code MachineBuilderMixin}). When set,
 * {@code register()} hands the builder to {@link RuntimeGeneration}.
 * <p>
 * Our own builders expose this as a chainable {@code dynamicallyGenerated(boolean)}. For builders made
 * elsewhere (e.g. GTCEu's helpers), cast to this interface.
 */
public interface IDynamicGenerationHandler {

    void gtmqol$setDynamicallyGenerated(boolean dynamicGenerated);

    /** The English name the builder was given ({@code langValue}); gtceu hands it to its registrate and keeps no copy. */
    @Nullable
    String gtmqol$langValue();
}
