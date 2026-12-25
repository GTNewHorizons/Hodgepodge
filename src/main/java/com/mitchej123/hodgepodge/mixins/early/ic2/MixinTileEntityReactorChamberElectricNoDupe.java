package com.mitchej123.hodgepodge.mixins.early.ic2;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import ic2.core.block.reactor.tileentity.TileEntityNuclearReactorElectric;
import ic2.core.block.reactor.tileentity.TileEntityReactorChamberElectric;

@Mixin(TileEntityReactorChamberElectric.class)
public abstract class MixinTileEntityReactorChamberElectricNoDupe {

    @Unique
    private boolean hodgepodge$pendingSignal;

    @Shadow(remap = false)
    public abstract TileEntityNuclearReactorElectric getReactor();

    @Shadow(remap = false)
    public abstract void setRedstoneSignal(boolean redstone);

    @Redirect(
            method = "getReactor",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/Block;onNeighborBlockChange(Lnet/minecraft/world/World;IIILnet/minecraft/block/Block;)V"))
    public void hodgepodge$fixGetReactor(Block blk, World w, int x, int y, int z, Block blk2) {
        // Don't load neighboring chunks
        if (w.doChunksNearChunkExist(x, y, z, 1)) {
            w.notifyBlockChange(x, y, z, blk);
        }
    }

    // Keep the signal until the reactor is available
    @Inject(method = "setRedstoneSignal", remap = false, at = @At("HEAD"))
    private void hodgepodge$keepSignal(boolean redstone, CallbackInfo ci) {
        hodgepodge$pendingSignal = redstone && getReactor() == null;
    }

    @Inject(
            method = "updateEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isBlockIndirectlyGettingPowered(III)Z"))
    private void hodgepodge$retrySignal(CallbackInfo ci) {
        if (hodgepodge$pendingSignal) {
            setRedstoneSignal(true);
        }
    }
}
