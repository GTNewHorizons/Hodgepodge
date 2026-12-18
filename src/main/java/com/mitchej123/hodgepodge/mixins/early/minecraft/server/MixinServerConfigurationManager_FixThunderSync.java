package com.mitchej123.hodgepodge.mixins.early.minecraft.server;

import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerConfigurationManager.class)
public class MixinServerConfigurationManager_FixThunderSync {

    @Redirect(
            method = "updateTimeAndWeatherForPlayer",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldServer;getWeightedThunderStrength(F)F"))
    private float hodgepodge$sendRawThunderStrength(WorldServer world, float partialTicks) {
        return world.thunderingStrength;
    }
}
