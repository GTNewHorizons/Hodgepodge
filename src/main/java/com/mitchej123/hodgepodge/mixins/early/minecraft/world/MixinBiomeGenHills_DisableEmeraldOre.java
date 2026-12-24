package com.mitchej123.hodgepodge.mixins.early.minecraft.world;

import net.minecraft.world.biome.BiomeGenHills;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

@Mixin(BiomeGenHills.class)
public class MixinBiomeGenHills_DisableEmeraldOre {

    @ModifyExpressionValue(
            method = "decorate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/Block;isReplaceableOreGen(Lnet/minecraft/world/World;IIILnet/minecraft/block/Block;)Z",
                    remap = false))
    private boolean hodgepodge$disableEmeraldOre(boolean original) {
        return false;
    }
}
