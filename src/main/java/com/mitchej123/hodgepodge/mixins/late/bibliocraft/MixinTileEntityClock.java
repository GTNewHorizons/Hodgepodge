package com.mitchej123.hodgepodge.mixins.late.bibliocraft;

import java.util.Arrays;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import jds.bibliocraft.tileentities.TileEntityClock;

@Mixin(TileEntityClock.class)
public class MixinTileEntityClock {

    @Shadow(remap = false)
    public int[] chimeSettings;

    @Shadow(remap = false)
    public int[] redstoneSettings;

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void hodgepodge$fixLoadedSchedule(CallbackInfo c) {
        hodgepodge$fixScheduleLength();
    }

    @Inject(method = "setSettingFromGui", at = @At("TAIL"), remap = false)
    private void hodgepodge$fixEditedSchedule(CallbackInfo c) {
        hodgepodge$fixScheduleLength();
    }

    /**
     * The clock needs one entry for every half an hour.
     */
    @Unique
    private void hodgepodge$fixScheduleLength() {
        chimeSettings = Arrays.copyOf(chimeSettings, 48);
        redstoneSettings = Arrays.copyOf(redstoneSettings, 48);
    }
}
