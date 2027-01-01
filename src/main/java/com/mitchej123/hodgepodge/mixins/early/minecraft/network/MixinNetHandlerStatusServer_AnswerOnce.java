package com.mitchej123.hodgepodge.mixins.early.minecraft.network;

import net.minecraft.network.NetworkManager;
import net.minecraft.network.status.client.C00PacketServerQuery;
import net.minecraft.network.status.client.C01PacketPing;
import net.minecraft.server.network.NetHandlerStatusServer;
import net.minecraft.util.ChatComponentText;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.netty.channel.ChannelFutureListener;
import io.netty.util.concurrent.GenericFutureListener;

/**
 * Backport of the later vanilla behavior: one status reply and one pong per connection, then the connection is closed.
 */
@Mixin(NetHandlerStatusServer.class)
public abstract class MixinNetHandlerStatusServer_AnswerOnce {

    @Shadow
    @Final
    private NetworkManager field_147313_b;

    @Unique
    private boolean hodgepodge$statusSent;

    @Unique
    private boolean hodgepodge$pongSent;

    @Inject(method = "processServerQuery", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$answerStatusOnce(C00PacketServerQuery packet, CallbackInfo ci) {
        if (this.hodgepodge$statusSent || this.hodgepodge$pongSent) {
            this.hodgepodge$close(ci);
            return;
        }
        this.hodgepodge$statusSent = true;
    }

    @Inject(method = "processPing", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$answerPingOnce(C01PacketPing packet, CallbackInfo ci) {
        if (this.hodgepodge$pongSent) {
            this.hodgepodge$close(ci);
            return;
        }
        this.hodgepodge$pongSent = true;
    }

    // Closing from a listener lets a status reply that is still being sent go out first
    @ModifyArg(
            method = "processPing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/NetworkManager;scheduleOutboundPacket(Lnet/minecraft/network/Packet;[Lio/netty/util/concurrent/GenericFutureListener;)V"),
            index = 1)
    private GenericFutureListener[] hodgepodge$closeAfterPong(GenericFutureListener[] listeners) {
        return new GenericFutureListener[] { ChannelFutureListener.CLOSE };
    }

    @Unique
    private void hodgepodge$close(CallbackInfo ci) {
        this.field_147313_b.closeChannel(new ChatComponentText("Status request has been handled"));
        ci.cancel();
    }
}
