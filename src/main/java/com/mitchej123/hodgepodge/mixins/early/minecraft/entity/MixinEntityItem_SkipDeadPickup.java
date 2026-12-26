package com.mitchej123.hodgepodge.mixins.early.minecraft.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityItem.class)
public abstract class MixinEntityItem_SkipDeadPickup extends Entity {

    // A hopper that takes the item only marks the entity as dead, its stack stays until the entity is removed
    @Inject(method = "onCollideWithPlayer", at = @At("HEAD"), cancellable = true, require = 1)
    private void hodgepodge$skipDeadItem(EntityPlayer player, CallbackInfo ci) {
        if (this.isDead) ci.cancel();
    }

    private MixinEntityItem_SkipDeadPickup(World world) {
        super(world);
    }
}
