package com.mitchej123.hodgepodge.mixins.early.minecraft.render;

import net.minecraft.client.renderer.entity.RenderPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(RenderPlayer.class)
public class MixinRenderPlayer_CapeSwing {

    @Unique
    private static final float MAX_CAPE_ANGLE = 75.0F;

    @Unique
    private static final float MAX_CAPE_TURN = 10.0F;

    @ModifyArg(
            method = "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V", ordinal = 0, remap = false),
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/entity/AbstractClientPlayer;getLocationCape()Lnet/minecraft/util/ResourceLocation;"),
                    to = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ModelBiped;renderCloak(F)V")),
            index = 0)
    private float hodgepodge$limitCapeAngle(float angle) {
        return Math.min(angle, MAX_CAPE_ANGLE);
    }

    @ModifyArg(
            method = "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V", ordinal = 1, remap = false),
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/entity/AbstractClientPlayer;getLocationCape()Lnet/minecraft/util/ResourceLocation;"),
                    to = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ModelBiped;renderCloak(F)V")),
            index = 0)
    private float hodgepodge$limitCapeRoll(float angle) {
        return Math.max(-MAX_CAPE_TURN, Math.min(angle, MAX_CAPE_TURN));
    }

    @ModifyArg(
            method = "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V", ordinal = 2, remap = false),
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/entity/AbstractClientPlayer;getLocationCape()Lnet/minecraft/util/ResourceLocation;"),
                    to = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ModelBiped;renderCloak(F)V")),
            index = 0)
    private float hodgepodge$limitCapeYaw(float angle) {
        return Math.max(-MAX_CAPE_TURN, Math.min(angle, MAX_CAPE_TURN));
    }
}
