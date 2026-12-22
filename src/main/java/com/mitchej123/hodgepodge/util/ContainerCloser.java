package com.mitchej123.hodgepodge.util;

import net.minecraft.entity.player.EntityPlayerMP;

import com.mitchej123.hodgepodge.Common;

public final class ContainerCloser {

    private ContainerCloser() {}

    /**
     * Closes the open container before the player's items are saved or dropped. An exception thrown by the container is
     * logged, so that it can't prevent the save or the drops.
     */
    public static void close(EntityPlayerMP player) {
        try {
            player.closeScreen();
        } catch (Exception e) {
            Common.log.error("Failed to close the open container of {}", player.getCommandSenderName(), e);
            player.openContainer = player.inventoryContainer;
        }
    }
}
