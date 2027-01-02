package com.mitchej123.hodgepodge.mixins.early.minecraft.gui;

import net.minecraft.client.gui.GuiTextField;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Vanilla computes the room left for inserted text as {@code maxStringLength - text.length() - (start - selectionEnd)}.
 * That only counts the selected text as freed when the selection was made towards the end of the field. After Ctrl+A or
 * Shift+Home the selection is ignored, so pasting over it gets cut short (e.g. only 16 chars fit over "Minecraft
 * Server" in the 32 char server name field). 1.8 fixed this by subtracting {@code (start - end)} instead.
 */
@Mixin(GuiTextField.class)
public abstract class MixinGuiTextField_FixWriteLength {

    @Shadow
    private String text;
    @Shadow
    private int maxStringLength;
    @Shadow
    private int cursorPosition;
    @Shadow
    private int selectionEnd;

    // Only the first store sets the available space. A later store sets how far the caret moves.
    @ModifyVariable(method = "writeText", at = @At(value = "STORE", ordinal = 0), ordinal = 2)
    private int hodgepodge$countSelectionAsFree(int room) {
        return this.maxStringLength - this.text.length() + Math.abs(this.cursorPosition - this.selectionEnd);
    }
}
