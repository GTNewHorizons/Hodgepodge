package com.mitchej123.hodgepodge.mixins.early.minecraft.storage;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import net.minecraftforge.common.util.Constants;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mitchej123.hodgepodge.mixins.hooks.PopulationState;

@Mixin(AnvilChunkLoader.class)
public class MixinAnvilChunkLoader_PopulationState {

    @Inject(method = "writeChunkToNBT", at = @At("TAIL"))
    private void hodgepodge$writePopulationState(Chunk chunk, World world, NBTTagCompound levelTag, CallbackInfo ci) {
        final int state = PopulationState.getState(chunk);
        levelTag.setByte(PopulationState.NBT_TAG, (byte) (state & PopulationState.ALL_POPULATIONS));
    }

    @Inject(method = "readChunkFromNBT", at = @At("RETURN"))
    private void hodgepodge$readPopulationState(World world, NBTTagCompound levelTag,
            CallbackInfoReturnable<Chunk> cir) {
        final Chunk chunk = cir.getReturnValue();
        if (chunk == null) {
            return;
        }

        // saved before populations were tracked, a populated chunk counts as finished
        final int state;
        if (levelTag.hasKey(PopulationState.NBT_TAG, Constants.NBT.TAG_BYTE)) {
            state = levelTag.getByte(PopulationState.NBT_TAG);
        } else {
            state = chunk.isTerrainPopulated ? PopulationState.ALL_POPULATIONS : 0;
        }
        PopulationState.setState(chunk, state);
    }
}
