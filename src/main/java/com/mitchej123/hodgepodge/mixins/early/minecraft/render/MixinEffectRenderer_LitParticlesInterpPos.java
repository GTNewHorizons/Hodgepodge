package com.mitchej123.hodgepodge.mixins.early.minecraft.render;

import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EffectRenderer.class)
public class MixinEffectRenderer_LitParticlesInterpPos {

    @Inject(method = "renderLitParticles", at = @At("HEAD"), require = 1)
    private void hodgepodge$updateInterpPos(Entity entity, float partialTicks, CallbackInfo ci) {
        EntityFX.interpPosX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
        EntityFX.interpPosY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks;
        EntityFX.interpPosZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;
    }
}
