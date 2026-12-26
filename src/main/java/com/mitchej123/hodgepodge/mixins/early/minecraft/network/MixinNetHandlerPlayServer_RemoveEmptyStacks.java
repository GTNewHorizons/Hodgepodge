package com.mitchej123.hodgepodge.mixins.early.minecraft.network;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetHandlerPlayServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;

/**
 * Some containers expose stacks with a size of 0, either as display items or as leftovers. Vanilla crafting treats such
 * a stack as a real ingredient, so it must not stay in the player's inventory.
 */
@Mixin(NetHandlerPlayServer.class)
public class MixinNetHandlerPlayServer_RemoveEmptyStacks {

    @WrapOperation(
            method = "processClickWindow",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/inventory/Container;slotClick(IIILnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;"),
            require = 1)
    private ItemStack hodgepodge$removeEmptyStacks(Container container, int slotId, int button, int mode,
            EntityPlayer player, Operation<ItemStack> original, @Share("reject") LocalBooleanRef reject) {
        // Before the click too, as a hotbar swap can move an empty stack straight into a crafting grid
        boolean removed = hodgepodge$removeEmptyStacks(player.inventory);
        final ItemStack result = original.call(container, slotId, button, mode, player);
        removed |= hodgepodge$removeEmptyStacks(player.inventory);
        // If the click opened another window, the client would never confirm and that window would ignore clicks
        reject.set(removed && player.openContainer == container);
        return result;
    }

    // Vanilla synchronizes the window and ignores further clicks until the client confirms the mismatch
    @ModifyExpressionValue(
            method = "processClickWindow",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemStack;areItemStacksEqual(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)Z"),
            require = 1)
    private boolean hodgepodge$rejectClientResult(boolean matches, @Share("reject") LocalBooleanRef reject) {
        return matches && !reject.get();
    }

    @Unique
    private static boolean hodgepodge$removeEmptyStacks(InventoryPlayer inventory) {
        boolean changed = false;
        final ItemStack[] stacks = inventory.mainInventory;
        for (int i = 0; i < stacks.length; i++) {
            if (stacks[i] != null && stacks[i].stackSize <= 0) {
                stacks[i] = null;
                changed = true;
            }
        }
        final ItemStack cursor = inventory.getItemStack();
        if (cursor != null && cursor.stackSize <= 0) {
            inventory.setItemStack(null);
            changed = true;
        }
        return changed;
    }
}
