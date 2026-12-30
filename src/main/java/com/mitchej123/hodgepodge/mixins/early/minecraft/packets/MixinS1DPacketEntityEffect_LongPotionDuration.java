package com.mitchej123.hodgepodge.mixins.early.minecraft.packets;

import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.potion.PotionEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.config.FixesConfig;
import com.mitchej123.hodgepodge.mixins.interfaces.S1DPacketEntityEffectExt;

@Mixin(S1DPacketEntityEffect.class)
public class MixinS1DPacketEntityEffect_LongPotionDuration implements S1DPacketEntityEffectExt {

    @Shadow
    private short field_149431_d;

    @Unique
    private int hp$duration;

    @Inject(method = "<init>(ILnet/minecraft/potion/PotionEffect;)V", at = @At("RETURN"))
    private void keepRealDuration(int entityId, PotionEffect effect, CallbackInfo ci) {
        this.hp$duration = FixesConfig.fixLongPotionDuration ? effect.getDuration() : this.field_149431_d;
    }

    /**
     * Only appended when the duration doesn't fit in the vanilla short, because vanilla's decoder kicks clients that
     * find unread bytes at the end of a packet.
     */
    @Inject(method = "writePacketData", at = @At("TAIL"))
    private void writeRealDuration(PacketBuffer data, CallbackInfo ci) {
        if (this.hp$duration > Short.MAX_VALUE) {
            data.writeInt(this.hp$duration);
        }
    }

    @Inject(method = "readPacketData", at = @At("TAIL"))
    private void readRealDuration(PacketBuffer data, CallbackInfo ci) {
        this.hp$duration = data.readableBytes() >= 4 ? data.readInt() : this.field_149431_d;
    }

    @Override
    public int hp$getDuration() {
        return this.hp$duration;
    }
}
