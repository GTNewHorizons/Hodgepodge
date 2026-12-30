package com.mitchej123.hodgepodge.mixins.early.cofhcore;

import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import cofh.core.network.PacketSocial;

@Mixin(value = PacketSocial.class, remap = false)
public abstract class MixinPacketSocial {

    @Inject(
            method = "handlePacket",
            at = @At(value = "INVOKE", target = "Lcofh/core/network/PacketSocial;getInt()I"),
            cancellable = true)
    private void hodgepodge$updateFriendsListOnClient(EntityPlayer player, boolean isServer, CallbackInfo ci) {
        if (isServer) {
            ci.cancel();
        }
    }
}
