package com.mitchej123.hodgepodge.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LogThrottleTest {

    private static final long INTERVAL = 100L;

    @Test
    void firstReportIsLogged() {
        LogThrottle throttle = new LogThrottle(INTERVAL);
        assertEquals(0, throttle.tryLog(0L));
    }

    @Test
    void reportsInsideTheIntervalAreCountedInTheNextOne() {
        LogThrottle throttle = new LogThrottle(INTERVAL);
        throttle.tryLog(0L);
        assertEquals(LogThrottle.SUPPRESSED, throttle.tryLog(1L));
        assertEquals(LogThrottle.SUPPRESSED, throttle.tryLog(INTERVAL - 1L));
        assertEquals(2, throttle.tryLog(INTERVAL));
    }

    @Test
    void theCountRestartsAfterEachReport() {
        LogThrottle throttle = new LogThrottle(INTERVAL);
        throttle.tryLog(0L);
        throttle.tryLog(1L);
        throttle.tryLog(INTERVAL);
        assertEquals(0, throttle.tryLog(2L * INTERVAL));
    }
}
