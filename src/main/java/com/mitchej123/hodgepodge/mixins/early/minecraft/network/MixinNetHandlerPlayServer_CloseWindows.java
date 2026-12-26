package com.mitchej123.hodgepodge.mixins.early.minecraft.network;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.C0EPacketClickWindow;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mitchej123.hodgepodge.mixins.interfaces.EntityPlayerMPExt_CloseWindows;

@Mixin(NetHandlerPlayServer.class)
public class MixinNetHandlerPlayServer_CloseWindows {

    @Shadow
    public EntityPlayerMP playerEntity;

    @WrapMethod(method = "processClickWindow", require = 1)
    private void hodgepodge$trackClicking(C0EPacketClickWindow packet, Operation<Void> original) {
        final EntityPlayerMPExt_CloseWindows player = (EntityPlayerMPExt_CloseWindows) this.playerEntity;
        player.hodgepodge$setClicking(true);
        try {
            original.call(packet);
        } finally {
            player.hodgepodge$setClicking(false);
        }
    }
}
