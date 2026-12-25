package com.mitchej123.hodgepodge.mixins.early.minecraft.nbt;

import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagIntArray;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;
import com.mitchej123.hodgepodge.config.FixesConfig;
import com.mitchej123.hodgepodge.util.NetworkNBTSizeTracker;

@Mixin({ NBTTagByteArray.class, NBTTagIntArray.class })
public class MixinNBTTagArrays_SizeTracking {

    @ModifyArg(
            method = "func_152446_a",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NBTSizeTracker;func_152450_a(J)V", ordinal = 1))
    private long hodgepodge$countArraySize(long size, @Local(ordinal = 1) int length,
            @Local(argsOnly = true) NBTSizeTracker sizeTracker) {
        if (!FixesConfig.fixNbtArraySizeTracking && !(sizeTracker instanceof NetworkNBTSizeTracker)) return size;
        return ((Object) this instanceof NBTTagIntArray ? 32L : 8L) * length;
    }
}
