package com.mitchej123.hodgepodge.mixins.early.minecraft.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class MixinEntity_SplitOversizedDrops {

    @Shadow
    public abstract EntityItem entityDropItem(ItemStack itemStackIn, float offsetY);

    @Inject(method = "func_145778_a", at = @At("HEAD"), cancellable = true)
    private void splitOversizedDrop(Item itemIn, int size, float offsetY, CallbackInfoReturnable<EntityItem> cir) {
        if (itemIn == null) {
            return;
        }
        final ItemStack firstStack = new ItemStack(itemIn, size, 0);
        final int maxStackSize = firstStack.getMaxStackSize();
        if (size <= maxStackSize || maxStackSize <= 0) {
            cir.setReturnValue(this.entityDropItem(firstStack, offsetY));
            return;
        }
        firstStack.stackSize = maxStackSize;
        EntityItem lastDropped = this.entityDropItem(firstStack, offsetY);
        int remaining = size - maxStackSize;
        while (remaining > 0) {
            final int stackSize = Math.min(remaining, maxStackSize);
            lastDropped = this.entityDropItem(new ItemStack(itemIn, stackSize, 0), offsetY);
            remaining -= stackSize;
        }
        cir.setReturnValue(lastDropped);
    }
}
