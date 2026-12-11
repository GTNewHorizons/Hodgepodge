package com.mitchej123.hodgepodge.mixins.interfaces;

import net.minecraft.item.crafting.IRecipe;

public interface InventoryCraftingExt {

    /** Last matched recipe if the grid layout is unchanged since it matched, else null. */
    IRecipe hodgepodge$getCachedRecipe();

    /** Recipe list index of the cached recipe. */
    int hodgepodge$getCachedRecipeIndex();

    void hodgepodge$setCachedRecipe(IRecipe recipe, int index);

    /** Defers onCraftMatrixChanged until the matching end call. */
    void hodgepodge$beginBatch();

    void hodgepodge$endBatch();
}
