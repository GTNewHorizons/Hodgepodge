package com.mitchej123.hodgepodge.mixins.late.journeymap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.mitchej123.hodgepodge.client.scrolllist.IScrollListBlocker;

import journeymap.client.ui.waypoint.WaypointManager;

/**
 * The dimension picker popup covers the waypoint list, so the wheel over it should not also scroll
 * the list behind it.
 */
@Mixin(WaypointManager.class)
public abstract class MixinWaypointManager_DimensionPicker implements IScrollListBlocker {

    @Shadow(remap = false)
    protected abstract boolean isDimensionPickerOpen();

    @Override
    public boolean hodgepodge$blocksScrollLists() {
        return isDimensionPickerOpen();
    }
}
