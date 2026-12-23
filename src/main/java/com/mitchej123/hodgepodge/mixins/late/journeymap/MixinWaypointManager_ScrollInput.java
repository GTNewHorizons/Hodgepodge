package com.mitchej123.hodgepodge.mixins.late.journeymap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import journeymap.client.ui.component.ScrollListPane;
import journeymap.client.ui.waypoint.WaypointManager;

@Mixin(WaypointManager.class)
public class MixinWaypointManager_ScrollInput {

    /**
     * ScrollListInput already scrolls the waypoint list smoothly, skip JourneyMap's instant scroll that cuts it short.
     */
    @Redirect(
            method = "handleMouseInput",
            at = @At(value = "INVOKE", target = "Ljourneymap/client/ui/component/ScrollListPane;scrollBy(I)V"))
    private void hodgepodge$skipInstantListScroll(ScrollListPane<?> pane, int amount) {}
}
