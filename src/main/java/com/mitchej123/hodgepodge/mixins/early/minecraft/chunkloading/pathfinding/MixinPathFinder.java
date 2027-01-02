package com.mitchej123.hodgepodge.mixins.early.minecraft.chunkloading.pathfinding;

import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mitchej123.hodgepodge.mixins.hooks.PathfindingChunkGuards;
import com.mitchej123.hodgepodge.mixins.hooks.PathfindingChunkGuards.SearchSize;

@Mixin(PathFinder.class)
public abstract class MixinPathFinder {

    // Vanilla creates one size point per search and passes it to every collision check.
    @ModifyExpressionValue(
            method = "createEntityPathTo(Lnet/minecraft/entity/Entity;DDDF)Lnet/minecraft/pathfinding/PathEntity;",
            at = @At(value = "NEW", target = "(III)Lnet/minecraft/pathfinding/PathPoint;"))
    private PathPoint hodgepodge$cacheLoadedChunks(PathPoint size, Entity entity) {
        return new SearchSize(size, entity);
    }

    // The bounding box can start outside the entity's chunk. A diagonal start needs a loaded four-way neighbor.
    @WrapOperation(
            method = "createEntityPathTo(Lnet/minecraft/entity/Entity;DDDF)Lnet/minecraft/pathfinding/PathEntity;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/pathfinding/PathFinder;openPoint(III)Lnet/minecraft/pathfinding/PathPoint;",
                    ordinal = 0))
    private PathPoint hodgepodge$clampStart(PathFinder finder, int x, int y, int z, Operation<PathPoint> original,
            Entity entity) {
        int ex = MathHelper.floor_double(entity.posX);
        int ez = MathHelper.floor_double(entity.posZ);
        int cx = x >> 4;
        int cz = z >> 4;
        IChunkProvider provider = entity.worldObj.getChunkProvider();
        if (cx != (ex >> 4) || cz != (ez >> 4)) {
            if (!provider.chunkExists(cx, cz)) {
                if (!provider.chunkExists(cx, ez >> 4)) x = ex;
                if (!provider.chunkExists(x >> 4, cz)) z = ez;
            } else if (!provider.chunkExists(cx, ez >> 4) && !provider.chunkExists(ex >> 4, cz)) {
                x = ex;
                z = ez;
            }
        }
        return original.call(finder, x, y, z);
    }

    @WrapMethod(method = "func_82565_a")
    private static int hodgepodge$guardUnloadedChunks(Entity entity, int x, int y, int z, PathPoint size,
            boolean avoidsWater, boolean breakDoors, boolean enterDoors, Operation<Integer> original) {
        World world = entity.worldObj;
        // Direct callers pass a plain PathPoint. Rails also query the entity's own chunk.
        boolean loaded = size instanceof SearchSize ? ((SearchSize) size).isLoaded(x, z)
                : PathfindingChunkGuards.isLoaded(world, entity)
                        && world.checkChunksExist(x, 0, z, x + size.xCoord - 1, 0, z + size.zCoord - 1);
        return loaded ? original.call(entity, x, y, z, size, avoidsWater, breakDoors, enterDoors) : 0;
    }

    @WrapOperation(
            method = "func_82565_a",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;handleLavaMovement()Z"))
    private static boolean hodgepodge$guardLavaMovement(Entity entity, Operation<Boolean> original) {
        return PathfindingChunkGuards.handleLavaMovementSafe(entity, original);
    }
}
