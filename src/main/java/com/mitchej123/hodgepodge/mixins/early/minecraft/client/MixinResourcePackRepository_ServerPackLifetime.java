package com.mitchej123.hodgepodge.mixins.early.minecraft.client;

import net.minecraft.client.resources.ResourcePackRepository;

import org.apache.commons.codec.digest.DigestUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;

@Mixin(ResourcePackRepository.class)
public class MixinResourcePackRepository_ServerPackLifetime {

    @ModifyArg(
            method = "func_148526_a",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/io/File;<init>(Ljava/io/File;Ljava/lang/String;)V",
                    remap = false),
            index = 1)
    private String hodgepodge$nameFileByAddress(String name, @Local(argsOnly = true) String address) {
        return DigestUtils.sha1Hex(address) + "_" + name;
    }

    /**
     * Vanilla forgets the active server pack before it downloads the next one. If that download fails, the old pack is
     * not unloaded when the server is left.
     */
    @WrapWithCondition(
            method = "func_148526_a",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/resources/ResourcePackRepository;func_148529_f()V"))
    private boolean hodgepodge$keepActiveServerPack(ResourcePackRepository repository) {
        return false;
    }
}
