package com.mitchej123.hodgepodge.mixins.early.minecraft.server;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.world.Teleporter;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.mixins.interfaces.EntityPlayerMPExt_CloseWindows;

@Mixin(ServerConfigurationManager.class)
public class MixinServerConfigurationManager_CloseWindows {

    // Vanilla closes them after the save, when the player is removed from the world.
    // Not before the event, as its listeners can still need the open window (VendingMachine frees the machine there).
    @Inject(
            method = "playerLoggedOut",
            at = @At(
                    value = "INVOKE",
                    target = "Lcpw/mods/fml/common/FMLCommonHandler;firePlayerLoggedOut(Lnet/minecraft/entity/player/EntityPlayer;)V",
                    shift = At.Shift.AFTER,
                    remap = false),
            require = 1)
    private void hodgepodge$closeWindowsBeforeSave(EntityPlayerMP player, CallbackInfo ci) {
        ((EntityPlayerMPExt_CloseWindows) player).hodgepodge$closeWindows();
    }

    // Leaving the world also closes them, but would drop their items in the old dimension.
    @Inject(
            method = "transferPlayerToDimension(Lnet/minecraft/entity/player/EntityPlayerMP;ILnet/minecraft/world/Teleporter;)V",
            at = @At("HEAD"),
            remap = false,
            require = 1)
    private void hodgepodge$closeWindowsBeforeDimensionChange(EntityPlayerMP player, int dimension,
            Teleporter teleporter, CallbackInfo ci) {
        ((EntityPlayerMPExt_CloseWindows) player).hodgepodge$closeWindows();
    }
}
