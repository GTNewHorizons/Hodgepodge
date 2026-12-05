package com.mitchej123.hodgepodge.mixins.early.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.mixins.interfaces.InventoryCraftingExt;

/** One result lookup per craft instead of one per consumed ingredient. */
@Mixin(SlotCrafting.class)
public abstract class MixinSlotCrafting_BatchUpdate {

    @Shadow
    @Final
    private IInventory craftMatrix;

    @Inject(method = "onPickupFromSlot", at = @At("HEAD"))
    private void hodgepodge$beginBatch(EntityPlayer player, ItemStack stack, CallbackInfo ci) {
        if (craftMatrix instanceof InventoryCraftingExt ext) ext.hodgepodge$beginBatch();
    }

    // ponytail: no finally, a throwing craft leaves updates deferred until the next craft; exceptions here crash the
    // tick anyway
    @Inject(method = "onPickupFromSlot", at = @At("RETURN"))
    private void hodgepodge$endBatch(EntityPlayer player, ItemStack stack, CallbackInfo ci) {
        if (craftMatrix instanceof InventoryCraftingExt ext) ext.hodgepodge$endBatch();
    }
}
