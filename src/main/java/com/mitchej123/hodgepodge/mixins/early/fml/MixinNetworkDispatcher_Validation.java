package com.mitchej123.hodgepodge.mixins.early.fml;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.util.PacketPrevalidation;

import cpw.mods.fml.common.network.handshake.NetworkDispatcher;
import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import cpw.mods.fml.relauncher.Side;

@Mixin(NetworkDispatcher.class)
public abstract class MixinNetworkDispatcher_Validation {

    @Shadow(remap = false)
    @Final
    private Side side;

    /**
     * @reason Find out which mod sends a payload too big for the server. It only fails later on the netty thread, where
     *         the stacktrace no longer shows the sender.
     */
    @Inject(method = "sendProxy", at = @At("HEAD"), remap = false)
    private void hodgepodge$validatePayloadSize(FMLProxyPacket packet, CallbackInfo ci) {
        if (side == Side.CLIENT) {
            PacketPrevalidation.validateClientPayload(packet.channel(), packet.payload().array().length);
        }
    }
}
