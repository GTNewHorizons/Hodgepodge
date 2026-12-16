package com.mitchej123.hodgepodge.mixins.early.minecraft.entity;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface AccessorEntity_ForgeData {

    @Accessor(value = "customEntityData", remap = false)
    NBTTagCompound hp$getCustomEntityData();
}
