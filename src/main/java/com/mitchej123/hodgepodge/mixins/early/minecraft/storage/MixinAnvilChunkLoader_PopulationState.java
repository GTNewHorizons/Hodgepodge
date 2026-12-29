package com.mitchej123.hodgepodge.mixins.early.minecraft.storage;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;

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
        PopulationState.writeToNBT(chunk, levelTag);
    }

    @Inject(method = "readChunkFromNBT", at = @At("RETURN"))
    private void hodgepodge$readPopulationState(World world, NBTTagCompound levelTag,
            CallbackInfoReturnable<Chunk> cir) {
        final Chunk chunk = cir.getReturnValue();
        if (chunk == null) {
            return;
        }

        PopulationState.readFromNBT(chunk, levelTag);
    }
}
