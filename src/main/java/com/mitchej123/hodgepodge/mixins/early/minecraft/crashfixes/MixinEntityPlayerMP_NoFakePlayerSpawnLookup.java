package com.mitchej123.hodgepodge.mixins.early.minecraft.crashfixes;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.common.util.FakePlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@Mixin(EntityPlayerMP.class)
public abstract class MixinEntityPlayerMP_NoFakePlayerSpawnLookup {

    // The lookup can load chunks, which recurses if the FakePlayer is created while its chunk is still loading
    @WrapOperation(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/WorldProvider;getRandomizedSpawnPoint()Lnet/minecraft/util/ChunkCoordinates;",
                    remap = false))
    private ChunkCoordinates hodgepodge$noSpawnLookupForFakePlayers(WorldProvider provider,
            Operation<ChunkCoordinates> original) {
        if ((Object) this instanceof FakePlayer) {
            final ChunkCoordinates spawn = provider.worldObj.getSpawnPoint();
            return new ChunkCoordinates(spawn.posX, spawn.posY, spawn.posZ);
        }
        return original.call(provider);
    }
}
