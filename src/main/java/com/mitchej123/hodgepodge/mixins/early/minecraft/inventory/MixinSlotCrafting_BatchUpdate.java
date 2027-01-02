package com.mitchej123.hodgepodge.mixins.early.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mitchej123.hodgepodge.mixins.interfaces.InventoryCraftingExt;

/** One result lookup per craft instead of one per consumed ingredient. */
@Mixin(SlotCrafting.class)
public abstract class MixinSlotCrafting_BatchUpdate {

    @Shadow
    @Final
    private IInventory craftMatrix;

    @WrapMethod(method = "onPickupFromSlot")
    private void hodgepodge$batchUpdates(EntityPlayer player, ItemStack stack, Operation<Void> original) {
        if (!(craftMatrix instanceof InventoryCraftingExt ext)) {
            original.call(player, stack);
            return;
        }
        ext.hodgepodge$beginBatch();
        try {
            original.call(player, stack);
        } finally {
            ext.hodgepodge$endBatch();
        }
    }
}
