package com.mitchej123.hodgepodge;

import net.minecraft.world.chunk.Chunk;

import com.mitchej123.hodgepodge.config.FixesConfig;
import com.mitchej123.hodgepodge.mixins.hooks.PopulationState;
import com.mitchej123.hodgepodge.mixins.interfaces.ChunkPopulationState;

/**
 * Checks whether a server chunk is fully populated. A population writes into its own chunk and its +x, +z and +x+z
 * neighbors, so {@code isTerrainPopulated} isn't enough: a chunk is only finished once its own, west, north and
 * north-west populations ran. <br>
 * <br>
 * Requires {@code trackChunkPopulationState}, without it every populated chunk counts as finished.
 */
public class ChunkPopulationHelper {

    /** Whether chunk is fully populated. */
    public static boolean isFinished(Chunk chunk) {
        if (!FixesConfig.trackChunkPopulationState || !(chunk instanceof ChunkPopulationState)) {
            return chunk.isTerrainPopulated;
        }
        return PopulationState.isFinished(chunk);
    }
}
