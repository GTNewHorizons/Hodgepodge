package com.mitchej123.hodgepodge.mixins.early.minecraft.world;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mitchej123.hodgepodge.mixins.hooks.InvalidBiomeReports;

@Mixin(WorldChunkManager.class)
public class MixinWorldChunkManager_FixInvalidBiomeRainfall {

    @WrapOperation(
            method = "getRainfall",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/biome/BiomeGenBase;getBiome(I)Lnet/minecraft/world/biome/BiomeGenBase;"))
    private @NotNull BiomeGenBase hodgepodge$replaceInvalidBiome(int biomeId, Operation<BiomeGenBase> original,
            @Local(ordinal = 0, argsOnly = true) int areaX, @Local(ordinal = 1, argsOnly = true) int areaZ) {
        @Nullable
        BiomeGenBase biome = original.call(biomeId);
        if (biome == null) {
            InvalidBiomeReports.reportRainfall(biomeId, areaX, areaZ);
            return BiomeGenBase.plains;
        }
        return biome;
    }
}
