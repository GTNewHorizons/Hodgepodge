package com.mitchej123.hodgepodge.mixins.early.minecraft.server;

import java.util.List;

import net.minecraft.server.management.PlayerManager;
import net.minecraft.server.management.PlayerManager.PlayerInstance;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerManager.class)
public interface AccessorPlayerManager {

    @Accessor("chunkWatcherWithPlayers")
    List<PlayerInstance> getChunkWatcherWithPlayers();
}
