package hodgepodge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.withSettings;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Stream;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.profiler.Profiler;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.mockito.MockedStatic;

import cpw.mods.fml.common.Loader;

/**
 * Automated Mixin test harness for non-chunkloading entity pathfinding. Any accidental access to an unloaded chunk
 * through {@link IChunkProvider#provideChunk} or {@link IChunkProvider#loadChunk} fails the test immediately.
 */
class PathfindingChunkLoadTest {

    @TestFactory
    Stream<DynamicTest> pathfinding() throws Exception {
        return MixinScenarios.run(getClass());
    }

    public static class Scenarios {

        private static final int FLOOR_Y = 64;
        private static final int WALK_Y = FLOOR_Y + 1;

        private MockedStatic<Loader> loaderLookup;
        private WorldServer world;
        private StrictChunkProvider chunkProvider;

        public void setUp() throws Exception {
            loaderLookup = mockStatic(Loader.class);
            loaderLookup.when(Loader::instance).thenReturn(mock(Loader.class));
            Bootstrap.func_151354_b();

            world = mock(WorldServer.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
            WorldProvider provider = mock(WorldProvider.class);
            setField(World.class, world, "provider", provider);
            setField(World.class, world, "theProfiler", new Profiler());
            setField(World.class, world, "rand", new Random(42L));
            setField(World.class, world, "isRemote", false);
            setField(World.class, world, "worldAccesses", new ArrayList<>());
            setField(World.class, world, "collidingBoundingBoxes", new ArrayList<>());
            setField(World.class, world, "lightUpdateBlockList", new int[32768]);

            chunkProvider = new StrictChunkProvider();
            setField(World.class, world, "chunkProvider", chunkProvider);
        }

        public void tearDown() {
            if (loaderLookup != null) loaderLookup.close();
        }

        /**
         * Simulates a Thaumcraft golem (width=0.45, height=0.9, followRange=32) inside a single 1x1 chunkloaded chunk.
         * Previously MixinPathNavigate checked ±40 blocks (6x6 chunks) and always returned null.
         */
        public void testSingleChunkGolemPathfindingToBlockAndEntity() {
            loadFlatChunk(0, 0, FLOOR_Y);

            TestMob golem = spawnMob(2.5, WALK_Y, 2.5, 0.45F, 0.9F, 32.0D);
            PathEntity blockPath = golem.getNavigator().getPathToXYZ(13, WALK_Y, 13);
            assertNotNull(blockPath, "Golem must pathfind inside a single loaded chunk");
            assertReaches(blockPath, 13, WALK_Y, 13);
            assertAllPointsInLoadedChunks(blockPath);

            TestMob target = spawnMob(12.5, WALK_Y, 4.5, 0.6F, 1.8F, 16.0D);
            PathEntity entityPath = golem.getNavigator().getPathToEntityLiving(target);
            assertNotNull(entityPath, "Golem must pathfind to an entity inside a single loaded chunk");
            assertReaches(entityPath, 12, WALK_Y, 4);
            assertAllPointsInLoadedChunks(entityPath);
        }

        /**
         * Walking all the way to the outermost blocks (0 and 15) of a 1x1 chunk and ticking navigation (which runs
         * PathNavigate#isDirectPathBetweenPoints with an expanded bounding check) must never load neighbor chunks.
         */
        public void testSingleChunkEdgeNavigationAndShortcutDoesNotLoadNeighbors() {
            loadFlatChunk(0, 0, FLOOR_Y);

            TestMob golem = spawnMob(1.5, WALK_Y, 1.5, 0.45F, 0.9F, 32.0D);
            assertTrue(golem.getNavigator().tryMoveToXYZ(15, WALK_Y, 15, 1.0D));
            PathEntity path = golem.getNavigator().getPath();
            assertNotNull(path);
            assertReaches(path, 15, WALK_Y, 15);
            assertAllPointsInLoadedChunks(path);

            // Simulate moving onto the chunk border block (15, WALK_Y, 15) and running navigation updates
            golem.setPosition(15.5, WALK_Y, 15.5);
            golem.getNavigator().onUpdateNavigation();

            // Also navigate from border (15, 15) to opposite border (0, 0)
            assertTrue(golem.getNavigator().tryMoveToXYZ(0, WALK_Y, 0, 1.0D));
            PathEntity reverse = golem.getNavigator().getPath();
            assertNotNull(reverse);
            assertReaches(reverse, 0, WALK_Y, 0);
            assertAllPointsInLoadedChunks(reverse);
            golem.getNavigator().onUpdateNavigation();
        }

        /**
         * L-shaped loaded area: (0,0), (1,0), (1,1) loaded, while corner (0,1) is unloaded. Both A* pathfinding and
         * PathNavigate's straight-line shortcut check must route around (0,1) without ever loading (0,1).
         */
        public void testLShapedChunksShortcutDoesNotLoadUnloadedCorner() {
            loadFlatChunk(0, 0, FLOOR_Y);
            loadFlatChunk(1, 0, FLOOR_Y);
            loadFlatChunk(1, 1, FLOOR_Y);

            TestMob golem = spawnMob(8.5, WALK_Y, 14.5, 0.45F, 0.9F, 32.0D);
            assertTrue(golem.getNavigator().tryMoveToXYZ(20, WALK_Y, 20, 1.0D));
            PathEntity path = golem.getNavigator().getPath();
            assertNotNull(path, "Must find a detour through (1,0) around unloaded corner (0,1)");
            assertReaches(path, 20, WALK_Y, 20);
            assertAllPointsInLoadedChunks(path);

            // At (8.5, 14.5), straight-line shortcut to (20, 20) crosses unloaded (0,1), so it must NOT skip to the end
            golem.getNavigator().onUpdateNavigation();
            assertTrue(
                    path.getCurrentPathIndex() < path.getCurrentPathLength() - 1,
                    "Shortcut must not skip straight across unloaded corner chunk (0,1)");

            // Tick navigation along points near the corner to trigger isDirectPathBetweenPoints across (0,1)
            for (int i = 0; i < path.getCurrentPathLength(); i++) {
                PathPoint p = path.getPathPointFromIndex(i);
                golem.setPosition(p.xCoord + 0.5, p.yCoord, p.zCoord + 0.5);
                golem.getNavigator().onUpdateNavigation();
            }
        }

        /**
         * Two disconnected loaded chunks (0,0) and (2,0) separated by unloaded (1,0). Pathfinding must not bridge or
         * load (1,0).
         */
        public void testDisconnectedLoadedChunksCannotCrossUnloadedGap() {
            loadFlatChunk(0, 0, FLOOR_Y);
            loadFlatChunk(2, 0, FLOOR_Y);

            TestMob golem = spawnMob(12.5, WALK_Y, 8.5, 0.45F, 0.9F, 32.0D);
            PathEntity path = golem.getNavigator().getPathToXYZ(34, WALK_Y, 8);
            if (path != null) {
                assertAllPointsInLoadedChunks(path);
                PathPoint end = path.getFinalPathPoint();
                assertEquals(0, end.xCoord >> 4, "Path must remain trapped in chunk (0,0) and not cross (1,0)");
            }
        }

        public void testTargetInUnloadedChunkReturnsNullWithoutLoading() {
            loadFlatChunk(0, 0, FLOOR_Y);

            TestMob golem = spawnMob(8.5, WALK_Y, 8.5, 0.45F, 0.9F, 32.0D);
            assertNull(golem.getNavigator().getPathToXYZ(24, WALK_Y, 8));

            TestMob unloadedTarget = spawnMob(24.5, WALK_Y, 8.5, 0.6F, 1.8F, 16.0D);
            assertNull(golem.getNavigator().getPathToEntityLiving(unloadedTarget));
        }

        public void testEntityInUnloadedChunkReturnsNullWithoutLoading() {
            loadFlatChunk(0, 0, FLOOR_Y);

            TestMob unloadedMob = spawnMob(24.5, WALK_Y, 8.5, 0.45F, 0.9F, 32.0D);
            assertNull(unloadedMob.getNavigator().getPathToXYZ(8, WALK_Y, 8));
        }

        /**
         * Ensures chunkExists (not blockExists) is used so entities walking at y=255 (with head at y=256) can still
         * pathfind normally.
         */
        public void testPathfindingAtWorldTopY255Works() {
            loadFlatChunk(0, 0, 254);

            TestMob mob = spawnMob(2.5, 255, 2.5, 0.6F, 1.8F, 16.0D);
            PathEntity path = mob.getNavigator().getPathToXYZ(12, 255, 12);
            assertNotNull(path, "Entity standing at y=255 must still pathfind");
            assertReaches(path, 12, 255, 12);
            assertAllPointsInLoadedChunks(path);
        }

        /**
         * Wide entities (width=1.4 -> PathFinder size=2) cannot occupy x=15 when chunk (1,0) is unloaded because their
         * 2-block footprint extends into x=16.
         */
        public void testWideEntityRespectsUnloadedBorder() {
            loadFlatChunk(0, 0, FLOOR_Y);

            TestMob spider = spawnMob(4.5, WALK_Y, 8.5, 1.4F, 0.9F, 16.0D);
            PathEntity path = spider.getNavigator().getPathToXYZ(15, WALK_Y, 8);
            if (path != null) {
                for (int i = 0; i < path.getCurrentPathLength(); i++) {
                    PathPoint p = path.getPathPointFromIndex(i);
                    assertTrue(
                            p.xCoord <= 14,
                            "2-wide entity must not path to x=15 when chunk (1,0) is unloaded, got x=" + p.xCoord);
                }
            }
        }

        public void testWaterPathfindingDoesNotLoadUnloadedChunks() throws Exception {
            Chunk chunk = loadFlatChunk(0, 0, FLOOR_Y);
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    setBlock(chunk, x, WALK_Y, z, Blocks.water);
                }
            }

            TestMob mob = spawnMob(4.5, WALK_Y, 4.5, 0.6F, 1.8F, 32.0D);
            mob.getNavigator().setCanSwim(true);
            setField(net.minecraft.entity.Entity.class, mob, "inWater", true);

            PathEntity path = mob.getNavigator().getPathToXYZ(12, WALK_Y, 12);
            assertNotNull(path, "Swimming entity must pathfind inside a single loaded water chunk");
            assertAllPointsInLoadedChunks(path);
        }

        public void testObstacleBypassInsideSingleChunk() {
            Chunk chunk = loadFlatChunk(0, 0, FLOOR_Y);
            // Build a wall across x=8 with a single gap at z=14
            for (int z = 0; z < 16; z++) {
                if (z == 14) continue;
                setBlock(chunk, 8, WALK_Y, z, Blocks.stone);
                setBlock(chunk, 8, WALK_Y + 1, z, Blocks.stone);
            }

            TestMob golem = spawnMob(2.5, WALK_Y, 2.5, 0.45F, 0.9F, 32.0D);
            PathEntity path = golem.getNavigator().getPathToXYZ(13, WALK_Y, 2);
            assertNotNull(path, "Must route around obstacle inside single loaded chunk");
            assertReaches(path, 13, WALK_Y, 2);
            assertAllPointsInLoadedChunks(path);

            boolean passedThroughGap = false;
            for (int i = 0; i < path.getCurrentPathLength(); i++) {
                PathPoint p = path.getPathPointFromIndex(i);
                if (p.xCoord == 8 && p.zCoord == 14) {
                    passedThroughGap = true;
                    break;
                }
            }
            assertTrue(passedThroughGap, "Path must pass through the wall gap at (8, 14)");
        }

        /**
         * Direct callers of World#getEntityPathToXYZ / getPathEntityToEntity (legacy AI, mods like EnderIO/Twilight
         * Forest) and direct callers of PathFinder.func_82565_a (like Automagy) are also protected.
         */
        public void testDirectWorldAndPathFinderCallsProtected() {
            loadFlatChunk(0, 0, FLOOR_Y);

            TestMob mob = spawnMob(4.5, WALK_Y, 4.5, 0.6F, 1.8F, 32.0D);
            PathEntity inside = world.getEntityPathToXYZ(mob, 12, WALK_Y, 12, 32.0F, true, false, false, true);
            assertNotNull(inside);
            assertAllPointsInLoadedChunks(inside);

            PathEntity outside = world.getEntityPathToXYZ(mob, 25, WALK_Y, 4, 32.0F, true, false, false, true);
            assertNull(outside);

            int blocked = PathFinder.func_82565_a(mob, 16, WALK_Y, 4, new PathPoint(1, 2, 1), false, false, true);
            assertEquals(0, blocked, "Direct PathFinder.func_82565_a in unloaded chunk must return 0 (blocked)");

            // Rail check at unloaded entity position must not load entity's own chunk
            Chunk chunk = chunkProvider.loaded.get(ChunkCoordIntPair.chunkXZ2Int(0, 0));
            setBlock(chunk, 5, WALK_Y, 5, Blocks.rail);
            TestMob unloadedMob = spawnMob(24.5, WALK_Y, 5.5, 0.6F, 1.8F, 16.0D);
            int blockedForUnloadedEntity = PathFinder
                    .func_82565_a(unloadedMob, 5, WALK_Y, 5, new PathPoint(1, 2, 1), false, false, true);
            assertEquals(0, blockedForUnloadedEntity);
        }

        /**
         * Simulates a neighboring chunk unloading mid-journey (e.g. player logs off while golem is holding a path into
         * chunk (1,0)). Navigation must cancel before EntityMoveHelper steers the entity into the unloaded chunk.
         */
        public void testMidPathChunkUnloadCancelsNavigationBeforeEnteringUnloadedChunk() {
            loadFlatChunk(0, 0, FLOOR_Y);
            loadFlatChunk(1, 0, FLOOR_Y);

            TestMob golem = spawnMob(12.5, WALK_Y, 8.5, 0.45F, 0.9F, 32.0D);
            assertTrue(golem.getNavigator().tryMoveToXYZ(20, WALK_Y, 8, 1.0D));
            PathEntity path = golem.getNavigator().getPath();
            assertNotNull(path);

            // Unload chunk (1,0) right as the golem reaches the edge of (0,0) and the next waypoint is in (1,0)
            chunkProvider.unload(1, 0);
            int firstUnloadedIdx = -1;
            for (int i = 0; i < path.getCurrentPathLength(); i++) {
                if ((path.getPathPointFromIndex(i).xCoord >> 4) == 1) {
                    firstUnloadedIdx = i;
                    break;
                }
            }
            assertTrue(firstUnloadedIdx > 0, "Cross-chunk path must have a waypoint in (1,0)");
            path.setCurrentPathIndex(firstUnloadedIdx);
            golem.setPosition(15.5, WALK_Y, 8.5);

            golem.getNavigator().onUpdateNavigation();
            assertTrue(
                    golem.getNavigator().noPath(),
                    "Navigation must immediately clear path when next waypoint's chunk has unloaded");
            assertTrue(
                    !golem.getMoveHelper().isUpdating(),
                    "MoveHelper must not be instructed to walk into an unloaded chunk");
        }

        /**
         * Simulates an entity pushed right up against the negative border (posX=0.05, posZ=0.05 -> minX=-0.175 in
         * unloaded chunk (-1,0)). Start point must be clamped into (0,0) so the entity recovers cleanly instead of
         * getting pulled into (-1,0) or stuck.
         */
        public void testEntityHuggingNegativeUnloadedBorderRecoversInsideLoadedChunk() {
            loadFlatChunk(0, 0, FLOOR_Y);

            TestMob golem = spawnMob(0.05, WALK_Y, 0.05, 0.45F, 0.9F, 32.0D);
            assertTrue(
                    golem.getNavigator().tryMoveToXYZ(8, WALK_Y, 8, 1.0D),
                    "Entity hugging negative border must still find a path back into its loaded chunk");
            PathEntity path = golem.getNavigator().getPath();
            assertNotNull(path);
            assertAllPointsInLoadedChunks(path);
            assertReaches(path, 8, WALK_Y, 8);

            golem.getNavigator().onUpdateNavigation();
            assertTrue(!golem.getNavigator().noPath(), "Navigation must remain active and not self-cancel at border");
            assertTrue(golem.getMoveHelper().isUpdating(), "MoveHelper must actively steer entity back into chunk");
        }

        /**
         * Negative chunk coordinates (-1, -1), spanning x,z in [-16, -1], including edge blocks and hugging x=-15.95.
         */
        public void testNegativeCoordinateSingleChunkPathfinding() {
            loadFlatChunk(-1, -1, FLOOR_Y);

            TestMob golem = spawnMob(-15.95, WALK_Y, -15.95, 0.45F, 0.9F, 32.0D);
            assertTrue(golem.getNavigator().tryMoveToXYZ(-1, WALK_Y, -1, 1.0D));
            PathEntity path = golem.getNavigator().getPath();
            assertNotNull(path);
            assertReaches(path, -1, WALK_Y, -1);
            assertAllPointsInLoadedChunks(path);
            golem.getNavigator().onUpdateNavigation();
            assertTrue(!golem.getNavigator().noPath());
        }

        /**
         * Straight-line shortcut advances currentPathIndex to a loaded target chunk (2,0) skipping (1,0). If the
         * intermediate chunk (1,0) then unloads while the entity is still in (0,0), navigation must cancel before
         * EntityMoveHelper steers across the unloaded gap.
         */
        public void testShortcutUnloadMiddleChunkCancelsNavigation() {
            for (int cx = 0; cx < 3; cx++) {
                loadFlatChunk(cx, 0, FLOOR_Y);
            }

            TestMob mob = spawnMob(12.5, WALK_Y, 8.5, 0.45F, 0.9F, 32.0D);
            assertTrue(mob.getNavigator().tryMoveToXYZ(34, WALK_Y, 8, 1.0D));
            PathEntity path = mob.getNavigator().getPath();
            assertNotNull(path);

            // Let pathFollow() apply the straight-line shortcut to the final waypoint in (2,0)
            mob.getNavigator().onUpdateNavigation();
            assertEquals(path.getCurrentPathLength() - 1, path.getCurrentPathIndex());
            mob.getMoveHelper().onUpdateMoveHelper();
            assertTrue(!mob.getMoveHelper().isUpdating());

            // Intermediate chunk (1,0) unloads while entity is at the edge of (0,0)
            chunkProvider.unload(1, 0);
            mob.setPosition(15.5, WALK_Y, 8.5);
            mob.getNavigator().onUpdateNavigation();

            assertTrue(
                    mob.getNavigator().noPath(),
                    "Navigation must cancel when intermediate chunk (1,0) on shortcut segment unloads");
            assertTrue(
                    !mob.getMoveHelper().isUpdating(),
                    "MoveHelper must not steer across unloaded intermediate chunk (1,0)");
        }

        /**
         * Diagonal shortcut across a 4-chunk corner: if one of the crossed chunks unloads after the shortcut advances
         * the waypoint index, segment verification must cancel navigation.
         */
        public void testDiagonalShortcutUnloadCornerChunkCancelsNavigation() {
            loadFlatChunk(0, 0, FLOOR_Y);
            loadFlatChunk(1, 0, FLOOR_Y);
            loadFlatChunk(0, 1, FLOOR_Y);
            loadFlatChunk(1, 1, FLOOR_Y);

            TestMob mob = spawnMob(12.5, WALK_Y, 12.5, 0.45F, 0.9F, 32.0D);
            assertTrue(mob.getNavigator().tryMoveToXYZ(20, WALK_Y, 20, 1.0D));
            PathEntity path = mob.getNavigator().getPath();
            assertNotNull(path);

            mob.getNavigator().onUpdateNavigation();
            assertEquals(path.getCurrentPathLength() - 1, path.getCurrentPathIndex());
            mob.getMoveHelper().onUpdateMoveHelper();

            // The shortcut touches (1,0) only at (16,16). The other three chunks stay loaded.
            chunkProvider.unload(1, 0);
            mob.setPosition(15.5, WALK_Y, 15.5);
            mob.getNavigator().onUpdateNavigation();

            assertTrue(mob.getNavigator().noPath(), "Diagonal shortcut through unloaded corner must be cancelled");
            assertTrue(!mob.getMoveHelper().isUpdating());
        }

        /**
         * Pathfinding near lava while entity boundingBox slightly overhangs into an unloaded neighbor chunk must not
         * load that chunk via Entity#handleLavaMovement() -> World#isMaterialInBB().
         */
        public void testLavaNearUnloadedBorderDoesNotLoadNeighborChunk() {
            Chunk chunk = loadFlatChunk(0, 0, FLOOR_Y);
            setBlock(chunk, 1, WALK_Y, 8, Blocks.lava);

            TestMob mob = spawnMob(0.05, WALK_Y, 8.5, 0.45F, 0.9F, 32.0D);
            PathEntity path = mob.getNavigator().getPathToXYZ(8, WALK_Y, 8);
            assertNotNull(path, "Entity near lava at border must route around lava without loading (-1,0)");
            assertReaches(path, 8, WALK_Y, 8);
            assertAllPointsInLoadedChunks(path);
        }

        /**
         * Airborne entity with canSwim=true near an unloaded border triggers PathNavigate#canNavigate() -> isInLiquid()
         * -> Entity#handleLavaMovement(), which must not load the adjacent unloaded chunk.
         */
        public void testAirborneSwimmingEntityAtUnloadedBorderDoesNotLoadNeighborChunk() {
            loadFlatChunk(0, 0, FLOOR_Y);

            TestMob mob = spawnMob(0.05, WALK_Y, 8.5, 0.45F, 0.9F, 32.0D);
            mob.getNavigator().setCanSwim(true);
            assertTrue(mob.getNavigator().tryMoveToXYZ(8, WALK_Y, 8, 1.0D));

            mob.onGround = false;
            mob.getNavigator().onUpdateNavigation();
            // Also verify calling getPathToXYZ while airborne + canSwim at border doesn't load (-1,0)
            mob.getNavigator().getPathToXYZ(8, WALK_Y, 8);
        }

        /**
         * When chunk (-1,-1) is loaded diagonally across from (0,0) while orthogonal neighbors (-1,0) and (0,-1) are
         * unloaded, an entity at (0.05, 0.05) must clamp its start point back into (0,0) instead of starting trapped in
         * (-1,-1).
         */
        public void testDiagonalLoadedChunkStartPointClampsBackToEntityChunk() {
            loadFlatChunk(0, 0, FLOOR_Y);
            loadFlatChunk(-1, -1, FLOOR_Y);

            TestMob mob = spawnMob(0.05, WALK_Y, 0.05, 0.45F, 0.9F, 32.0D);
            PathEntity path = mob.getNavigator().getPathToXYZ(8, WALK_Y, 8);
            assertNotNull(
                    path,
                    "Entity at corner with disconnected diagonal chunk loaded must still pathfind in (0,0)");
            assertReaches(path, 8, WALK_Y, 8);
            assertAllPointsInLoadedChunks(path);
            assertEquals(0, path.getPathPointFromIndex(0).xCoord >> 4);
            assertEquals(0, path.getPathPointFromIndex(0).zCoord >> 4);
        }

        /**
         * Even if a PathFinder instance is reused across searches after a chunk unloads, its per-search chunk cache
         * must be cleared so it never reads stale loaded state or accesses the unloaded chunk.
         */
        public void testReusedPathFinderDoesNotRetainStaleChunkCache() {
            loadFlatChunk(0, 0, FLOOR_Y);
            loadFlatChunk(1, 0, FLOOR_Y);

            TestMob mob = spawnMob(8.5, WALK_Y, 8.5, 0.45F, 0.9F, 32.0D);
            PathFinder finder = new PathFinder(world, true, false, false, true);
            PathEntity first = finder.createEntityPathTo(mob, 20, WALK_Y, 8, 32.0F);
            assertNotNull(first);
            assertReaches(first, 20, WALK_Y, 8);

            // Unload chunk (1,0) and reuse the exact same PathFinder instance
            chunkProvider.unload(1, 0);
            PathEntity second = finder.createEntityPathTo(mob, 20, WALK_Y, 8, 32.0F);
            if (second != null) {
                assertAllPointsInLoadedChunks(second);
                assertEquals(0, second.getFinalPathPoint().xCoord >> 4);
            }
        }

        private Chunk loadFlatChunk(int cx, int cz, int floorY) {
            Chunk chunk = new Chunk(world, cx, cz);
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    setBlock(chunk, x, floorY, z, Blocks.stone);
                }
            }
            chunkProvider.put(cx, cz, chunk);
            return chunk;
        }

        private static void setBlock(Chunk chunk, int lx, int y, int lz, Block block) {
            ExtendedBlockStorage[] storage = chunk.getBlockStorageArray();
            int section = y >> 4;
            if (storage[section] == null) {
                storage[section] = new ExtendedBlockStorage(section << 4, true);
            }
            storage[section].func_150818_a(lx, y & 15, lz, block);
        }

        private TestMob spawnMob(double x, double y, double z, float width, float height, double followRange) {
            TestMob mob = new TestMob(world, width, height, followRange);
            mob.setPosition(x, y, z);
            mob.onGround = true;
            return mob;
        }

        private void assertReaches(PathEntity path, int x, int y, int z) {
            PathPoint end = path.getFinalPathPoint();
            assertNotNull(end);
            assertEquals(x, end.xCoord, "Path end X");
            assertEquals(y, end.yCoord, "Path end Y");
            assertEquals(z, end.zCoord, "Path end Z");
        }

        private void assertAllPointsInLoadedChunks(PathEntity path) {
            for (int i = 0; i < path.getCurrentPathLength(); i++) {
                PathPoint p = path.getPathPointFromIndex(i);
                assertTrue(
                        chunkProvider.chunkExists(p.xCoord >> 4, p.zCoord >> 4),
                        "Path point (" + p.xCoord + ", " + p.yCoord + ", " + p.zCoord + ") fell into unloaded chunk");
            }
        }

        private static void setField(Class<?> owner, Object target, String name, Object value) throws Exception {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        }

        private static final class TestMob extends EntityLiving {

            TestMob(World world, float width, float height, double followRange) {
                super(world);
                this.setSize(width, height);
                this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(followRange);
            }
        }

        private static final class StrictChunkProvider implements IChunkProvider {

            final Map<Long, Chunk> loaded = new HashMap<>();

            void put(int cx, int cz, Chunk chunk) {
                loaded.put(ChunkCoordIntPair.chunkXZ2Int(cx, cz), chunk);
            }

            void unload(int cx, int cz) {
                loaded.remove(ChunkCoordIntPair.chunkXZ2Int(cx, cz));
            }

            @Override
            public boolean chunkExists(int x, int z) {
                return loaded.containsKey(ChunkCoordIntPair.chunkXZ2Int(x, z));
            }

            @Override
            public Chunk provideChunk(int x, int z) {
                Chunk chunk = loaded.get(ChunkCoordIntPair.chunkXZ2Int(x, z));
                if (chunk == null) {
                    throw new AssertionError(
                            "Pathfinding attempted to load unloaded chunk (" + x + ", " + z + ") via provideChunk!");
                }
                return chunk;
            }

            @Override
            public Chunk loadChunk(int x, int z) {
                Chunk chunk = loaded.get(ChunkCoordIntPair.chunkXZ2Int(x, z));
                if (chunk == null) {
                    throw new AssertionError(
                            "Pathfinding attempted to load unloaded chunk (" + x + ", " + z + ") via loadChunk!");
                }
                return chunk;
            }

            @Override
            public void populate(IChunkProvider provider, int x, int z) {}

            @Override
            public boolean saveChunks(boolean all, IProgressUpdate progress) {
                return true;
            }

            @Override
            public boolean unloadQueuedChunks() {
                return false;
            }

            @Override
            public boolean canSave() {
                return false;
            }

            @Override
            public String makeString() {
                return "StrictChunkProvider";
            }

            @Override
            public List<BiomeGenBase.SpawnListEntry> getPossibleCreatures(EnumCreatureType type, int x, int y, int z) {
                return Collections.emptyList();
            }

            @Override
            public ChunkPosition func_147416_a(World world, String structure, int x, int y, int z) {
                return null;
            }

            @Override
            public int getLoadedChunkCount() {
                return loaded.size();
            }

            @Override
            public void recreateStructures(int x, int z) {}

            @Override
            public void saveExtraData() {}
        }
    }
}
