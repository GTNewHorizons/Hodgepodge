package hodgepodge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import net.minecraft.init.Bootstrap;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.gen.layer.GenLayer;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.mockito.MockedStatic;

import com.mitchej123.hodgepodge.Common;

import cpw.mods.fml.common.Loader;

class InvalidBiomeRainfallTest {

    @TestFactory
    Stream<DynamicTest> rainfall() throws Exception {
        return MixinScenarios.run(getClass());
    }

    public static class Scenarios {

        private static final int CHUNK_WIDTH = 16;
        private static final int CHUNK_AREA = CHUNK_WIDTH * CHUNK_WIDTH;
        private static final int AREA_X = 320;
        private static final int AREA_Z = -480;

        // Reports are limited per biome id for the whole JVM, so no two scenarios can share an id.
        private static final int UNREGISTERED_ID_FOR_VALUE = 200;
        private static final int UNREGISTERED_ID_FOR_REPORT = 201;

        private final CapturingAppender appender = new CapturingAppender();
        private MockedStatic<Loader> loaderLookup;

        public void setUp() {
            loaderLookup = mockStatic(Loader.class);
            loaderLookup.when(Loader::instance).thenReturn(mock(Loader.class));
            Bootstrap.func_151354_b();
            appender.start();
            ((Logger) Common.log).addAppender(appender);
        }

        public void tearDown() {
            ((Logger) Common.log).removeAppender(appender);
            appender.stop();
            if (loaderLookup != null) loaderLookup.close();
        }

        public void testUnregisteredBiomeGetsTheRainfallOfPlains() throws Exception {
            int[] ids = chunkOf(BiomeGenBase.swampland.biomeID);
            ids[1] = unregistered(UNREGISTERED_ID_FOR_VALUE);

            float[] rainfall = rainfallOf(ids);

            assertEquals(rainfallOf(BiomeGenBase.swampland), rainfall[0]);
            assertEquals(rainfallOf(BiomeGenBase.plains), rainfall[1]);
            assertEquals(rainfallOf(BiomeGenBase.swampland), rainfall[2]);
        }

        public void testUnregisteredBiomeIsReportedOnceWithItsOrigin() throws Exception {
            rainfallOf(chunkOf(unregistered(UNREGISTERED_ID_FOR_REPORT)));

            assertEquals(1, appender.events.size(), "a whole chunk of one bad id must give one report");
            LogEvent report = appender.events.get(0);
            assertEquals(Level.ERROR, report.getLevel());
            String message = report.getMessage().getFormattedMessage();
            assertTrue(message.contains("id " + UNREGISTERED_ID_FOR_REPORT), message);
            assertTrue(message.contains("x=" + AREA_X + ", z=" + AREA_Z), message);
            assertNotNull(report.getThrown(), "the report has no stack trace");
            assertTrue(
                    Arrays.stream(report.getThrown().getStackTrace())
                            .anyMatch(frame -> frame.getClassName().equals(Scenarios.class.getName())),
                    "the stack trace does not show the caller");
        }

        public void testRegisteredBiomesAreNotReported() throws Exception {
            float[] rainfall = rainfallOf(chunkOf(BiomeGenBase.swampland.biomeID));

            assertEquals(rainfallOf(BiomeGenBase.swampland), rainfall[0]);
            assertTrue(appender.events.isEmpty(), "a registered biome was reported as invalid");
        }

        private static int unregistered(int id) {
            assertNull(BiomeGenBase.getBiome(id), "the test needs an id with no registered biome");
            return id;
        }

        private static int[] chunkOf(int biomeId) {
            int[] ids = new int[CHUNK_AREA];
            Arrays.fill(ids, biomeId);
            return ids;
        }

        private static float rainfallOf(BiomeGenBase biome) {
            return (float) biome.getIntRainfall() / 65536.0F;
        }

        private static float[] rainfallOf(int[] biomeIds) throws Exception {
            WorldChunkManager manager = new WorldChunkManager() {};
            Field layer = WorldChunkManager.class.getDeclaredField("biomeIndexLayer");
            layer.setAccessible(true);
            layer.set(manager, new FixedLayer(biomeIds));
            return manager.getRainfall(null, AREA_X, AREA_Z, CHUNK_WIDTH, CHUNK_WIDTH);
        }

        private static final class FixedLayer extends GenLayer {

            private final int[] biomeIds;

            private FixedLayer(int[] biomeIds) {
                super(1L);
                this.biomeIds = biomeIds;
            }

            @Override
            public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
                return biomeIds;
            }
        }

        private static final class CapturingAppender extends AbstractAppender {

            private final List<LogEvent> events = new ArrayList<>();

            private CapturingAppender() {
                super("InvalidBiomeRainfallTest", null, null);
            }

            @Override
            public void append(LogEvent event) {
                events.add(event);
            }
        }
    }
}
