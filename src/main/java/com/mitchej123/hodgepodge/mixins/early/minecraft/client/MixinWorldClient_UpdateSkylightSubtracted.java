package com.mitchej123.hodgepodge.mixins.early.minecraft.client;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldClient.class)
public class MixinWorldClient_UpdateSkylightSubtracted {

    @Inject(method = "tick", at = @At("TAIL"))
    private void hodgepodge$updateSkylightSubtracted(CallbackInfo ci) {
        final World world = (World) (Object) this;
        final int newSkylightSubtracted = world.calculateSkylightSubtracted(1.0F);
        if (newSkylightSubtracted != world.skylightSubtracted) {
            world.skylightSubtracted = newSkylightSubtracted;
        }
    }
}
