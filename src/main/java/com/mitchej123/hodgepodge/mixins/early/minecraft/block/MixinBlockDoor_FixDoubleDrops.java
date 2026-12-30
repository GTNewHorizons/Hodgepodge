package com.mitchej123.hodgepodge.mixins.early.minecraft.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

@Mixin(BlockDoor.class)
public class MixinBlockDoor_FixDoubleDrops {

    /** The upper half passes the update down, even if the lower half is already gone and dropped. */
    @WrapWithCondition(
            method = "onNeighborBlockChange",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/BlockDoor;onNeighborBlockChange(Lnet/minecraft/world/World;IIILnet/minecraft/block/Block;)V"),
            require = 1)
    private boolean hodgepodge$isLowerHalfStillThere(BlockDoor door, World world, int x, int y, int z, Block neighbor) {
        return world.getBlock(x, y, z) == door;
    }
}
