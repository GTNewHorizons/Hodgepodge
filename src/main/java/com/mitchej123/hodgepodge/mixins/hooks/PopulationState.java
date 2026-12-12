package com.mitchej123.hodgepodge.mixins.hooks;

import net.minecraft.world.chunk.Chunk;

import org.jetbrains.annotations.Nullable;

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

    private PopulationState() {}

    public static boolean isFinished(Chunk chunk) {
        return (getState(chunk) & ALL_POPULATIONS) == ALL_POPULATIONS;
    }

    // load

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
        if (chunk != null) {
            setState(chunk, getState(chunk) | bits);
        }
    }

    public static int getState(Chunk chunk) {
        return ((ChunkPopulationState) chunk).hodgepodge$getPopulationState();
    }

    public static void setState(Chunk chunk, int state) {
        ((ChunkPopulationState) chunk).hodgepodge$setPopulationState(state);
    }
}
