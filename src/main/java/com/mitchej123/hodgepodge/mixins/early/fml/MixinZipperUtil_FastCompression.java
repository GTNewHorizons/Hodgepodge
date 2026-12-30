package com.mitchej123.hodgepodge.mixins.early.fml;

import java.util.zip.Deflater;
import java.util.zip.ZipOutputStream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import cpw.mods.fml.common.ZipperUtil;

@Mixin(value = ZipperUtil.class, remap = false)
public class MixinZipperUtil_FastCompression {

    @ModifyExpressionValue(
            method = "zip",
            at = @At(value = "NEW", target = "(Ljava/io/OutputStream;)Ljava/util/zip/ZipOutputStream;"))
    private static ZipOutputStream hodgepodge$setFastestLevel(ZipOutputStream original) {
        original.setLevel(Deflater.BEST_SPEED);
        return original;
    }
}
