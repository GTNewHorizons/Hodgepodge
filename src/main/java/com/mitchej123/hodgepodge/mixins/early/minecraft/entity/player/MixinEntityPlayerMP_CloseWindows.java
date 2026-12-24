package com.mitchej123.hodgepodge.mixins.early.minecraft.entity.player;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mitchej123.hodgepodge.Common;
import com.mitchej123.hodgepodge.mixins.interfaces.EntityPlayerMPExt_CloseWindows;
import com.mojang.authlib.GameProfile;

@Mixin(EntityPlayerMP.class)
public abstract class MixinEntityPlayerMP_CloseWindows extends EntityPlayer implements EntityPlayerMPExt_CloseWindows {

    @Unique
    private boolean hodgepodge$ignoreDamage;

    @Unique
    private boolean hodgepodge$closing;

    private MixinEntityPlayerMP_CloseWindows(World world, GameProfile profile) {
        super(world, profile);
    }

    @Shadow
    public abstract void closeContainer();

    @Override
    public void hodgepodge$closeWindows() {
        this.hodgepodge$ignoreDamage = true;
        try {
            // The personal crafting grid can still hold items while another window is open.
            if (this.openContainer != this.inventoryContainer) hodgepodge$closeWindow();
            hodgepodge$closeWindow();
        } finally {
            this.hodgepodge$ignoreDamage = false;
        }
    }

    @Unique
    private void hodgepodge$closeWindow() {
        try {
            if (this.openContainer != this.inventoryContainer) {
                this.closeScreen();
            } else {
                this.closeContainer();
            }
        } catch (RuntimeException | Error e) {
            Common.log.error("Failed to close a window of {}", this.getCommandSenderName(), e);
        } finally {
            // Leaving the world closes the open window again, which must not repeat a failed close.
            this.openContainer = this.inventoryContainer;
        }
    }

    @WrapMethod(method = "closeContainer")
    private void hodgepodge$trackClosing(Operation<Void> original) {
        final boolean wasClosing = this.hodgepodge$closing;
        this.hodgepodge$closing = true;
        try {
            original.call();
        } finally {
            this.hodgepodge$closing = wasClosing;
        }
    }

    // Closing can toss an item that kills its owner. The grave is placed a tick later, too late if the server stops.
    @Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$ignoreDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (this.hodgepodge$ignoreDamage) cir.setReturnValue(false);
    }

    // At HEAD because LivingDeathEvent listeners can already copy the inventory.
    @Inject(method = "onDeath", at = @At("HEAD"))
    private void hodgepodge$closeWindowsBeforeDrops(DamageSource source, CallbackInfo ci) {
        // When a window kills its owner while closing (setDead also closes it), closing it again could toss items
        // twice.
        if (!this.hodgepodge$closing && !this.isDead) hodgepodge$closeWindows();
    }
}
