package com.mitchej123.hodgepodge.mixins.late.witchery;

import java.util.ArrayList;

import net.minecraft.network.Packet;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.emoniph.witchery.brewing.action.effect.BrewActionBiomeChange;
import com.emoniph.witchery.network.PacketPipeline;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mitchej123.hodgepodge.net.MessageChunkBiomeSync;

@Mixin(BrewActionBiomeChange.class)
public class MixinBrewActionBiomeChange_BiomeSync {

    @WrapOperation(
            method = "changeBiome",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/emoniph/witchery/network/PacketPipeline;sendToDimension(Lnet/minecraft/network/Packet;Lnet/minecraft/world/World;)V"),
            remap = false)
    private void hodgepodge$syncBiomesWithoutFullChunkResend(PacketPipeline pipeline, Packet packet, World world,
            Operation<Void> original, @Local(name = "chunks") ArrayList<Chunk> chunks) {
        MessageChunkBiomeSync.sendToWatchingPlayers(world, chunks);
    }
}
