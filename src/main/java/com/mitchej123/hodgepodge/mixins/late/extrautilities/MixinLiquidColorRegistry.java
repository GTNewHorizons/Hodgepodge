package com.mitchej123.hodgepodge.mixins.late.extrautilities;

import java.io.IOException;
import java.util.Map;

import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.rwtema.extrautils.texture.LiquidColorRegistry;

@Mixin(value = LiquidColorRegistry.class, remap = false)
public abstract class MixinLiquidColorRegistry {

    @Shadow
    public static Map<IIcon, Integer> m;

    @Shadow
    public static Integer readIconCol(String s) throws IOException {
        throw new AbstractMethodError();
    }

    @Inject(method = "getIconColor", at = @At("HEAD"), cancellable = true)
    private static void hodgepodge$fixIconColorCache(IIcon icon, int defaultColor,
            CallbackInfoReturnable<Integer> cir) {
        if (icon == null) {
            cir.setReturnValue(defaultColor);
            return;
        }

        boolean cached;
        Integer col;
        synchronized (m) {
            cached = m.containsKey(icon);
            col = cached ? m.get(icon) : null;
        }

        if (!cached) {
            try {
                col = readIconCol(icon.getIconName());
            } catch (IOException e) {
                col = null;
            }
            synchronized (m) {
                m.put(icon, col);
            }
        }

        if (col == null) {
            cir.setReturnValue(defaultColor);
            return;
        }

        int baseCol = col;
        float r = ((baseCol >> 16 & 255) / 255.0F) * ((defaultColor >> 16 & 255) / 255.0F);
        float g = ((baseCol >> 8 & 255) / 255.0F) * ((defaultColor >> 8 & 255) / 255.0F);
        float b = ((baseCol & 255) / 255.0F) * ((defaultColor & 255) / 255.0F);
        cir.setReturnValue(((int) (r * 255.0F) << 16) | ((int) (g * 255.0F) << 8) | (int) (b * 255.0F));
    }
}
