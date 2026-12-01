package com.mitchej123.hodgepodge.compat;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;

import fox.spiteful.avaritia.items.ItemMatterCluster;

public final class AvaritiaCompat {

    private AvaritiaCompat() {}

    public static void dropAsClusters(Entity entity, List<EntityItem> drops) {
        final List<ItemStack> stacks = new ArrayList<>(drops.size());
        for (final EntityItem drop : drops) {
            if (drop.isDead) continue;
            final ItemStack stack = drop.getEntityItem();
            if (stack.getItem() != null && stack.stackSize > 0) {
                if (drop.getClass() != EntityItem.class || stack.getItem().hasCustomEntity(stack)) {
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
}
