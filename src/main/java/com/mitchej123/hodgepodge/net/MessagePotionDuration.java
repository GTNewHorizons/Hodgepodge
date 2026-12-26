package com.mitchej123.hodgepodge.net;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.PacketBuffer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import com.gtnewhorizon.gtnhlib.network.base.IPacket;
import com.mitchej123.hodgepodge.mixins.early.minecraft.potion.PotionEffectAccessor;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Carries the real duration of a potion effect, which S1DPacketEntityEffect truncates to a short (32767 ticks, about 27
 * minutes). Sent right after the vanilla packet, so it always arrives after the effect it corrects.
 */
public class MessagePotionDuration implements IPacket {

    public int entityId;
    public int potionId;
    public int duration;

    public MessagePotionDuration(int entityId, int potionId, int duration) {
        this.entityId = entityId;
        this.potionId = potionId;
        this.duration = duration;
    }

    public MessagePotionDuration() {}

    @Override
    public void decode(PacketBuffer buf) {
        this.entityId = buf.readInt();
        this.potionId = buf.readInt();
        this.duration = buf.readInt();
    }

    @Override
    public void encode(PacketBuffer buf) {
        buf.writeInt(this.entityId);
        buf.writeInt(this.potionId);
        buf.writeInt(this.duration);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IPacket executeClient(NetHandlerPlayClient handler) {
        if (Minecraft.getMinecraft().theWorld == null) return null;
        if (this.potionId < 0 || this.potionId >= Potion.potionTypes.length) return null;
        final Potion potion = Potion.potionTypes[this.potionId];
        if (potion == null) return null;

        final Entity entity = Minecraft.getMinecraft().theWorld.getEntityByID(this.entityId);
        if (!(entity instanceof EntityLivingBase)) return null;

        final PotionEffect effect = ((EntityLivingBase) entity).getActivePotionEffect(potion);
        if (effect == null) return null;

        ((PotionEffectAccessor) effect).setDuration(this.duration);
        effect.setPotionDurationMax(false);

        return null;
    }
}
