package com.mitchej123.hodgepodge.mixins.early.forge;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;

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
    private static void hodgepodge$skipLadderSearchIfChunksNotExist(CallbackInfoReturnable<Boolean> cir,
            @Local(argsOnly = true, name = "world") World world,
            @Local(argsOnly = true, name = "entity") EntityLivingBase entity) {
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
