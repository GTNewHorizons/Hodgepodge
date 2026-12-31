package com.mitchej123.hodgepodge.mixins.early.minecraft.fastload;

import net.minecraft.entity.player.EntityPlayerMP;

import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.util.ChunkPosUtil;

@Mixin(EntityPlayerMP.class)
public class MixinEntityPlayerMP_ChunkSendOrder {

    // Run before fastChunkHandling can replace the vanilla sender at this same field access
    @Dynamic("localOnUpdate is added by Player-API")
    @SuppressWarnings("target")
    @Inject(
            method = { "onUpdate()V", "localOnUpdate()V" },
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/player/EntityPlayerMP;loadedChunks:Ljava/util/List;",
                    shift = At.Shift.BEFORE,
                    ordinal = 0),
            order = 900)
    private void hodgepodge$prioritizeNearbyChunks(CallbackInfo ci) {
        EntityPlayerMP player = (EntityPlayerMP) (Object) this;
        ChunkPosUtil.sortByDistance(player.loadedChunks, player.posX, player.posZ);
    }
}
