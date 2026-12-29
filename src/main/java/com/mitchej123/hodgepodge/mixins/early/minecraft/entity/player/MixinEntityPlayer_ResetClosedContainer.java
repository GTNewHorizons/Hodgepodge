package com.mitchej123.hodgepodge.mixins.early.minecraft.entity.player;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@code setDead} also runs when a player leaves a world to change dimension. It closes the open container but keeps it
 * as the player's open container, so it stays usable and is closed again later. Still needed for the mods that move
 * players without {@code transferPlayerToDimension}, like GraviSuite.
 */
@Mixin(EntityPlayer.class)
public class MixinEntityPlayer_ResetClosedContainer {

    @Shadow
    public Container inventoryContainer;

    @Shadow
    public Container openContainer;

    @Inject(method = "setDead", at = @At("TAIL"), require = 1)
    private void hodgepodge$resetClosedContainer(CallbackInfo ci) {
        this.openContainer = this.inventoryContainer;
    }
}
