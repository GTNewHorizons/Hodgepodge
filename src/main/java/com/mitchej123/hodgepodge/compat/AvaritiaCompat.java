package com.mitchej123.hodgepodge.compat;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.mitchej123.hodgepodge.mixins.early.minecraft.entity.AccessorEntity_ForgeData;

import fox.spiteful.avaritia.items.ItemMatterCluster;

public final class AvaritiaCompat {

    private AvaritiaCompat() {}

    public static void dropAsClusters(Entity entity, List<EntityItem> drops) {
        final List<ItemStack> stacks = new ArrayList<>(drops.size());
        for (final EntityItem drop : drops) {
            if (drop.isDead) continue;
            final ItemStack stack = drop.getEntityItem();
            if (stack.getItem() != null && stack.stackSize > 0) {
                if (isEntityItemSpecial(entity, drop, stack)) {
                    entity.worldObj.spawnEntityInWorld(drop);
                } else {
                    stacks.add(stack);
                }
            }
        }
        for (final ItemStack cluster : ItemMatterCluster.makeClusters(stacks)) {
            final EntityItem entityItem = new EntityItem(
                    entity.worldObj,
                    entity.posX,
                    entity.posY,
                    entity.posZ,
                    cluster);
            entityItem.delayBeforeCanPickup = 10;
            entity.worldObj.spawnEntityInWorld(entityItem);
        }
    }

    /**
     * Returns true if the EntityItem has any custom property that makes it different from what a "default" drop made by
     * {@link net.minecraft.entity.Entity#entityDropItem(ItemStack, float)} would create.
     */
    private static boolean isEntityItemSpecial(Entity entity, EntityItem drop, ItemStack stack) {
        assert stack.getItem() != null;
        return drop.getClass() != EntityItem.class || stack.getItem().hasCustomEntity(stack)
                || drop.delayBeforeCanPickup > 10
                || drop.func_145798_i() != null // owner
                || drop.func_145800_j() != null // thrower
                || drop.posX != entity.posX
                || drop.posY != entity.posY
                || drop.posZ != entity.posZ
                || hasForgeData(drop);
    }

    private static boolean hasForgeData(EntityItem drop) {
        final NBTTagCompound forgeData = ((AccessorEntity_ForgeData) drop).hp$getCustomEntityData();
        return forgeData != null && !forgeData.hasNoTags();
    }
}
