package com.mitchej123.hodgepodge.mixins.early.minecraft.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.mixins.interfaces.EntityClientPlayerMPExt_WaitForChunk;

@Mixin(NetHandlerPlayClient.class)
public class MixinNetHandlerPlayClient_WaitForChunk {

    @Shadow
    private Minecraft gameController;

    @Inject(method = "handlePlayerPosLook", at = @At("TAIL"), require = 1)
    private void hodgepodge$waitForChunk(S08PacketPlayerPosLook packet, CallbackInfo ci) {
        ((EntityClientPlayerMPExt_WaitForChunk) this.gameController.thePlayer).hodgepodge$waitForChunk();
    }
}
