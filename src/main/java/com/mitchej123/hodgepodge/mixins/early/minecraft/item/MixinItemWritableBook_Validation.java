package com.mitchej123.hodgepodge.mixins.early.minecraft.item;

import net.minecraft.item.ItemWritableBook;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemWritableBook.class)
public class MixinItemWritableBook_Validation {

    // Same limit as GuiScreenBook.addNewPage
    @Unique
    private static final int hodgepodge$MAX_PAGES = 50;

    @Inject(method = "func_150930_a", at = @At("HEAD"), cancellable = true)
    private static void hodgepodge$validateBook(NBTTagCompound tag, CallbackInfoReturnable<Boolean> cir) {
        if (tag != null && tag.getTagList("pages", 8).tagCount() > hodgepodge$MAX_PAGES) {
            cir.setReturnValue(false);
        }
    }
}
