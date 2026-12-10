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
import org.spongepowered.asm.mixin.Unique;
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

    @Inject(method = "processPlayerDigging", at = @At(value = "RETURN", ordinal = 0))
    private void resyncBlockAfterReachCheck(C07PacketPlayerDigging packetIn, CallbackInfo ci) {
        if (packetIn.func_149506_g() != 0) {
            return;
        }
        final int x = packetIn.func_149505_c();
        final int y = packetIn.func_149503_d();
        final int z = packetIn.func_149502_e();
        final double dx = this.playerEntity.posX - (x + 0.5D);
        final double dy = this.playerEntity.posY - (y + 0.5D) + 1.5D;
        final double dz = this.playerEntity.posZ - (z + 0.5D);
        // limit the reach at which it resyncs the block to avoid exploit
        // where a modified client could spam C07 packets and get
        // info about blocks in any loaded chunk
        final double MAX_RESYNC_EXTRA_REACH = 2.0D;
        final double maxDist = this.playerEntity.theItemInWorldManager.getBlockReachDistance() + 1.0D
                + MAX_RESYNC_EXTRA_REACH;
        if (dx * dx + dy * dy + dz * dz <= maxDist * maxDist) {
            hp$resyncBlock(x, y, z);
        }
    }

    /**
     * When the client instantly mines a block, it removes it locally and only sends a "start digging" packet. If the
     * server disagrees (slightly different break speed, reach check, canceled harvest...), it doesn't send a block
     * update packet to tell the client the state of the block that's on the server leaving a ghost block on the client.
     * Status 1 and 2 already resync the block in the vanilla code, so we do the same for status 0.
     */
    @Inject(
            method = "processPlayerDigging",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/management/ItemInWorldManager;onBlockClicked(IIII)V",
                    shift = At.Shift.AFTER))
    private void resyncBlockAfterStartDigging(C07PacketPlayerDigging packetIn, CallbackInfo ci) {
        hp$resyncBlock(packetIn.func_149505_c(), packetIn.func_149503_d(), packetIn.func_149502_e());
    }

    @Unique
    private void hp$resyncBlock(int x, int y, int z) {
        final WorldServer world = this.serverController.worldServerForDimension(this.playerEntity.dimension);
        if (world.blockExists(x, y, z) && world.getBlock(x, y, z).getMaterial() != Material.air) {
            this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(x, y, z, world));
        }
    }
}
