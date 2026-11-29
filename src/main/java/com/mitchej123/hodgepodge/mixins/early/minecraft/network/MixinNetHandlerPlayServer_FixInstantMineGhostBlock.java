package com.mitchej123.hodgepodge.mixins.early.minecraft.network;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayServer.class)
public class MixinNetHandlerPlayServer_FixInstantMineGhostBlock {

    @Shadow
    @Final
    private MinecraftServer serverController;

    @Shadow
    public EntityPlayerMP playerEntity;

    /**
     * When the client thinks it can instantly mine a block, it removes it locally and only sends a "start digging"
     * packet. If the server disagrees (slightly different break speed, reach check, canceled harvest...), vanilla
     * never tells the client, leaving a ghost block. Status 1 and 2 already resync the block, so do the same for status
     * 0.
     */
    @Inject(method = "processPlayerDigging", at = @At("RETURN"))
    private void hodgepodge$resyncBlockAfterStartDigging(C07PacketPlayerDigging packetIn, CallbackInfo ci) {
        if (packetIn.func_149506_g() != 0) {
            return;
        }
        final int x = packetIn.func_149505_c();
        final int y = packetIn.func_149503_d();
        final int z = packetIn.func_149502_e();
        final WorldServer world = this.serverController.worldServerForDimension(this.playerEntity.dimension);
        if (world.blockExists(x, y, z) && world.getBlock(x, y, z).getMaterial() != Material.air) {
            this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(x, y, z, world));
        }
    }
}
