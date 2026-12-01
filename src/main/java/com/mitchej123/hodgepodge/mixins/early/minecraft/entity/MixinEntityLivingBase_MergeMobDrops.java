package com.mitchej123.hodgepodge.mixins.early.minecraft.entity;

import java.util.ArrayList;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mitchej123.hodgepodge.Compat;
import com.mitchej123.hodgepodge.compat.AvaritiaCompat;
import com.mitchej123.hodgepodge.config.SpeedupsConfig;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_MergeMobDrops extends MixinEntity_MergeMobDrops {

    @WrapOperation(
            method = "onDeath",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/common/ForgeHooks;onLivingDrops(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/util/DamageSource;Ljava/util/ArrayList;IZI)Z",
                    remap = false))
    private boolean cacheEventDrops(EntityLivingBase entity, DamageSource source, ArrayList<EntityItem> drops,
            int lootingLevel, boolean recentlyHit, int specialDropValue, Operation<Boolean> original) {
        final ArrayList<EntityItem> eventDrops = new ArrayList<>();
        this.hp$eventDrops = eventDrops;
        final boolean canceled;
        try {
            canceled = original.call(entity, source, drops, lootingLevel, recentlyHit, specialDropValue);
        } finally {
            this.hp$eventDrops = null;
        }
        if (Compat.isAvaritiaPresent() && SpeedupsConfig.mobsDropClusters) {
            int stacksToDrop = 0;
            if (!canceled) stacksToDrop += this.capturedDrops.size();
            stacksToDrop += eventDrops.size();
            if (stacksToDrop >= SpeedupsConfig.mobsDropClustersThreshold) {
                if (!canceled) eventDrops.addAll(this.capturedDrops);
                AvaritiaCompat.dropAsClusters(entity, eventDrops);
                return true;
            }
        }
        for (final EntityItem item : eventDrops) {
            this.worldObj.spawnEntityInWorld(item);
        }
        return canceled;
    }

}
