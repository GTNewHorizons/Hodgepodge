package com.mitchej123.hodgepodge.mixins.early.forge;

import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.llamalad7.mixinextras.sugar.Local;

@Mixin(value = ForgeHooks.class, remap = false)
public class MixinForgeHooks_UncheckedGetBlock {

    @ModifyVariable(method = "isLivingOnLadder", at = @At("LOAD"), name = "mY")
    private static int hodgepodge$skipLadderSearchIfChunksNotExist(int mY, @Local(argsOnly = true) World world,
            @Local(name = "bb") AxisAlignedBB bb, @Local(name = "mX") int mX, @Local(name = "mZ") int mZ) {
        if (world.checkChunksExist(
                mX,
                mY,
                mZ,
                MathHelper.floor_double(bb.maxX),
                MathHelper.floor_double(bb.maxY),
                MathHelper.floor_double(bb.maxZ))) {
            return mY;
        }
        return Integer.MAX_VALUE; // Prevents entering the getBLook() loop
    }
}
