package com.mitchej123.hodgepodge.mixins.early.minecraft.entity;

import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

@Mixin(EntityItemFrame.class)
public class MixinEntityItemFrame_RejectEmptyStacks {

    // The frame always displays a stack of 1, whatever the size of the held stack
    @ModifyExpressionValue(
            method = "interactFirst",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/EntityPlayer;getHeldItem()Lnet/minecraft/item/ItemStack;"),
            require = 1)
    private ItemStack hodgepodge$rejectEmptyStack(ItemStack held) {
        return held != null && held.stackSize <= 0 ? null : held;
    }
}
