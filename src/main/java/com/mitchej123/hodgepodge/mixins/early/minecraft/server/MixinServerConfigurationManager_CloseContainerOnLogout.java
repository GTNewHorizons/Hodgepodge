package com.mitchej123.hodgepodge.mixins.early.minecraft.server;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.ServerConfigurationManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.util.ContainerCloser;

@Mixin(ServerConfigurationManager.class)
public class MixinServerConfigurationManager_CloseContainerOnLogout {

    @Inject(method = "playerLoggedOut", at = @At("HEAD"))
    private void hodgepodge$closeContainer(EntityPlayerMP player, CallbackInfo ci) {
        ContainerCloser.close(player);
    }
}
