package com.mitchej123.hodgepodge.mixins.early.minecraft.fastload;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/**
 * A teleported player stays registered in its old chunk until its next entity tick, and that tick only runs
 * once all chunks within 32 blocks of the new position are loaded. With throttled chunk generation this can take
 * several ticks. If the old chunk unloads in the meantime, vanilla unloads the player along with the chunk's other
 * entities. The player is removed from the world's entity list, never ticks again, and so is never sent any chunks.
 * <p>
 * Fix: Players are removed from the chunk's entity lists before they are passed to {@code World.unloadEntities}, so
 * they stay in the world. Players are never saved with a chunk, so nothing is lost by dropping them from it. Removing
 * them from the chunk, not just skipping the unload, matters because Forge's dormant chunk cache could otherwise add
 * them back. On their next tick they are moved into their new chunk as usual.
 */
@Mixin(Chunk.class)
public class MixinChunk_KeepPlayersOnUnload {

    @WrapOperation(
            method = "onChunkUnload",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;unloadEntities(Ljava/util/List;)V"))
    private void hodgepodge$keepPlayers(World world, List<Entity> entities, Operation<Void> original) {
        entities.removeIf(entity -> entity instanceof EntityPlayer);
        original.call(world, entities);
    }
}
