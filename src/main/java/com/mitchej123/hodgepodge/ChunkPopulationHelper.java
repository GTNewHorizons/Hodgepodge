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

    /**
     * Called for block changes of a running population in chunks that are already finished, which happens when a
     * feature reaches beyond the chunks its population owns. Called on the server thread during the population, right
     * before the block is changed, at least once per chunk and population, possibly more often. Listeners must not load
     * chunks.
     */
    public interface FinishedChunkWriteListener {

        void onWrite(Chunk chunk);
    }

    /**
     * Requires {@code trackChunkPopulationState} and {@code trackChunkPopulationWrites}, otherwise no writes are
     * reported.
     */
    public static void addFinishedChunkWriteListener(FinishedChunkWriteListener listener) {
        PopulationState.finishedChunkWriteListeners.add(listener);
    }

    public static void removeFinishedChunkWriteListener(FinishedChunkWriteListener listener) {
        PopulationState.finishedChunkWriteListeners.remove(listener);
    }

    /**
     * Whether chunk is fully populated. Client chunks aren't tracked, they count as finished once received, the server
     * only sends populated chunks.
     */
    public static boolean isFinished(Chunk chunk) {
        if (!FixesConfig.trackChunkPopulationState || chunk.worldObj.isRemote
                || !(chunk instanceof ChunkPopulationState)) {
            return chunk.isTerrainPopulated;
        }
        return PopulationState.isFinished(chunk);
    }
}
