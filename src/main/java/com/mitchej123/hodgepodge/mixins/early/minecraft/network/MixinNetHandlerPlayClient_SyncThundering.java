package com.mitchej123.hodgepodge.mixins.early.minecraft.network;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S2BPacketChangeGameState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayClient.class)
public class MixinNetHandlerPlayClient_SyncThundering {

    @Shadow
    private WorldClient clientWorldController;

    @Inject(
            method = "handleChangeGameState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;setThunderStrength(F)V"))
    private void hodgepodge$syncThundering(S2BPacketChangeGameState packetIn, CallbackInfo ci) {
        final float strength = packetIn.func_149137_d();
        final float prev = this.clientWorldController.thunderingStrength;
        if (strength >= 1.0F || strength <= 0.0F || strength != prev) {
            this.clientWorldController.getWorldInfo().setThundering(strength >= 1.0F || strength > prev);
        }
    }
}
