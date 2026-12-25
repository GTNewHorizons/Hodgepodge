package com.mitchej123.hodgepodge.util;

import java.util.concurrent.ThreadLocalRandom;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.common.collect.Interner;
import com.google.common.collect.Interners;
import com.mitchej123.hodgepodge.config.TweaksConfig;

@SuppressWarnings("UnstableApiUsage")
public class StringPooler {

    public static StringPooler INSTANCE;
    private static final Logger LOGGER = LogManager.getLogger("HodgepodgeStringPooler");

    protected StringPooler() {}

    public static void setupPooler() {
        if (INSTANCE != null) {
            throw new IllegalStateException("Pooler already set up");
        }
        String label = switch (TweaksConfig.stringPoolMode) {
            case 0 -> " (JVM)";
            case 1 -> " (cache)";
            case 2 -> " (Guava weak)";
            default -> " (unknown)";
        };
        LOGGER.info("Setting up string pooler: {}", label);

        INSTANCE = switch (TweaksConfig.stringPoolMode) {
            case 0 -> new StringPooler();
            case 1 -> new CachePooler();
            case 2 -> new GuavaPooler();
            default -> throw new IllegalArgumentException("Invalid mode");
        };
    }

    public String getString(String s) {
        return s.intern();
    }

    /**
     * Keeps recently used strings in a table of fixed size, so commonly repeated strings share one instance. It needs
     * no locks: strings are immutable, and threads racing for a slot can only cause extra copies of a string.
     */
    static class CachePooler extends StringPooler {

        private static final int BITS = 15;
        // A string can be in any of this many neighboring slots
        private static final int WAYS = 4;
        private static final int MAX_LENGTH = 512;

        private final String[] table = new String[1 << BITS];
        // Hashes of the strings in the table, so that looking for a new string does not have to load the others
        private final int[] hashes = new int[1 << BITS];

        @Override
        public String getString(String s) {
            // Spreads out similar strings, such as numbered names, which have close hash codes
            final int hash = s.hashCode() * 0x9E3779B9;
            final int slot = hash >>> 32 - BITS;
            if (hashes[slot] == hash) {
                final String cached = table[slot];
                if (s.equals(cached)) return cached;
            }
            return findOrAdd(s, hash, slot);
        }

        private String findOrAdd(String s, int hash, int slot) {
            if (s.length() > MAX_LENGTH) return s;
            for (int i = 1; i < WAYS; i++) {
                if (hashes[slot ^ i] == hash) {
                    final String cached = table[slot ^ i];
                    if (s.equals(cached)) return cached;
                }
            }
            final int target = findTarget(slot);
            hashes[target] = hash;
            table[target] = s;
            return s;
        }

        private int findTarget(int slot) {
            for (int i = 0; i < WAYS; i++) {
                if (table[slot ^ i] == null) return slot ^ i;
            }
            // Replacing a random one lets common strings settle in different slots
            return slot ^ ThreadLocalRandom.current().nextInt(WAYS);
        }
    }

    static class GuavaPooler extends StringPooler {

        private final Interner<String> pool = Interners.newWeakInterner();

        @Override
        public String getString(String s) {
            return pool.intern(s);
        }
    }

}
