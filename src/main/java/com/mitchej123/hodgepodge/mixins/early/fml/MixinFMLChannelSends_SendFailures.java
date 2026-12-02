package com.mitchej123.hodgepodge.mixins.early.fml;

import java.util.EnumMap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.mixins.hooks.FMLChannelSendHooks;

import cpw.mods.fml.common.network.FMLEmbeddedChannel;
import cpw.mods.fml.common.network.FMLEventChannel;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;

/**
 * Both classes send with {@code writeAndFlush(...).addListener(FIRE_EXCEPTION_ON_FAILURE)} on a channel shared by all
 * players, so a failed send would wait in the channel for the next player's packet and get that player kicked. The
 * listener is swapped for one that logs the failure against its send without passing it through the channel (where
 * FML's handlers each log it again), and the channel is checked again right after the send.
 */
@Mixin(value = { SimpleNetworkWrapper.class, FMLEventChannel.class }, remap = false)
public abstract class MixinFMLChannelSends_SendFailures {

    @Shadow(remap = false)
    private EnumMap<Side, FMLEmbeddedChannel> channels;

    @Inject(method = { "sendToAll", "sendTo", "sendToAllAround", "sendToDimension" }, at = @At("HEAD"))
    private void hodgepodge$beforeServerSend(CallbackInfo ci) {
        FMLChannelSendHooks.beforeSend(channels.get(Side.SERVER));
    }

    @Inject(method = { "sendToAll", "sendTo", "sendToAllAround", "sendToDimension" }, at = @At("RETURN"))
    private void hodgepodge$afterServerSend(CallbackInfo ci) {
        FMLChannelSendHooks.afterSend(channels.get(Side.SERVER));
    }

    @ModifyArg(
            method = { "sendToAll", "sendTo", "sendToAllAround", "sendToDimension", "sendToServer" },
            at = @At(
                    value = "INVOKE",
                    target = "Lio/netty/channel/ChannelFuture;addListener(Lio/netty/util/concurrent/GenericFutureListener;)Lio/netty/channel/ChannelFuture;",
                    remap = false))
    private GenericFutureListener<? extends Future<? super Void>> hodgepodge$reportSendFailure(
            GenericFutureListener<? extends Future<? super Void>> listener) {
        return FMLChannelSendHooks.sendListener(listener);
    }

    @Inject(method = "sendToServer", at = @At("HEAD"))
    private void hodgepodge$beforeClientSend(CallbackInfo ci) {
        FMLChannelSendHooks.beforeSend(channels.get(Side.CLIENT));
    }

    @Inject(method = "sendToServer", at = @At("RETURN"))
    private void hodgepodge$afterClientSend(CallbackInfo ci) {
        FMLChannelSendHooks.afterSend(channels.get(Side.CLIENT));
    }
}
