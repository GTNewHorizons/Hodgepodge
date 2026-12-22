package com.mitchej123.hodgepodge.mixins.hooks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import com.mitchej123.hodgepodge.Common;
import com.mitchej123.hodgepodge.util.LogThrottle;

/** Makes biome ids without a registered biome visible in the log, as the game continues with plain's rainfall */
public final class InvalidBiomeReports {

    private static final long LOG_INTERVAL_NANOS = TimeUnit.SECONDS.toNanos(60);

    private static final Map<Integer, LogThrottle> THROTTLES = new ConcurrentHashMap<>();

    private InvalidBiomeReports() {}

    public static void reportRainfall(int biomeId, int areaX, int areaZ) {
        LogThrottle throttle = THROTTLES
                .computeIfAbsent(Integer.valueOf(biomeId), k -> new LogThrottle(LOG_INTERVAL_NANOS));
        int suppressed = throttle.tryLog(System.nanoTime());
        if (suppressed == LogThrottle.SUPPRESSED) {
            return;
        }
        Common.log.error(
                "No biome is registered for id {} in the area at x={}, z={}; used the rainfall of plains ({} more for this id since the last report)",
                biomeId,
                areaX,
                areaZ,
                suppressed,
                new Throwable("Called from"));
    }
}
