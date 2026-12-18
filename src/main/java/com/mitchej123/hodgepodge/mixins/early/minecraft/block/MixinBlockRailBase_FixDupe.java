package com.mitchej123.hodgepodge.mixins.early.minecraft.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockRailBase.class)
public class MixinBlockRailBase_FixDupe {

    @Inject(method = "onNeighborBlockChange", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$cancelIfBlockChanged(World worldIn, int x, int y, int z, Block neighbor, CallbackInfo ci) {
        if (!worldIn.isRemote && worldIn.getBlock(x, y, z) != (Object) this) {
            ci.cancel();
        }
    }
}
