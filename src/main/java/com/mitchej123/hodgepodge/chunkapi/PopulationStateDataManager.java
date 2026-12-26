package com.mitchej123.hodgepodge.chunkapi;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.chunk.Chunk;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.falsepattern.chunk.api.DataManager;
import com.falsepattern.chunk.api.DataRegistry;
import com.mitchej123.hodgepodge.Hodgepodge;
import com.mitchej123.hodgepodge.mixins.hooks.PopulationState;

/**
 * Saves the population state when ChunkAPI replaces the chunk NBT methods. Privileged, so it uses the same tag as
 * without ChunkAPI and adding or removing ChunkAPI keeps the state.
 */
public final class PopulationStateDataManager implements DataManager.ChunkDataManager {

    private PopulationStateDataManager() {}

    /** only during init */
    public static void register() {
        DataRegistry.registerDataManager(new PopulationStateDataManager(), 1000);
    }

    @Override
    public String domain() {
        return Hodgepodge.MODID;
    }

    @Override
    public String id() {
        return "populations";
    }

    @Override
    public @NotNull String version() {
        return Hodgepodge.VERSION;
    }

    @Override
    public @Nullable String newInstallDescription() {
        return "Saves which populations wrote into a chunk, chunks populated before count as finished.";
    }

    @Override
    public @NotNull String uninstallMessage() {
        return "Chunks lose which populations wrote into them, populated chunks then count as finished.";
    }

    @Override
    public @Nullable String versionChangeMessage(String priorVersion) {
        return null;
    }

    @Override
    public boolean chunkPrivilegedAccess() {
        return true;
    }

    @Override
    public void writeChunkToNBT(Chunk chunk, NBTTagCompound nbt) {
        PopulationState.writeToNBT(chunk, nbt);
    }

    @Override
    public void readChunkFromNBT(Chunk chunk, NBTTagCompound nbt) {
        PopulationState.readFromNBT(chunk, nbt);
    }

    @Override
    public void cloneChunk(Chunk from, Chunk to) {
        PopulationState.setState(to, PopulationState.getState(from) & PopulationState.ALL_POPULATIONS);
    }
}
