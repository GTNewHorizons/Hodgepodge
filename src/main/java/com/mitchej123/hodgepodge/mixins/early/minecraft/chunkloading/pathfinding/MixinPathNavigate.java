package com.mitchej123.hodgepodge.mixins.early.minecraft.chunkloading.pathfinding;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mitchej123.hodgepodge.mixins.hooks.PathfindingChunkGuards;

@Mixin(PathNavigate.class)
public abstract class MixinPathNavigate {

    @Shadow
    private EntityLiving theEntity;

    @Shadow
    private World worldObj;

    @Shadow
    public abstract boolean noPath();

    @Shadow
    public abstract void clearPathEntity();

    @Inject(method = "onUpdateNavigation", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$guardEntityChunkOnUpdate(CallbackInfo ci) {
        if (!this.noPath() && !PathfindingChunkGuards.isLoaded(worldObj, theEntity)) {
            this.clearPathEntity();
            ci.cancel();
        }
    }

    @WrapOperation(
            method = "onUpdateNavigation",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/EntityMoveHelper;setMoveTo(DDDD)V"))
    private void hodgepodge$guardMoveTargetChunk(EntityMoveHelper instance, double x, double y, double z, double speed,
            Operation<Void> original) {
        // A shortcut may skip chunks that unloaded since the previous tick.
        if (!PathfindingChunkGuards
                .isSegmentLoaded(worldObj.getChunkProvider(), theEntity.posX, theEntity.posZ, x, z)) {
            this.clearPathEntity();
            return;
        }
        original.call(instance, x, y, z, speed);
    }

    @WrapOperation(
            method = "isInLiquid",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;handleLavaMovement()Z"))
    private boolean hodgepodge$guardLavaMovementInLiquidCheck(EntityLiving entity, Operation<Boolean> original) {
        return PathfindingChunkGuards.handleLavaMovementSafe(entity, original);
    }

    @Inject(method = "isPositionClear", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$guardUnloadedChunks(int x, int y, int z, int sizeX, int sizeY, int sizeZ, Vec3 origin,
            double dirX, double dirZ, CallbackInfoReturnable<Boolean> cir) {
        if (!worldObj.checkChunksExist(x, 0, z, x + sizeX - 1, 0, z + sizeZ - 1)) {
            cir.setReturnValue(false);
        }
    }
}
