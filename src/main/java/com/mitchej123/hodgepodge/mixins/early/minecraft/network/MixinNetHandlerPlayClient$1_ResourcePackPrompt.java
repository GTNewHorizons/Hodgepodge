package com.mitchej123.hodgepodge.mixins.early.minecraft.network;

import net.minecraft.client.multiplayer.ServerData;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;

@Mixin(targets = "net.minecraft.client.network.NetHandlerPlayClient$1")
public class MixinNetHandlerPlayClient$1_ResourcePackPrompt {

    @SuppressWarnings("UnresolvedMixinReference") // mcdev cannot find references in anonymous classes correctly
    @ModifyArg(
            method = "confirmClicked(ZI)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ServerData;func_152584_a(Lnet/minecraft/client/multiplayer/ServerData$ServerResourceMode;)V"))
    private ServerData.ServerResourceMode hodgepodge$rememberAnswer(ServerData.ServerResourceMode mode,
            @Local(argsOnly = true) boolean accepted) {
        return accepted ? mode : ServerData.ServerResourceMode.DISABLED;
    }
}
