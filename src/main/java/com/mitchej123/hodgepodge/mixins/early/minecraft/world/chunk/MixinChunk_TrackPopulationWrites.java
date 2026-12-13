package com.mitchej123.hodgepodge.mixins.early.minecraft.world.chunk;

import net.minecraft.block.Block;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.mitchej123.hodgepodge.mixins.hooks.PopulationState;

/**
 * Reports writes of populations into finished chunks, see {@link PopulationState#onBlockWrite}. Hooks the storage
 * write, which is only reached when the block or meta actually changes. These run on every block change, so they hook
 * in through an unchanged argument, which needs no callback info, and only check whether a population runs.
 */
@Mixin(Chunk.class)
public class MixinChunk_TrackPopulationWrites {

    @ModifyArg(
            method = "func_150807_a",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/chunk/storage/ExtendedBlockStorage;func_150818_a(IIILnet/minecraft/block/Block;)V"),
            index = 3)
    private Block hodgepodge$trackBlockWrite(Block block) {
        if (PopulationState.populationDepth != 0) {
            PopulationState.onBlockWrite((Chunk) (Object) this);
        }
        return block;
    }

    @ModifyArg(
            method = "setBlockMetadata",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/chunk/storage/ExtendedBlockStorage;setExtBlockMetadata(IIII)V"),
            index = 3)
    private int hodgepodge$trackMetaWrite(int meta) {
        if (PopulationState.populationDepth != 0) {
            PopulationState.onBlockWrite((Chunk) (Object) this);
        }
        return meta;
    }
}
