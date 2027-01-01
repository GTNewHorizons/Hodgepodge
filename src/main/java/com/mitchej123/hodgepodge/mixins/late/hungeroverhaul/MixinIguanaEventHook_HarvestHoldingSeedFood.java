package com.mitchej123.hodgepodge.mixins.late.hungeroverhaul;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import iguanaman.hungeroverhaul.util.IguanaEventHook;

@Mixin(value = IguanaEventHook.class, remap = false)
public class MixinIguanaEventHook_HarvestHoldingSeedFood {

    /**
     * The foodsUnplantable check returns before the right click harvest code. It only needs to stop planting, which
     * can't happen when clicking a mature crop, so skip it there and let the harvest run.
     */
    @ModifyExpressionValue(
            method = "onPlayerInteraction",
            at = @At(value = "FIELD", target = "Liguanaman/hungeroverhaul/config/IguanaConfig;foodsUnplantable:Z"))
    private boolean hodgepodge$allowHarvestingMatureCrops(boolean foodsUnplantable,
            @Local(argsOnly = true) PlayerInteractEvent event) {
        return foodsUnplantable && !hodgepodge$isMatureCrop(event.world, event.x, event.y, event.z);
    }

    private static boolean hodgepodge$isMatureCrop(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        // func_149851_a: can still grow
        return block instanceof BlockBush && block instanceof IGrowable growable
                && !growable.func_149851_a(world, x, y, z, world.isRemote);
    }
}
