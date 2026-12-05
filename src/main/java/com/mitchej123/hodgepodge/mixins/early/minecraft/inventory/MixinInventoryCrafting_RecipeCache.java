package com.mitchej123.hodgepodge.mixins.early.minecraft.inventory;

import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mitchej123.hodgepodge.mixins.interfaces.InventoryCraftingExt;

@Mixin(InventoryCrafting.class)
public abstract class MixinInventoryCrafting_RecipeCache implements IInventory, InventoryCraftingExt {

    @Shadow
    private Container eventHandler;

    @Unique
    private IRecipe hodgepodge$lastRecipe;
    @Unique
    private int hodgepodge$lastRecipeIndex;
    // Grid snapshot at last match, arrays reused across matches
    @Unique
    private Item[] hodgepodge$lastItems;
    @Unique
    private int[] hodgepodge$lastMeta;
    @Unique
    private NBTTagCompound[] hodgepodge$lastTags;
    @Unique
    private boolean hodgepodge$batching;
    @Unique
    private boolean hodgepodge$batchDirty;

    @Override
    public IRecipe hodgepodge$getCachedRecipe() {
        if (hodgepodge$lastRecipe == null) return null;
        final Item[] items = hodgepodge$lastItems;
        final int size = getSizeInventory();
        if (items.length != size) return null;
        for (int i = 0; i < size; i++) {
            final ItemStack stack = getStackInSlot(i);
            if (stack == null) {
                if (items[i] != null) return null;
                continue;
            }
            // Same item, meta and NBT; stack size ignored
            if (stack.getItem() != items[i] || stack.getItemDamage() != hodgepodge$lastMeta[i]) return null;
            final NBTTagCompound tag = stack.getTagCompound();
            final NBTTagCompound lastTag = hodgepodge$lastTags[i];
            if (tag == null ? lastTag != null : !tag.equals(lastTag)) return null;
        }
        return hodgepodge$lastRecipe;
    }

    @Override
    public int hodgepodge$getCachedRecipeIndex() {
        return hodgepodge$lastRecipeIndex;
    }

    @Override
    public void hodgepodge$setCachedRecipe(IRecipe recipe, int index) {
        final int size = getSizeInventory();
        if (hodgepodge$lastItems == null || hodgepodge$lastItems.length != size) {
            hodgepodge$lastItems = new Item[size];
            hodgepodge$lastMeta = new int[size];
            hodgepodge$lastTags = new NBTTagCompound[size];
        }
        for (int i = 0; i < size; i++) {
            final ItemStack stack = getStackInSlot(i);
            if (stack == null) {
                hodgepodge$lastItems[i] = null;
                hodgepodge$lastTags[i] = null;
                continue;
            }
            hodgepodge$lastItems[i] = stack.getItem();
            hodgepodge$lastMeta[i] = stack.getItemDamage();
            final NBTTagCompound tag = stack.getTagCompound();
            final NBTTagCompound lastTag = hodgepodge$lastTags[i];
            // Copy only when changed, tags are mutable
            if (tag == null) hodgepodge$lastTags[i] = null;
            else if (!tag.equals(lastTag)) hodgepodge$lastTags[i] = (NBTTagCompound) tag.copy();
        }
        hodgepodge$lastRecipe = recipe;
        hodgepodge$lastRecipeIndex = index;
    }

    @Override
    public void hodgepodge$beginBatch() {
        hodgepodge$batching = true;
    }

    @Override
    public void hodgepodge$endBatch() {
        hodgepodge$batching = false;
        if (!hodgepodge$batchDirty) return;
        hodgepodge$batchDirty = false;
        if (eventHandler != null) eventHandler.onCraftMatrixChanged(this);
    }

    @Redirect(
            method = { "decrStackSize", "setInventorySlotContents" },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/inventory/Container;onCraftMatrixChanged(Lnet/minecraft/inventory/IInventory;)V"))
    private void hodgepodge$deferMatrixChanged(Container container, IInventory inv) {
        if (hodgepodge$batching) {
            hodgepodge$batchDirty = true;
            return;
        }
        container.onCraftMatrixChanged(inv);
    }
}
