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

/**
 * {@code processPacket} runs {@code writeInbound} on the channel shared by all players, which rethrows whatever
 * exception an earlier send left there, and FML then kicks the player who sent this packet. Dropped (and logged) before
 * {@code writeInbound}, so only this packet's own failures still reach FML's handler.
 */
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
