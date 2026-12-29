package com.mitchej123.hodgepodge.mixins.early.minecraft.render;

import net.minecraft.client.renderer.Tessellator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.gtnewhorizon.gtnhlib.client.renderer.CapturingTessellator;
import com.mitchej123.hodgepodge.client.BottomFaceUV;

/** Flushes bottom faces before either draw implementation consumes the vertex buffer. */
@Mixin({ Tessellator.class, CapturingTessellator.class })
public abstract class MixinTessellator_FlushBottomFaces {

    @Inject(method = "draw", at = @At("HEAD"))
    private void hodgepodge$beforeDraw(CallbackInfoReturnable<Integer> cir) {
        ((BottomFaceUV.Buffer) this).hodgepodge$flushBottomFaces();
    }
}
