package com.mitchej123.hodgepodge.mixins.late.extrautilities;

import net.minecraft.nbt.NBTSizeTracker;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.rwtema.extrautils.network.XUPacketBase;

@Mixin(value = XUPacketBase.class, remap = false)
public class MixinXUPacketBase {

    /** Same limit as vanilla's PacketBuffer. */
    @Unique
    private static final long hodgepodge$MAX_NBT_SIZE = 2097152L;

    @ModifyArg(
            method = "readNBT",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/nbt/CompressedStreamTools;func_152457_a([BLnet/minecraft/nbt/NBTSizeTracker;)Lnet/minecraft/nbt/NBTTagCompound;",
                    remap = true),
            index = 1)
    private NBTSizeTracker hodgepodge$limitNbtSize(NBTSizeTracker original) {
        return new NBTSizeTracker(hodgepodge$MAX_NBT_SIZE);
    }
}
