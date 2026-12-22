package com.mitchej123.hodgepodge.mixins.early.minecraft.server;

import java.util.ArrayList;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ServerConfigurationManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mitchej123.hodgepodge.util.ContainerCloser;

@Mixin(MinecraftServer.class)
public class MixinMinecraftServer_CloseContainersOnStop {

    @WrapOperation(
            method = "stopServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/management/ServerConfigurationManager;saveAllPlayerData()V"))
    private void hodgepodge$closeContainers(ServerConfigurationManager manager, Operation<Void> original) {
        // A shutdown hook can run this while the server thread still changes the list
        for (EntityPlayerMP player : new ArrayList<>(manager.playerEntityList)) {
            ContainerCloser.close(player);
        }
        original.call(manager);
    }
}
