package com.mitchej123.hodgepodge.mixins.early.minecraft.nbt;

import java.io.IOException;
import java.io.OutputStream;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mitchej123.hodgepodge.config.SpeedupsConfig;
import com.mitchej123.hodgepodge.util.PooledGzipOutputStream;

@Mixin(CompressedStreamTools.class)
public class MixinCompressedStreamTools {

    @Inject(method = "compress", at = @At("HEAD"), cancellable = true)
    private static void hodgepodge$poolCompress(NBTTagCompound nbt, CallbackInfoReturnable<byte[]> cir)
            throws IOException {
        if (SpeedupsConfig.poolZlibInstances) {
            cir.setReturnValue(PooledGzipOutputStream.compressNBT(nbt));
        }
    }

    @Inject(method = "writeCompressed", at = @At("HEAD"), cancellable = true)
    private static void hodgepodge$poolWriteCompressed(NBTTagCompound nbt, OutputStream out, CallbackInfo ci)
            throws IOException {
        if (SpeedupsConfig.poolZlibInstances) {
            PooledGzipOutputStream.writeCompressed(nbt, out);
            ci.cancel();
        }
    }
}
