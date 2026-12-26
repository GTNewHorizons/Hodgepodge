package com.mitchej123.hodgepodge.mixins.early.minecraft.nbt;

import java.io.DataInput;

import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.util.NetworkNBTSizeTracker;

@Mixin(NBTTagCompound.class)
public class MixinNBTTagCompound_SizeTracking {

    @Inject(method = "func_152446_a", at = @At("HEAD"))
    private void hodgepodge$countCompound(DataInput input, int depth, NBTSizeTracker sizeTracker, CallbackInfo ci) {
        if (sizeTracker instanceof NetworkNBTSizeTracker networkTracker) {
            networkTracker.countCompound();
        }
    }
}
