package com.mitchej123.hodgepodge.mixins.early.minecraft;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

@Mixin(Block.class)
public class MixinBlockTest {

    @ModifyReturnValue(method = "captureDrops", at = @At("RETURN"), remap = false)
    private List<ItemStack> test(List<ItemStack> original) {
        return original;
    }

}
