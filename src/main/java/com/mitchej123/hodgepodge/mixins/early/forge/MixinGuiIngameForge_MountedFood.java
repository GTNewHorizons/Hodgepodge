package com.mitchej123.hodgepodge.mixins.early.forge;

import net.minecraftforge.client.GuiIngameForge;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiIngameForge.class)
public class MixinGuiIngameForge_MountedFood {

    @Shadow(remap = false)
    public static boolean renderFood;

    @Shadow(remap = false)
    public static boolean renderHealthMount;

    @Inject(
            method = "renderGameOverlay",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraftforge/client/GuiIngameForge;renderFood:Z",
                    opcode = Opcodes.PUTSTATIC,
                    shift = At.Shift.AFTER,
                    remap = false))
    private void renderFood(CallbackInfo ci) {
        renderFood = !renderHealthMount;
    }
}
