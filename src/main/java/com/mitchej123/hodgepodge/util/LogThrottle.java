package com.mitchej123.hodgepodge.util;

/** Keeps a repeated problem from flooding the log, without hiding how often it occurs. */
public final class LogThrottle {

    /** Returned by {@link #tryLog(long)} when the report must not be logged. */
    public static final int SUPPRESSED = -1;

    private final long intervalNanos;
    private long lastLog;
    private boolean logged;
    private int suppressed;

    public LogThrottle(long intervalNanos) {
        this.intervalNanos = intervalNanos;
    }

    /** Returns the number suppressed since the last report if this one should be logged, else {@link #SUPPRESSED}. */
    public synchronized int tryLog(long now) {
        if (logged && now - lastLog < intervalNanos) {
            suppressed++;
            return SUPPRESSED;
        }
        logged = true;
        lastLog = now;
        int n = suppressed;
        suppressed = 0;
        return n;
    }
}
