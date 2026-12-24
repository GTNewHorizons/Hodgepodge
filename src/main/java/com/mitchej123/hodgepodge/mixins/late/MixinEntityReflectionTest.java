package com.mitchej123.hodgepodge.mixins.late;

import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.emoniph.witchery.entity.EntityReflection;
import com.emoniph.witchery.infusion.infusions.symbols.SymbolEffect;

@Mixin(value = EntityReflection.class, remap = false)
public class MixinEntityReflectionTest {

    @Inject(
            method = "castSpell",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;playAuxSFXAtEntity(Lnet/minecraft/entity/player/EntityPlayer;IIIII)V"))
    private void test(EntityLivingBase targetEntity, float par2, SymbolEffect spell, CallbackInfo ci) {

    }
}
