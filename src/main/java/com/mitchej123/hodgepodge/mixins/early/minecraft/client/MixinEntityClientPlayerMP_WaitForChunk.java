package com.mitchej123.hodgepodge.mixins.early.minecraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Session;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mitchej123.hodgepodge.mixins.interfaces.EntityClientPlayerMPExt_WaitForChunk;

@Mixin(EntityClientPlayerMP.class)
public abstract class MixinEntityClientPlayerMP_WaitForChunk extends EntityPlayerSP
        implements EntityClientPlayerMPExt_WaitForChunk {

    @Unique
    private boolean hodgepodge$waitingForChunk;

    public MixinEntityClientPlayerMP_WaitForChunk(Minecraft mc, World world, Session session, int dimension) {
        super(mc, world, session, dimension);
    }

    @Override
    public void hodgepodge$waitForChunk() {
        this.hodgepodge$waitingForChunk = true;
    }

    /**
     * Vanilla wants to skip the update here while the chunk is missing, but on the client blockExists is always true.
     * The player then sinks until the chunk arrives and can end up inside the ground. Only wait after a teleport, so
     * that moving into missing chunks stays as it is. Without updates, the server also doesn't kick for floating.
     */
    @ModifyExpressionValue(
            method = "onUpdate",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;blockExists(III)Z"),
            require = 1)
    private boolean hodgepodge$skipUpdateWhileWaiting(boolean blockExists) {
        if (this.hodgepodge$waitingForChunk) {
            final int x = MathHelper.floor_double(this.posX);
            final int z = MathHelper.floor_double(this.posZ);
            this.hodgepodge$waitingForChunk = !this.isRiding()
                    && !this.worldObj.getChunkFromBlockCoords(x, z).isChunkLoaded;
        }
        return blockExists && !this.hodgepodge$waitingForChunk;
    }
}
