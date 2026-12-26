package com.mitchej123.hodgepodge.mixins.early.minecraft.server;

import java.util.Arrays;
import java.util.BitSet;

import net.minecraft.server.management.PlayerManager;
import net.minecraft.server.management.PlayerManager.PlayerInstance;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Forge removed the vanilla cap of 64 tracked block changes, which made the linear duplicate check quadratic when many
 * blocks change in one chunk. Past that size, duplicates are looked up in a bitset instead.
 */
@Mixin(PlayerInstance.class)
public class MixinPlayerInstance_FastBlockChangeTracking {

    @Shadow
    private short[] locationOfBlockChange;

    @Shadow
    private int numberOfTilesToUpdate;

    @Shadow
    private int flagsYAreasToUpdate;

    @Shadow(aliases = "field_73265_a", remap = false)
    @Final
    PlayerManager this$0; // enclosing instance

    @Unique
    private BitSet hp$changedBlocks;

    /**
     * @author Alexdoru
     * @reason Constant time duplicate check. This is a hot path during world generation, an inject would allocate a
     *         CallbackInfo for every changed block.
     */
    @Overwrite
    public void flagChunkForUpdate(int x, int y, int z) {
        final int count = this.numberOfTilesToUpdate;
        if (count == 0) {
            ((AccessorPlayerManager) this.this$0).getChunkWatcherWithPlayers().add((PlayerInstance) (Object) this);
        }

        this.flagsYAreasToUpdate |= 1 << (y >> 4);

        final short position = (short) (x << 12 | z << 8 | y);
        if (this.hp$isTracked(position, count)) return;

        if (count == this.locationOfBlockChange.length) {
            this.locationOfBlockChange = Arrays.copyOf(this.locationOfBlockChange, count << 1);
        }
        this.locationOfBlockChange[this.numberOfTilesToUpdate++] = position;
    }

    @Unique
    private boolean hp$isTracked(short position, int count) {
        final int linearScanLimit = 64;
        if (count < linearScanLimit) {
            for (int i = 0; i < count; i++) {
                if (this.locationOfBlockChange[i] == position) return true;
            }
            return false;
        }

        if (this.hp$changedBlocks == null) {
            this.hp$changedBlocks = new BitSet();
            for (int i = 0; i < count; i++) {
                this.hp$changedBlocks.set(this.locationOfBlockChange[i] & 0xFFFF);
            }
        }

        final int index = position & 0xFFFF;
        if (this.hp$changedBlocks.get(index)) return true;
        this.hp$changedBlocks.set(index);
        return false;
    }

    @Inject(method = "sendChunkUpdate", at = @At("TAIL"))
    private void releaseTrackingMemory(CallbackInfo ci) {
        this.hp$changedBlocks = null;
    }
}
