package com.mitchej123.hodgepodge.mixins.early.minecraft.chunkloading.pathfinding;

import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mitchej123.hodgepodge.mixins.hooks.PathfindingChunkGuards;

// Use the world directly. Vanilla's ChunkCache eagerly loads the entire search area.
@Mixin(World.class)
public abstract class MixinWorld_Pathfinding {

    @Inject(method = "getPathEntityToEntity", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$getPathEntityToEntity(Entity entity, Entity target, float maxDist, boolean canPassOpenDoors,
            boolean canPassClosedDoors, boolean avoidsWater, boolean canSwim, CallbackInfoReturnable<PathEntity> cir) {
        World world = (World) (Object) this;
        if (!PathfindingChunkGuards.isLoaded(world, entity) || !PathfindingChunkGuards.isLoaded(world, target)) {
            cir.setReturnValue(null);
            return;
        }
        world.theProfiler.startSection("pathfind");
        PathFinder finder = new PathFinder(world, canPassOpenDoors, canPassClosedDoors, avoidsWater, canSwim);
        cir.setReturnValue(finder.createEntityPathTo(entity, target, maxDist));
        world.theProfiler.endSection();
    }

    @Inject(method = "getEntityPathToXYZ", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$getEntityPathToXYZ(Entity entity, int x, int y, int z, float maxDist,
            boolean canPassOpenDoors, boolean canPassClosedDoors, boolean avoidsWater, boolean canSwim,
            CallbackInfoReturnable<PathEntity> cir) {
        World world = (World) (Object) this;
        if (!PathfindingChunkGuards.isLoaded(world, entity) || !world.blockExists(x, 0, z)) {
            cir.setReturnValue(null);
            return;
        }
        world.theProfiler.startSection("pathfind");
        PathFinder finder = new PathFinder(world, canPassOpenDoors, canPassClosedDoors, avoidsWater, canSwim);
        cir.setReturnValue(finder.createEntityPathTo(entity, x, y, z, maxDist));
        world.theProfiler.endSection();
    }
}
