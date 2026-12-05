package com.mitchej123.hodgepodge.mixins.early.minecraft.entity.player;

import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntityPlayer.class)
public class MixinEntityPlayer_CapeResetDistance {

    @ModifyConstant(method = "onUpdate", constant = @Constant(doubleValue = 10.0D))
    private double hodgepodge$capeResetDistance(double distance) {
        return 64.0D;
    }
}
