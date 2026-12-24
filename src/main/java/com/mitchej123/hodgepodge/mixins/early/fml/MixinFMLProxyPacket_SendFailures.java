package com.mitchej123.hodgepodge.mixins.early.fml;

import net.minecraft.network.INetHandler;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.mixins.hooks.FMLChannelSendHooks;

import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import cpw.mods.fml.relauncher.Side;

/** Drops a leftover send failure before {@code writeInbound}, so only this packet's own failure kicks its sender. */
@Mixin(FMLProxyPacket.class)
public abstract class MixinFMLProxyPacket_SendFailures {

    @Shadow(remap = false)
    @Final
    String channel;

    @Shadow(remap = false)
    private Side target;

    @Inject(method = "processPacket", at = @At("HEAD"))
    private void hodgepodge$dropStaleSendFailure(INetHandler handler, CallbackInfo ci) {
        FMLChannelSendHooks.beforeInbound(channel, target);
    }
}
