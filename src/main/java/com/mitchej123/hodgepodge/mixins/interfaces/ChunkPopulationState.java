package com.mitchej123.hodgepodge.mixins.interfaces;

import com.mitchej123.hodgepodge.mixins.hooks.PopulationState;

/** Implemented by {@link net.minecraft.world.chunk.Chunk}, see {@link PopulationState}. */
public interface ChunkPopulationState {

    int hodgepodge$getPopulationState();

    void hodgepodge$setPopulationState(int state);
}
