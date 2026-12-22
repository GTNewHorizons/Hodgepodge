package com.mitchej123.hodgepodge.mixins.early.minecraft.entity.player;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.util.ContainerCloser;

@Mixin(EntityPlayerMP.class)
public class MixinEntityPlayerMP_CloseContainerOnDeath {

    // Runs once the death can no longer be canceled and before the inventory is dropped
    @Inject(
            method = "onDeath",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/MinecraftServer;getConfigurationManager()Lnet/minecraft/server/management/ServerConfigurationManager;",
                    ordinal = 0))
    private void hodgepodge$closeContainer(DamageSource source, CallbackInfo ci) {
        ContainerCloser.close((EntityPlayerMP) (Object) this);
    }
}
