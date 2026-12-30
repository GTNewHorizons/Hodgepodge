package com.mitchej123.hodgepodge.mixins.early.minecraft.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

@Mixin(BlockRailBase.class)
public class MixinBlockRailBase_FixDoubleDrops {

    /** Updating the shape just before this can already have removed and dropped the rail. */
    @WrapWithCondition(
            method = "onBlockAdded",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/BlockRailBase;onNeighborBlockChange(Lnet/minecraft/world/World;IIILnet/minecraft/block/Block;)V"),
            require = 1)
    private boolean hodgepodge$isRailStillThere(BlockRailBase rail, World world, int x, int y, int z, Block neighbor) {
        return world.getBlock(x, y, z) == rail;
    }
}
