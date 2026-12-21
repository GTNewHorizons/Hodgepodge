package com.mitchej123.hodgepodge.mixins.hooks;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.util.Constants;

import org.jetbrains.annotations.Nullable;

import com.mitchej123.hodgepodge.ChunkPopulationHelper;
import com.mitchej123.hodgepodge.Common;
import com.mitchej123.hodgepodge.mixins.interfaces.ChunkPopulationState;

/**
 * Tracks which populations wrote into a chunk. A population writes into its own chunk and its +x, +z and +x+z
 * neighbors, so a chunk only has all its blocks once its own, west, north and north-west populations ran.
 * {@code isTerrainPopulated} only says the chunk's own population started. <br>
 * <br>
 * Saved in the chunk NBT. Chunks saved before this was tracked get {@link #ALL_POPULATIONS} if they are populated,
 * otherwise none.
 */
public final class PopulationState {

    public static final int OWN_POPULATION = 1;
    public static final int WEST_POPULATION = 2;
    public static final int NORTH_POPULATION = 4;
    public static final int NORTH_WEST_POPULATION = 8;
    public static final int ALL_POPULATIONS = OWN_POPULATION | WEST_POPULATION
            | NORTH_POPULATION
            | NORTH_WEST_POPULATION;
    /** while the chunk's own population runs, not saved */
    public static final int POPULATING = 16;

    public static final String NBT_TAG = "HodgepodgePopulations";

    public static final List<ChunkPopulationHelper.FinishedChunkWriteListener> finishedChunkWriteListeners = new CopyOnWriteArrayList<>();

    /** populations run on the server thread, nested ones included, checked first by the write hooks */
    public static int populationDepth = 0;
    @Nullable
    private static World populationWorld = null;
    /** a feature writes many blocks into the same chunk in a row */
    @Nullable
    private static Chunk lastReportedChunk = null;

    private PopulationState() {}

    public static boolean isFinished(Chunk chunk) {
        return (getState(chunk) & ALL_POPULATIONS) == ALL_POPULATIONS;
    }

    public static void onPopulationStart(World world) {
        populationDepth++;
        if (populationDepth == 1) {
            populationWorld = world;
            lastReportedChunk = null;
        }
    }

    public static void onPopulationEnd() {
        populationDepth--;
        if (populationDepth == 0) {
            populationWorld = null;
            lastReportedChunk = null;
        }
    }

    /**
     * A population only writes into chunks that aren't finished yet, its own 2x2 included, unless a feature reaches
     * further. Those writes can change chunks that other mods already read. Only call while {@link #populationDepth}
     * isn't 0.
     */
    public static void onBlockWrite(Chunk chunk) {
        if (finishedChunkWriteListeners.isEmpty()) {
            return;
        }
        // the client thread also gets here in singleplayer, the world check keeps its chunks out
        if (chunk == lastReportedChunk || chunk.worldObj != populationWorld || !isFinished(chunk)) {
            return;
        }

        lastReportedChunk = chunk;
        for (ChunkPopulationHelper.FinishedChunkWriteListener listener : finishedChunkWriteListeners) {
            // an exception would abort the population halfway, after the chunk was already marked populated
            try {
                listener.onWrite(chunk);
            } catch (RuntimeException e) {
                Common.log.error(
                        "Finished chunk write listener {} failed for chunk [{}, {}]",
                        listener,
                        chunk.xPosition,
                        chunk.zPosition,
                        e);
            }
        }
    }

    /**
     * Call once the chunk was added to the loaded chunks, before it triggers populations. Null for neighbors that
     * aren't loaded.
     */
    public static void onLoaded(Chunk chunk, @Nullable Chunk west, @Nullable Chunk north, @Nullable Chunk northWest,
            @Nullable Chunk east, @Nullable Chunk south, @Nullable Chunk southEast) {
        if (hasPopulated(chunk)) {
            addPopulations(chunk, east, south, southEast);
        }
        if (hasPopulated(west)) {
            add(chunk, WEST_POPULATION);
        }
        if (hasPopulated(north)) {
            add(chunk, NORTH_POPULATION);
        }
        if (hasPopulated(northWest)) {
            add(chunk, NORTH_WEST_POPULATION);
        }
    }

    /** chunks are marked populated before their population runs */
    private static boolean hasPopulated(@Nullable Chunk chunk) {
        return chunk != null && chunk.isTerrainPopulated && (getState(chunk) & POPULATING) == 0;
    }

    /** the population of the given chunk wrote into it and its +x, +z and +x+z neighbors */
    public static void addPopulations(Chunk chunk, @Nullable Chunk east, @Nullable Chunk south,
            @Nullable Chunk southEast) {
        add(chunk, OWN_POPULATION);
        add(east, WEST_POPULATION);
        add(south, NORTH_POPULATION);
        add(southEast, NORTH_WEST_POPULATION);
    }

    private static void add(@Nullable Chunk chunk, int bits) {
        if (chunk == null) {
            return;
        }

        final int state = getState(chunk);
        if ((state | bits) != state) {
            setState(chunk, state | bits);
            chunk.setChunkModified();
        }
    }

    /** writes into the chunk's level tag, the same tag with and without ChunkAPI */
    public static void writeToNBT(Chunk chunk, NBTTagCompound levelTag) {
        levelTag.setByte(NBT_TAG, (byte) (getState(chunk) & ALL_POPULATIONS));
    }

    /** reads from the chunk's level tag, needs {@code isTerrainPopulated} to be read already */
    public static void readFromNBT(Chunk chunk, NBTTagCompound levelTag) {
        // saved before populations were tracked, a populated chunk counts as finished
        final int state;
        if (levelTag.hasKey(NBT_TAG, Constants.NBT.TAG_BYTE)) {
            state = levelTag.getByte(NBT_TAG);
        } else {
            state = chunk.isTerrainPopulated ? ALL_POPULATIONS : 0;
        }
        setState(chunk, state);
    }

    public static int getState(Chunk chunk) {
        return ((ChunkPopulationState) chunk).hodgepodge$getPopulationState();
    }

    public static void setState(Chunk chunk, int state) {
        ((ChunkPopulationState) chunk).hodgepodge$setPopulationState(state);
    }
}
