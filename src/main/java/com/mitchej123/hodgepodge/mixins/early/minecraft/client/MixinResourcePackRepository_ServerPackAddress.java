package com.mitchej123.hodgepodge.mixins.early.minecraft.client;

import java.net.URI;
import java.net.URISyntaxException;

import net.minecraft.client.resources.ResourcePackRepository;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.Common;

@Mixin(ResourcePackRepository.class)
public class MixinResourcePackRepository_ServerPackAddress {

    @Inject(method = "func_148526_a", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$checkAddress(String address, CallbackInfo ci) {
        String scheme;
        try {
            scheme = new URI(address).getScheme();
        } catch (URISyntaxException e) {
            scheme = null;
        }
        if (!"http".equals(scheme) && !"https".equals(scheme)) {
            Common.log.warn("Ignoring server resource pack, its address is not http or https");
            ci.cancel();
        }
    }
}
