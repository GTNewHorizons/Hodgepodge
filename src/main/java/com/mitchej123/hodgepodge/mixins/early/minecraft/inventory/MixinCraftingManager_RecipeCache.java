package com.mitchej123.hodgepodge.mixins.early.minecraft.inventory;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mitchej123.hodgepodge.mixins.interfaces.InventoryCraftingExt;

@Mixin(CraftingManager.class)
public class MixinCraftingManager_RecipeCache {

    // Runs after the tool repair check, before the recipe list scan
    @Inject(
            method = "findMatchingRecipe",
            at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0),
            cancellable = true)
    private void hodgepodge$tryCachedRecipe(InventoryCrafting inv, World world, CallbackInfoReturnable<ItemStack> cir) {
        final IRecipe cached = ((InventoryCraftingExt) inv).hodgepodge$getCachedRecipe();
        if (cached != null && cached.matches(inv, world)) {
            cir.setReturnValue(cached.getCraftingResult(inv));
        }
    }

    @ModifyExpressionValue(
            method = "findMatchingRecipe",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/crafting/IRecipe;matches(Lnet/minecraft/inventory/InventoryCrafting;Lnet/minecraft/world/World;)Z"))
    private boolean hodgepodge$cacheMatch(boolean matches, @Local IRecipe recipe,
            @Local(argsOnly = true) InventoryCrafting inv) {
        if (matches) ((InventoryCraftingExt) inv).hodgepodge$setCachedRecipe(recipe);
        return matches;
    }
}
