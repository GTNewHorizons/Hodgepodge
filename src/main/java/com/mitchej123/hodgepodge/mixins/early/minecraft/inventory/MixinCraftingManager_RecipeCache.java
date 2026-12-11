package com.mitchej123.hodgepodge.mixins.early.minecraft.inventory;

import java.util.List;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mitchej123.hodgepodge.mixins.interfaces.InventoryCraftingExt;

@Mixin(CraftingManager.class)
public class MixinCraftingManager_RecipeCache {

    @Unique
    private static final String hodgepodge$MATCHES = "Lnet/minecraft/item/crafting/IRecipe;matches"
            + "(Lnet/minecraft/inventory/InventoryCrafting;Lnet/minecraft/world/World;)Z";

    @Shadow
    @Final
    private List<IRecipe> recipes;

    // Runs after the tool repair check, before the recipe list scan
    @Inject(
            method = "findMatchingRecipe",
            at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0),
            cancellable = true)
    private void hodgepodge$tryCachedRecipe(InventoryCrafting inv, World world, CallbackInfoReturnable<ItemStack> cir) {
        if (!(inv instanceof InventoryCraftingExt ext)) return;
        final IRecipe cached = ext.hodgepodge$getCachedRecipe();
        if (cached == null) return;
        // Recipe must still be at its list index, else the list changed since it was cached
        final int index = ext.hodgepodge$getCachedRecipeIndex();
        if (index >= recipes.size() || recipes.get(index) != cached) return;
        if (cached.matches(inv, world)) cir.setReturnValue(cached.getCraftingResult(inv));
    }

    @ModifyExpressionValue(method = "findMatchingRecipe", at = @At(value = "INVOKE", target = hodgepodge$MATCHES))
    private boolean hodgepodge$cacheMatch(boolean matches, @Local IRecipe recipe, @Local(ordinal = 1) int index,
            @Local(argsOnly = true) InventoryCrafting inv) {
        if (matches && inv instanceof InventoryCraftingExt ext) ext.hodgepodge$setCachedRecipe(recipe, index);
        return matches;
    }
}
