package com.mitchej123.hodgepodge.mixins.early.minecraft.storage;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@Mixin(AnvilChunkLoader.class)
public class MixinAnvilChunkLoader_SessionLockCheck {

    @Unique
    private int hodgepodge$lastLockCheckTick = -1;

    // on world save, checkSessionLock() is done once per chunk saved. This changes it to be once per save.
    @WrapOperation(
            method = "saveChunk",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;checkSessionLock()V"))
    private void hodgepodge$checkLockOncePerTick(World world, Operation<Void> checkSessionLock) {
        int tick = MinecraftServer.getServer().getTickCounter();
        if (tick != hodgepodge$lastLockCheckTick) {
            checkSessionLock.call(world);
            hodgepodge$lastLockCheckTick = tick;
        }
    }
}
