package com.mitchej123.hodgepodge.mixins.early.fml;

import net.minecraft.network.Packet;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mitchej123.hodgepodge.mixins.hooks.FMLChannelSendHooks;

import cpw.mods.fml.common.network.FMLEmbeddedChannel;

/** Drops a leftover send failure before {@code writeOutbound}, which would rethrow it to this caller. */
@Mixin(value = FMLEmbeddedChannel.class, remap = false)
public abstract class MixinFMLEmbeddedChannel_SendFailures {

    @Inject(method = "generatePacketFrom", at = @At("HEAD"))
    private void hodgepodge$dropStaleSendFailure(Object message, CallbackInfoReturnable<Packet> cir) {
        FMLChannelSendHooks.beforeGenerate((FMLEmbeddedChannel) (Object) this);
    }
}
