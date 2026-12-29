package com.mitchej123.hodgepodge.mixins.early.ic2;

import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import ic2.api.Direction;
import ic2.core.block.reactor.tileentity.TileEntityNuclearReactorElectric;
import ic2.core.block.reactor.tileentity.TileEntityReactorChamberElectric;

@Mixin(TileEntityReactorChamberElectric.class)
public class MixinTileEntityReactorChamberElectricInvSpeedup {

    @Unique
    private Direction hodgepodge$reactorDirection;

    @Inject(method = "getReactor", remap = false, cancellable = true, at = @At(value = "HEAD"))
    public void hodgepodge$onGetReactor(CallbackInfoReturnable<TileEntityNuclearReactorElectric> info) {
        if (hodgepodge$reactorDirection != null) {
            // Same lookup as IC2, starting with the known side
            TileEntity te = hodgepodge$reactorDirection.applyToTileEntity((TileEntity) (Object) this);
            if (te instanceof TileEntityNuclearReactorElectric) {
                info.setReturnValue((TileEntityNuclearReactorElectric) te);
            }
        }
    }

    @Redirect(
            method = "getReactor",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lic2/api/Direction;applyToTileEntity(Lnet/minecraft/tileentity/TileEntity;)Lnet/minecraft/tileentity/TileEntity;"))
    public TileEntity hodgepodge$onGotReactor(Direction thiz, TileEntity te) {
        TileEntity o = thiz.applyToTileEntity(te);
        if (o instanceof TileEntityNuclearReactorElectric) {
            hodgepodge$reactorDirection = thiz;
            return o;
        }
        return null;
    }
}
