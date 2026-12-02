package com.mitchej123.hodgepodge.mixins.hooks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.netty.channel.embedded.EmbeddedChannel;

/**
 * FML shares one {@link EmbeddedChannel} per mod channel and side between all players. A failed send stays in its
 * {@code lastException} and is rethrown at the next packet on that channel, which gets that player kicked. This takes
 * it out through the public {@code checkException()}, as CoreTweaks keeps transformers out of {@code io.netty}.
 */
public final class FMLSendFailures {

    private static final Logger LOG = LogManager.getLogger("Hodgepodge");
    private static final long LOG_INTERVAL_NANOS = TimeUnit.SECONDS.toNanos(60);

    /** Per channel name: one full stack trace per interval, the rest counted. */
    private static final Map<String, Throttle> THROTTLES = new ConcurrentHashMap<>();

    private FMLSendFailures() {}

    /** Takes the stored exception out of {@code channel}, or returns null if there is none. Never throws. */
    public static Throwable drain(EmbeddedChannel channel) {
        if (channel == null) {
            return null;
        }
        try {
            channel.checkException();
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    /** After a send: drains and logs its failure. Returns it, or null. */
    public static Throwable afterSend(EmbeddedChannel channel, String channelName, String target) {
        Throwable t = drain(channel);
        if (t != null) {
            reportSendFailure(channelName, target, t);
        }
        return t;
    }

    public static void reportSendFailure(String channelName, String target, Throwable t) {
        log(
                Level.ERROR,
                channelName,
                t,
                "A send on FML channel %s to %s failed; dropped it instead of kicking the next player to use the channel",
                channelName,
                target);
    }

    /** Before the channel handles something new: drains and logs a leftover failure. Returns it, or null. */
    public static Throwable dropStale(EmbeddedChannel channel, String channelName, String before) {
        Throwable t = drain(channel);
        if (t != null) {
            reportStale(channelName, before, t);
        }
        return t;
    }

    public static void reportStale(String channelName, String before, Throwable t) {
        log(
                Level.WARN,
                channelName,
                t,
                "FML channel %s still held an exception from an earlier failed send; dropped it before %s",
                channelName,
                before);
    }

    private static void log(Level level, String channelName, Throwable t, String message, Object... args) {
        if (!LOG.isEnabled(level)) {
            return;
        }
        Throttle throttle = THROTTLES.computeIfAbsent(String.valueOf(channelName), k -> new Throttle());
        int suppressed = throttle.tryLog(System.nanoTime());
        if (suppressed < 0) {
            return;
        }
        String text = String.format(message, args);
        if (suppressed > 0) {
            text += " (" + suppressed + " more on this channel since the last report)";
        }
        LOG.log(level, text, t);
    }

    /** For tests: forget the log throttles. */
    static void resetThrottles() {
        THROTTLES.clear();
    }

    private static final class Throttle {

        private long lastLog;
        private boolean logged;
        private int suppressed;

        /** Returns the number suppressed since the last report if this one should be logged, else -1. */
        synchronized int tryLog(long now) {
            if (logged && now - lastLog < LOG_INTERVAL_NANOS) {
                suppressed++;
                return -1;
            }
            logged = true;
            lastLog = now;
            int n = suppressed;
            suppressed = 0;
            return n;
        }
    }
}
