package com.mitchej123.hodgepodge.mixins.early.minecraft.server;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ServerConfigurationManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.mixins.interfaces.EntityPlayerMPExt_CloseWindows;

@Mixin(MinecraftServer.class)
public class MixinMinecraftServer_CloseWindows {

    @Shadow
    private ServerConfigurationManager serverConfigManager;

    // Players still online when the server stops never go through playerLoggedOut.
    @Inject(
            method = "stopServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/management/ServerConfigurationManager;saveAllPlayerData()V"),
            require = 1)
    private void hodgepodge$closeWindowsBeforeSave(CallbackInfo ci) {
        final List<EntityPlayerMP> players = new ArrayList<>(this.serverConfigManager.playerEntityList);
        // Closing a window can also hurt the players nearby.
        for (EntityPlayerMP player : players) {
            ((EntityPlayerMPExt_CloseWindows) player).hodgepodge$setIgnoreDamage(true);
        }
        for (EntityPlayerMP player : players) {
            ((EntityPlayerMPExt_CloseWindows) player).hodgepodge$closeWindows();
        }
    }
}
