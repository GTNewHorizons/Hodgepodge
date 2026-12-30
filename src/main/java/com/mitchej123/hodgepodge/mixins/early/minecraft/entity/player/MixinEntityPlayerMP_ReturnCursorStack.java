package com.mitchej123.hodgepodge.mixins.early.minecraft.entity.player;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mitchej123.hodgepodge.HodgepodgeEventHandler;
import com.mitchej123.hodgepodge.config.TweaksConfig;

@Mixin(EntityPlayerMP.class)
public abstract class MixinEntityPlayerMP_ReturnCursorStack {

    @Unique
    private boolean hodgepodge$itemsDropped;

    // Items returned after the inventory has dropped would vanish on respawn.
    @Inject(method = "onDeath", at = @At("TAIL"), require = 1)
    private void hodgepodge$stopReturningItems(DamageSource source, CallbackInfo ci) {
        EntityPlayerMP player = (EntityPlayerMP) (Object) this;
        if (player.worldObj.getGameRules().getGameRuleBooleanValue("keepInventory")) return;
        this.hodgepodge$itemsDropped = true;
        HodgepodgeEventHandler.closingContainers.remove(player);
    }

    @WrapMethod(method = "closeContainer")
    private void hodgepodge$returnAndSyncInventory(Operation<Void> original) {
        EntityPlayerMP player = (EntityPlayerMP) (Object) this;
        boolean dead = this.hodgepodge$itemsDropped && player.getHealth() <= 0.0F;
        if (!TweaksConfig.avoidDroppingItemsWhenClosing || dead) {
            original.call();
            return;
        }

        HodgepodgeEventHandler.closingContainers.put(player, false);
        boolean synchronize;
        try {
            original.call();
        } finally {
            synchronize = Boolean.TRUE.equals(HodgepodgeEventHandler.closingContainers.remove(player));
        }
        if (synchronize) {
            player.sendContainerToPlayer(player.inventoryContainer);
        }
    }
}
