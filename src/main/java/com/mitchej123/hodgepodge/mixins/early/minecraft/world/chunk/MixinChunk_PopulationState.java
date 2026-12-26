package com.mitchej123.hodgepodge.mixins.early.minecraft.world.chunk;

import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderServer;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.mixins.hooks.PopulationState;
import com.mitchej123.hodgepodge.mixins.interfaces.ChunkPopulationState;
import com.mitchej123.hodgepodge.util.ChunkPosUtil;

@Mixin(Chunk.class)
public abstract class MixinChunk_PopulationState implements ChunkPopulationState {

    @Shadow
    public World worldObj;

    @Shadow
    @Final
    public int xPosition;

    @Shadow
    @Final
    public int zPosition;

    @Unique
    private int hodgepodge$populationState = 0;

    /**
     * runs after the chunk was added to the loaded chunks, before it triggers populations and before
     * {@code ChunkEvent.Load}, so its handlers see the repaired state
     */
    @Inject(method = "onChunkLoad", at = @At("HEAD"))
    private void hodgepodge$repairPopulationState(CallbackInfo ci) {
        if (this.worldObj.isRemote) {
            return;
        }

        PopulationState.onLoaded(
                (Chunk) (Object) this,
                this.hodgepodge$getLoadedChunk(-1, 0),
                this.hodgepodge$getLoadedChunk(0, -1),
                this.hodgepodge$getLoadedChunk(-1, -1),
                this.hodgepodge$getLoadedChunk(1, 0),
                this.hodgepodge$getLoadedChunk(0, 1),
                this.hodgepodge$getLoadedChunk(1, 1));
    }

    @Unique
    @Nullable
    private Chunk hodgepodge$getLoadedChunk(int offsetX, int offsetZ) {
        final IChunkProvider provider = this.worldObj.getChunkProvider();
        final int chunkX = this.xPosition + offsetX;
        final int chunkZ = this.zPosition + offsetZ;
        if (provider instanceof ChunkProviderServer) {
            return (Chunk) ((ChunkProviderServer) provider).loadedChunkHashMap
                    .getValueByKey(ChunkPosUtil.toLong(chunkX, chunkZ));
        }
        // provideChunk only returns the loaded chunk here, it doesn't load or generate
        return provider.chunkExists(chunkX, chunkZ) ? provider.provideChunk(chunkX, chunkZ) : null;
    }

    @Override
    public int hodgepodge$getPopulationState() {
        return this.hodgepodge$populationState;
    }

    @Override
    public void hodgepodge$setPopulationState(int state) {
        this.hodgepodge$populationState = state;
    }
}
