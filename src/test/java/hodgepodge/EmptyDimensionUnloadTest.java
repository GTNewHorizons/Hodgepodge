package hodgepodge;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.stream.Stream;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Bootstrap;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.ForgeChunkManager;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.mockito.MockedStatic;

import com.google.common.collect.ImmutableSetMultimap;
import com.mitchej123.hodgepodge.config.SpeedupsConfig;

import cpw.mods.fml.common.Loader;

class EmptyDimensionUnloadTest {

    @TestFactory
    Stream<DynamicTest> emptyDimensionUnload() throws Exception {
        return MixinScenarios.run(getClass());
    }

    public static class Scenarios {

        private static final int TEST_DIM = 42;
        private static final int GRACE_TICKS = 100;

        private MockedStatic<Loader> loaderLookup;
        private MockedStatic<DimensionManager> dimManager;
        private WorldServer world;
        private ChunkProviderServer cps;
        private boolean prevConfig;

        public void setUp() throws Exception {
            prevConfig = SpeedupsConfig.unloadEmptyDimensions;
            SpeedupsConfig.unloadEmptyDimensions = true;

            loaderLookup = mockStatic(Loader.class);
            loaderLookup.when(Loader::instance).thenReturn(mock(Loader.class));
            Bootstrap.func_151354_b();

            dimManager = mockStatic(DimensionManager.class);
            dimManager.when(() -> DimensionManager.isDimensionRegistered(TEST_DIM)).thenReturn(true);
            dimManager.when(() -> DimensionManager.shouldLoadSpawn(TEST_DIM)).thenReturn(false);

            world = mock(WorldServer.class);
            WorldProvider provider = mock(WorldProvider.class);
            provider.dimensionId = TEST_DIM;
            setField(World.class, world, "provider", provider);
            setField(World.class, world, "playerEntities", new ArrayList<EntityPlayer>());
            when(world.getPersistentChunks()).thenReturn(ImmutableSetMultimap.of());

            IChunkProvider generator = mock(IChunkProvider.class);
            when(generator.unloadQueuedChunks()).thenReturn(false);
            cps = new ChunkProviderServer(world, null, generator);
        }

        public void tearDown() {
            SpeedupsConfig.unloadEmptyDimensions = prevConfig;
            if (dimManager != null) dimManager.close();
            if (loaderLookup != null) loaderLookup.close();
        }

        public void testUnloadsEmptyDimensionAfterGracePeriod() {
            tick(GRACE_TICKS - 1);
            assertNeverUnloaded();

            cps.unloadQueuedChunks();
            dimManager.verify(() -> DimensionManager.unloadWorld(TEST_DIM), times(1));
        }

        public void testRespectsKeepLoadedDimension() {
            dimManager.when(() -> DimensionManager.shouldLoadSpawn(TEST_DIM)).thenReturn(true);
            tick(GRACE_TICKS * 2);
            assertNeverUnloaded();
        }

        public void testUnregisteredDimensionIsSkippedWithoutThrowing() {
            dimManager.when(() -> DimensionManager.isDimensionRegistered(TEST_DIM)).thenReturn(false);
            dimManager.when(() -> DimensionManager.shouldLoadSpawn(TEST_DIM))
                    .thenThrow(new IllegalArgumentException("dimension not registered"));
            tick(GRACE_TICKS * 2);
            assertNeverUnloaded();
        }

        public void testRespectsPlayersAndResetsGraceCounter() {
            tick(GRACE_TICKS - 10);

            world.playerEntities.add(mock(EntityPlayer.class));
            cps.unloadQueuedChunks();
            world.playerEntities.clear();

            tick(GRACE_TICKS - 1);
            assertNeverUnloaded();

            cps.unloadQueuedChunks();
            dimManager.verify(() -> DimensionManager.unloadWorld(TEST_DIM), times(1));
        }

        public void testLoadedChunksResetGraceCounter() {
            tick(GRACE_TICKS - 10);

            cps.loadedChunks.add(mock(Chunk.class));
            cps.unloadQueuedChunks();
            cps.loadedChunks.clear();

            tick(GRACE_TICKS - 1);
            assertNeverUnloaded();

            cps.unloadQueuedChunks();
            dimManager.verify(() -> DimensionManager.unloadWorld(TEST_DIM), times(1));
        }

        public void testPersistentChunksBlockAndResetGraceCounter() {
            tick(GRACE_TICKS - 10);

            when(world.getPersistentChunks()).thenReturn(
                    ImmutableSetMultimap.of(new ChunkCoordIntPair(0, 0), mock(ForgeChunkManager.Ticket.class)));
            tick(GRACE_TICKS);
            assertNeverUnloaded();

            when(world.getPersistentChunks()).thenReturn(ImmutableSetMultimap.of());
            tick(GRACE_TICKS - 1);
            assertNeverUnloaded();

            cps.unloadQueuedChunks();
            dimManager.verify(() -> DimensionManager.unloadWorld(TEST_DIM), times(1));
        }

        public void testRespectsLevelSaving() {
            world.levelSaving = true;
            tick(GRACE_TICKS * 2);
            assertNeverUnloaded();
        }

        public void testRespectsConfigDisabled() {
            SpeedupsConfig.unloadEmptyDimensions = false;
            tick(GRACE_TICKS * 2);
            assertNeverUnloaded();
        }

        private void tick(int count) {
            for (int i = 0; i < count; i++) {
                cps.unloadQueuedChunks();
            }
        }

        private void assertNeverUnloaded() {
            dimManager.verify(() -> DimensionManager.unloadWorld(anyInt()), never());
        }

        private static void setField(Class<?> owner, Object target, String name, Object value) throws Exception {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        }
    }
}
