package com.mitchej123.hodgepodge.mixins.early.minecraft.network;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S3FPacketCustomPayload;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayClient.class)
public class MixinNetHandlerPlayClient_ServerPackBeforeJoin {

    @Shadow
    private WorldClient clientWorldController;

    @Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$ignoreServerPackBeforeJoin(S3FPacketCustomPayload packet, CallbackInfo ci) {
        if (this.clientWorldController == null && "MC|RPack".equals(packet.func_149169_c())) {
            ci.cancel();
        }
    }
}
