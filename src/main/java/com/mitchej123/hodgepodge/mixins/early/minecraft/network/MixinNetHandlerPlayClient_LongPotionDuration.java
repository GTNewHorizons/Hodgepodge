package com.mitchej123.hodgepodge.mixins.early.minecraft.network;

import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S1DPacketEntityEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mitchej123.hodgepodge.config.FixesConfig;
import com.mitchej123.hodgepodge.mixins.interfaces.S1DPacketEntityEffectExt;

@Mixin(NetHandlerPlayClient.class)
public class MixinNetHandlerPlayClient_LongPotionDuration {

    @ModifyArg(
            method = "handleEntityEffect",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/potion/PotionEffect;<init>(III)V"),
            index = 1)
    private int useRealDuration(int duration, @Local(argsOnly = true, name = "packetIn") S1DPacketEntityEffect packet) {
        return ((S1DPacketEntityEffectExt) packet).hp$getDuration();
    }

    @ModifyExpressionValue(
            method = "handleEntityEffect",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/play/server/S1DPacketEntityEffect;func_149429_c()Z"))
    private boolean setMaxDuration(boolean original) {
        return !FixesConfig.fixLongPotionDuration && original;
    }
}
