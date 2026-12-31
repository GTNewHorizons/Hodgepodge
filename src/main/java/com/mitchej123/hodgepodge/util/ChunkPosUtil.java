package com.mitchej123.hodgepodge.util;

import java.util.Comparator;
import java.util.List;

import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;

public class ChunkPosUtil {

    public static long INT_MASK = (1L << Integer.SIZE) - 1;

    public static int getPackedX(long pos) {
        return (int) (pos & INT_MASK);
    }

    public static int getPackedZ(long pos) {
        return (int) (pos >>> 32 & INT_MASK);
    }

    public static long toLong(int x, int z) {
        return (long) x & 4294967295L | ((long) z & 4294967295L) << 32;
    }

    public static void sortByDistance(List<ChunkCoordIntPair> chunks, double playerX, double playerZ) {
        if (chunks.size() < 2) return;

        int centerX = MathHelper.floor_double(playerX) >> 4;
        int centerZ = MathHelper.floor_double(playerZ) >> 4;
        // Async loads append after PlayerManager orders the queue. Avoid copying an already sorted linked list
        long previous = -1;
        for (ChunkCoordIntPair chunk : chunks) {
            long distance = distanceSquared(chunk, centerX, centerZ);
            if (distance < previous) {
                chunks.sort(Comparator.comparingLong(c -> distanceSquared(c, centerX, centerZ)));
                return;
            }
            previous = distance;
        }
    }

    private static long distanceSquared(ChunkCoordIntPair chunk, int centerX, int centerZ) {
        if (chunk == null) return -1; // Both senders discard null entries
        long dx = chunk.chunkXPos - centerX;
        long dz = chunk.chunkZPos - centerZ;
        return dx * dx + dz * dz;
    }
}
