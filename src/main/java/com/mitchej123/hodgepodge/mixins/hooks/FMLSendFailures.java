package com.mitchej123.hodgepodge.mixins.hooks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.netty.channel.embedded.EmbeddedChannel;

/**
 * Keeps a failed outbound send on one of FML's shared {@link EmbeddedChannel}s from reaching an unrelated packet.
 *
 * <p>
 * FML keeps one {@code EmbeddedChannel} per mod channel and side, shared by every player. A send that fails (a mod's
 * encoder throwing, a missing or half-built target such as a FakePlayer) is stored in the channel's
 * {@code lastException} and rethrown by the next {@code writeInbound}, {@code writeOutbound} or {@code checkException}
 * on that channel, whoever calls it. {@code FMLProxyPacket.processPacket} then kicks the player whose packet happened
 * to come next with "A fatal error has occured, this connection is terminated". {@link #drain} takes that exception out
 * through the public {@code checkException()}, so it works on every Netty 4.0.x and needs no mixin into
 * {@code io.netty} (which CoreTweaks excludes from transformers in the pack).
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

    /**
     * Call right after a send on {@code channel}: a failure is logged against that send instead of being left for the
     * next packet. Returns the failure, or null.
     */
    public static Throwable afterSend(EmbeddedChannel channel, String channelName, String target) {
        Throwable t = drain(channel);
        if (t != null) {
            reportSendFailure(channelName, target, t);
        }
        return t;
    }

    /** Logs {@code t} as the failure of a send on {@code channelName} to {@code target}. */
    public static void reportSendFailure(String channelName, String target, Throwable t) {
        log(
                Level.ERROR,
                channelName,
                t,
                "A send on FML channel %s to %s failed; dropped it instead of kicking the next player to use the channel",
                channelName,
                target);
    }

    /**
     * Call before {@code channel} handles something new (an inbound packet, {@code generatePacketFrom}): an exception
     * still stored there comes from an earlier send, not from what comes next, so it is logged and dropped. Returns the
     * stale exception, or null.
     */
    public static Throwable dropStale(EmbeddedChannel channel, String channelName, String before) {
        Throwable t = drain(channel);
        if (t != null) {
            reportStale(channelName, before, t);
        }
        return t;
    }

    /** Logs {@code t} as a leftover failure dropped from {@code channelName} before {@code before}. */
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
        Throttle throttle = THROTTLES.computeIfAbsent(String.valueOf(channelName), k -> new Throttle());
        int suppressed = throttle.tryLog(System.nanoTime());
        if (suppressed < 0 || !LOG.isEnabled(level)) {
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
