package com.mitchej123.hodgepodge.mixins.interfaces;

import net.minecraft.item.crafting.IRecipe;

public interface InventoryCraftingExt {

    /** Last matched recipe if the grid layout is unchanged since it matched, else null. */
    IRecipe hodgepodge$getCachedRecipe();

    void hodgepodge$setCachedRecipe(IRecipe recipe);

    /** Defers onCraftMatrixChanged until the matching end call. */
    void hodgepodge$beginBatch();

    void hodgepodge$endBatch();
}
