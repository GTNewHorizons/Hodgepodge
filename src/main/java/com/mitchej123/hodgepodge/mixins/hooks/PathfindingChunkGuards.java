package com.mitchej123.hodgepodge.mixins.hooks;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

public final class PathfindingChunkGuards {

    private PathfindingChunkGuards() {}

    // Check chunk columns at Y=0 so an entity near the build limit is still eligible.
    public static boolean isLoaded(World world, Entity entity) {
        return world.blockExists(MathHelper.floor_double(entity.posX), 0, MathHelper.floor_double(entity.posZ));
    }

    /** Cache only chunk presence for one search. Block reads and collision rules stay in vanilla. */
    public static final class SearchSize extends PathPoint {

        private static final int RADIUS = 3;
        private static final int SIDE = 2 * RADIUS + 1;
        private final IChunkProvider provider;
        private final int originX;
        private final int originZ;
        private final byte[] loaded = new byte[SIDE * SIDE];
        private final boolean entityLoaded;

        public SearchSize(PathPoint size, Entity entity) {
            super(size.xCoord, size.yCoord, size.zCoord);
            provider = entity.worldObj.getChunkProvider();
            originX = MathHelper.floor_double(entity.posX) >> 4;
            originZ = MathHelper.floor_double(entity.posZ) >> 4;
            entityLoaded = chunkExists(originX, originZ);
        }

        public boolean isLoaded(int x, int z) {
            if (!entityLoaded) return false;
            int maxCX = (x + xCoord - 1) >> 4;
            int maxCZ = (z + zCoord - 1) >> 4;
            for (int cx = x >> 4; cx <= maxCX; cx++) {
                for (int cz = z >> 4; cz <= maxCZ; cz++) {
                    if (!chunkExists(cx, cz)) return false;
                }
            }
            return true;
        }

        private boolean chunkExists(int cx, int cz) {
            int dx = cx - originX + RADIUS;
            int dz = cz - originZ + RADIUS;
            if (dx < 0 || dz < 0 || dx >= SIDE || dz >= SIDE) return provider.chunkExists(cx, cz);
            int index = dx * SIDE + dz;
            if (loaded[index] == 0) loaded[index] = (byte) (provider.chunkExists(cx, cz) ? 1 : -1);
            return loaded[index] > 0;
        }
    }

    /** Walk only the chunks crossed by the shortcut. At a corner, check both adjacent chunks as well. */
    public static boolean isSegmentLoaded(IChunkProvider provider, double x0, double z0, double x1, double z1) {
        int cx = MathHelper.floor_double(x0) >> 4;
        int cz = MathHelper.floor_double(z0) >> 4;
        int endX = MathHelper.floor_double(x1) >> 4;
        int endZ = MathHelper.floor_double(z1) >> 4;
        int stepX = Integer.compare(endX, cx);
        int stepZ = Integer.compare(endZ, cz);

        while (provider.chunkExists(cx, cz)) {
            if (cx == endX && cz == endZ) return true;
            double tx = cx == endX ? Double.POSITIVE_INFINITY : crossingTime(x0, x1, cx, stepX);
            double tz = cz == endZ ? Double.POSITIVE_INFINITY : crossingTime(z0, z1, cz, stepZ);
            if (tx == tz && (!provider.chunkExists(cx + stepX, cz) || !provider.chunkExists(cx, cz + stepZ))) {
                return false;
            }
            if (tx <= tz) cx += stepX;
            if (tz <= tx) cz += stepZ;
        }
        return false;
    }

    private static double crossingTime(double start, double end, int chunk, int step) {
        int boundary = (step > 0 ? chunk + 1 : chunk) << 4;
        return (boundary - start) / (end - start);
    }

    /** At an unloaded border, scan only the loaded part of vanilla's lava bounding box. */
    public static boolean handleLavaMovementSafe(Entity entity, Operation<Boolean> original) {
        World world = entity.worldObj;
        AxisAlignedBB box = entity.boundingBox.expand(-0.1F, -0.4F, -0.1F);
        int minX = MathHelper.floor_double(box.minX);
        int maxX = MathHelper.floor_double(box.maxX + 1.0D) - 1;
        int minZ = MathHelper.floor_double(box.minZ);
        int maxZ = MathHelper.floor_double(box.maxZ + 1.0D) - 1;
        if (world.checkChunksExist(minX, 0, minZ, maxX, 0, maxZ)) return original.call(entity);

        int minY = MathHelper.floor_double(box.minY);
        int maxY = MathHelper.floor_double(box.maxY + 1.0D) - 1;
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (!world.blockExists(x, 0, z)) continue;
                for (int y = minY; y <= maxY; y++) {
                    if (world.getBlock(x, y, z).getMaterial() == Material.lava) return true;
                }
            }
        }
        return false;
    }
}
