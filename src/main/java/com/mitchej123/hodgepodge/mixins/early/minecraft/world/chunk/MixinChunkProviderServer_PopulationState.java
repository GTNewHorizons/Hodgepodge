package com.mitchej123.hodgepodge.mixins.early.minecraft.world.chunk;

import net.minecraft.util.LongHashMap;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderServer;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mitchej123.hodgepodge.mixins.hooks.PopulationState;
import com.mitchej123.hodgepodge.util.ChunkPosUtil;

@Mixin(ChunkProviderServer.class)
public abstract class MixinChunkProviderServer_PopulationState {

    @Shadow
    public LongHashMap loadedChunkHashMap;

    @Shadow
    public abstract Chunk provideChunk(int x, int z);

    @WrapMethod(method = "populate")
    private void hodgepodge$updatePopulationState(IChunkProvider provider, int x, int z, Operation<Void> original) {
        // populate loads the chunk the same way first and does nothing for populated chunks
        final Chunk chunk = provideChunk(x, z);
        if (chunk.isTerrainPopulated) {
            original.call(provider, x, z);
            return;
        }

        PopulationState.setState(chunk, PopulationState.getState(chunk) | PopulationState.POPULATING);
        PopulationState.onPopulationStart(chunk.worldObj);
        boolean succeeded = false;
        try {
            original.call(provider, x, z);
            // still unpopulated if the population was deferred
            succeeded = chunk.isTerrainPopulated;
        } finally {
            PopulationState.onPopulationEnd();
            PopulationState.setState(chunk, PopulationState.getState(chunk) & ~PopulationState.POPULATING);
            // if the population threw or was deferred, its bits are left to the repair on load
            if (succeeded) {
                // the neighbors it wrote into are loaded since the population needs them
                PopulationState.addPopulations(
                        chunk,
                        hodgepodge$getLoadedChunk(x + 1, z),
                        hodgepodge$getLoadedChunk(x, z + 1),
                        hodgepodge$getLoadedChunk(x + 1, z + 1));
            }
        }
    }

    @Unique
    @Nullable
    private Chunk hodgepodge$getLoadedChunk(int x, int z) {
        return (Chunk) loadedChunkHashMap.getValueByKey(ChunkPosUtil.toLong(x, z));
    }
}
