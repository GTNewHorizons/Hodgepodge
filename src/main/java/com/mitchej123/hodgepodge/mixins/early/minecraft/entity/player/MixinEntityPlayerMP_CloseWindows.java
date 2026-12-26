package com.mitchej123.hodgepodge.mixins.early.minecraft.entity.player;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.server.S2EPacketCloseWindow;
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

    @Unique
    private boolean hodgepodge$clicking;

    @Shadow
    public NetHandlerPlayServer playerNetServerHandler;

    private MixinEntityPlayerMP_CloseWindows(World world, GameProfile profile) {
        super(world, profile);
    }

    @Shadow
    public abstract void closeContainer();

    @Override
    public void hodgepodge$closeWindows() {
        final boolean wasIgnoringDamage = this.hodgepodge$ignoreDamage;
        this.hodgepodge$ignoreDamage = true;
        try {
            // The personal crafting grid can still hold items while another window is open.
            if (this.openContainer != this.inventoryContainer) hodgepodge$closeWindow();
            hodgepodge$closeWindow();
        } finally {
            this.hodgepodge$ignoreDamage = wasIgnoringDamage;
        }
    }

    @Override
    public void hodgepodge$setIgnoreDamage(boolean ignore) {
        this.hodgepodge$ignoreDamage = ignore;
    }

    @Override
    public void hodgepodge$setClicking(boolean clicking) {
        this.hodgepodge$clicking = clicking;
    }

    @Unique
    private void hodgepodge$closeWindow() {
        // Not closeScreen(), which would skip the close if sending the packet fails.
        if (this.openContainer != this.inventoryContainer) {
            try {
                this.playerNetServerHandler.sendPacket(new S2EPacketCloseWindow(this.openContainer.windowId));
            } catch (RuntimeException e) {
                Common.log.warn("Failed to tell {} to close a window", this.getCommandSenderName(), e);
            }
        }
        try {
            this.closeContainer();
        } catch (RuntimeException | Error e) {
            Common.log.error("Failed to close a window of {}", this.getCommandSenderName(), e);
        } finally {
            // Leaving the world closes the open window again, which must not repeat a failed close.
            this.openContainer = this.inventoryContainer;
        }
    }

    @WrapMethod(method = "closeContainer", require = 1)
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
    @Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true, require = 1)
    private void hodgepodge$ignoreDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (this.hodgepodge$ignoreDamage) cir.setReturnValue(false);
    }

    // At HEAD because LivingDeathEvent listeners can already copy the inventory.
    @Inject(method = "onDeath", at = @At("HEAD"), require = 1)
    private void hodgepodge$closeWindowsBeforeDrops(DamageSource source, CallbackInfo ci) {
        // A close or click can toss an item that kills the player. It is still using the window's items, so closing
        // here could toss them twice or break the click. setDead also closes the window.
        if (!this.hodgepodge$closing && !this.hodgepodge$clicking && !this.isDead) hodgepodge$closeWindows();
    }
}
