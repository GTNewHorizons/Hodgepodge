package com.mitchej123.hodgepodge.mixins.early.minecraft.server;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.ServerConfigurationManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.mixins.interfaces.EntityPlayerMPExt_CloseWindows;

@Mixin(ServerConfigurationManager.class)
public class MixinServerConfigurationManager_CloseWindows {

    // Vanilla closes them after the save, when the player is removed from the world.
    @Inject(method = "playerLoggedOut", at = @At("HEAD"))
    private void hodgepodge$closeWindowsBeforeSave(EntityPlayerMP player, CallbackInfo ci) {
        ((EntityPlayerMPExt_CloseWindows) player).hodgepodge$closeWindows();
    }
}
