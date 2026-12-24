package com.mitchej123.hodgepodge.mixins.early.forge;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ForgeHooks.class, remap = false)
public class MixinForgeHooks_UncheckedGetBlock {

    @Inject(
            method = "isLivingOnLadder",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/MathHelper;floor_double(D)I",
                    ordinal = 0,
                    remap = true),
            cancellable = true)
    private static void hodgepodge$skipLadderSearchIfChunksNotExist(Block block, World world, int x, int y, int z,
            EntityLivingBase entity, CallbackInfoReturnable<Boolean> cir) {
        final AxisAlignedBB bb = entity.boundingBox;
        if (!world.checkChunksExist(
                MathHelper.floor_double(bb.minX),
                MathHelper.floor_double(bb.minY),
                MathHelper.floor_double(bb.minZ),
                MathHelper.floor_double(bb.maxX),
                MathHelper.floor_double(bb.maxY),
                MathHelper.floor_double(bb.maxZ))) {
            cir.setReturnValue(false);
        }
    }
}
