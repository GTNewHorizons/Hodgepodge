package com.mitchej123.hodgepodge.mixins.early.minecraft.network;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.C03PacketPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayServer.class)
public abstract class MixinNetHandlerPlayServer_ValidatePosition {

    @Shadow
    public EntityPlayerMP playerEntity;

    @Shadow
    public abstract void kickPlayerFromServer(String reason);

    /** Checks the current position too, and only the values this packet type carries. */
    @Inject(method = "processPlayer", at = @At("HEAD"), cancellable = true, require = 1)
    private void hodgepodge$validatePosition(C03PacketPlayer packet, CallbackInfo ci) {
        final EntityPlayerMP player = this.playerEntity;
        final boolean validCurrent = Double.isFinite(player.posX) && Double.isFinite(player.posY)
                && Double.isFinite(player.posZ);
        final boolean validPosition = !packet.func_149466_j()
                || Double.isFinite(packet.func_149464_c()) && Double.isFinite(packet.func_149467_d())
                        && Double.isFinite(packet.func_149471_f())
                        && Double.isFinite(packet.func_149472_e());
        final boolean validRotation = !packet.func_149463_k()
                || Float.isFinite(packet.func_149462_g()) && Float.isFinite(packet.func_149470_h());
        if (validCurrent && validPosition && validRotation) return;

        ci.cancel();
        this.kickPlayerFromServer("Illegal position");
    }
}
