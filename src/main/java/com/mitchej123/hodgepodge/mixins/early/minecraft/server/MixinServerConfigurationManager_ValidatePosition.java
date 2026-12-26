package com.mitchej123.hodgepodge.mixins.early.minecraft.server;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraftforge.common.util.Constants.NBT;

import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(ServerConfigurationManager.class)
public class MixinServerConfigurationManager_ValidatePosition {

    @Shadow
    @Final
    private static Logger logger;

    /** A new player is created at the overworld spawn. Keep them there if the saved position can't be used. */
    @WrapMethod(method = "readPlayerDataFromFile", require = 1)
    private NBTTagCompound hodgepodge$validateSavedPosition(EntityPlayerMP player, Operation<NBTTagCompound> original) {
        final int dimension = player.dimension;
        final double x = player.posX;
        final double y = player.posY;
        final double z = player.posZ;

        final NBTTagCompound tag = original.call(player);
        if (tag == null) return null;

        if (!hodgepodge$isFinite(tag, "Motion")) {
            player.motionX = player.motionY = player.motionZ = 0.0D;
        }
        if (!hodgepodge$isFinite(tag, "Rotation")) {
            player.prevRotationYaw = player.rotationYaw = 0.0F;
            player.prevRotationPitch = player.rotationPitch = 0.0F;
        }
        final boolean validPosition = hodgepodge$isFinite(tag, "Pos");
        if (!validPosition) {
            logger.warn("Resetting the invalid saved position of {}", player.getCommandSenderName());
            player.dimension = dimension;
            player.setLocationAndAngles(x, y, z, player.rotationYaw, player.rotationPitch);
        }
        // The player is moved to their saved mount right after login
        final NBTTagCompound mount = tag.getCompoundTag("Riding");
        if (!validPosition || !hodgepodge$isFinite(mount, "Pos")) {
            final NBTTagList position = new NBTTagList();
            position.appendTag(new NBTTagDouble(player.posX));
            position.appendTag(new NBTTagDouble(player.posY));
            position.appendTag(new NBTTagDouble(player.posZ));
            mount.setTag("Pos", position);
            mount.setInteger("Dimension", player.dimension);
        }
        // Missing lists are read as 0
        if (!hodgepodge$isFinite(mount, "Motion")) mount.removeTag("Motion");
        if (!hodgepodge$isFinite(mount, "Rotation")) mount.removeTag("Rotation");
        return tag;
    }

    /** Forge tells the client which dimension to load from this tag, before the player data is read. */
    @ModifyReturnValue(method = "getPlayerNBT", at = @At("RETURN"), remap = false, require = 1)
    private NBTTagCompound hodgepodge$validateSavedDimension(NBTTagCompound tag, EntityPlayerMP player) {
        if (tag != null && !hodgepodge$isFinite(tag, "Pos")) {
            tag.setInteger("Dimension", player.dimension);
        }
        return tag;
    }

    @Unique
    private static boolean hodgepodge$isFinite(NBTTagCompound tag, String key) {
        final NBTTagList doubles = tag.getTagList(key, NBT.TAG_DOUBLE);
        for (int i = 0; i < doubles.tagCount(); i++) {
            if (!Double.isFinite(doubles.func_150309_d(i))) return false;
        }
        final NBTTagList floats = tag.getTagList(key, NBT.TAG_FLOAT);
        for (int i = 0; i < floats.tagCount(); i++) {
            if (!Float.isFinite(floats.func_150308_e(i))) return false;
        }
        return true;
    }
}
