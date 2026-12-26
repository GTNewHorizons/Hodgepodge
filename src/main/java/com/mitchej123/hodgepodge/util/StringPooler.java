package com.mitchej123.hodgepodge.util;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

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
     * Keeps recently used strings in a table of limited size, so commonly repeated strings share one instance. It needs
     * no locks for lookups: strings are immutable, and threads racing for a slot can only cause extra copies of a
     * string.
     */
    static class CachePooler extends StringPooler {

        private static final int MIN_BITS = 15;
        static final int MAX_BITS = 17;
        // A string can be in any of this many neighboring slots
        private static final int WAYS = 4;
        static final int MAX_LENGTH = 512;

        Table table = new Table(MIN_BITS);

        @Override
        public String getString(String s) {
            final Table table = this.table;
            final int hash = Table.hash(s);
            final int slot = hash >>> table.shift;
            if (table.hashes[slot] == hash) {
                final String cached = table.strings[slot];
                if (s.equals(cached)) return cached;
            }
            return findOrAdd(table, s, hash, slot);
        }

        private String findOrAdd(Table table, String s, int hash, int slot) {
            if (s.length() > MAX_LENGTH) return s;
            for (int i = 1; i < WAYS; i++) {
                if (table.hashes[slot ^ i] == hash) {
                    final String cached = table.strings[slot ^ i];
                    if (s.equals(cached)) return cached;
                }
            }
            table.add(s, hash, slot);
            // A small table is faster while there are few strings, and a sparse one keeps nearly all of them shared
            if (table.shift > 32 - MAX_BITS && table.size.get() > table.strings.length / 4) grow(table);
            return s;
        }

        synchronized void grow(Table full) {
            // Another thread may have replaced it already
            if (table == full) table = new Table(full);
        }

        static class Table {

            final String[] strings;
            // Hashes of the strings, so that looking for a new string does not have to load the others
            private final int[] hashes;
            private final int shift;
            // Number of slots in use, only updated the first time a slot is filled
            private final AtomicInteger size = new AtomicInteger();

            private Table(int bits) {
                strings = new String[1 << bits];
                hashes = new int[1 << bits];
                shift = 32 - bits;
            }

            /** Copies the strings to a table twice as large */
            private Table(Table old) {
                this(33 - old.shift);
                for (String s : old.strings) {
                    if (s == null) continue;
                    final int hash = hash(s);
                    add(s, hash, hash >>> shift);
                }
            }

            private static int hash(String s) {
                // Spreads out similar strings, such as numbered names, which have close hash codes
                return s.hashCode() * 0x9E3779B9;
            }

            private void add(String s, int hash, int slot) {
                final int target = findTarget(slot);
                hashes[target] = hash;
                strings[target] = s;
            }

            private int findTarget(int slot) {
                for (int i = 0; i < WAYS; i++) {
                    if (strings[slot ^ i] == null) {
                        size.incrementAndGet();
                        return slot ^ i;
                    }
                }
                // Replacing a random one lets common strings settle in different slots
                return slot ^ ThreadLocalRandom.current().nextInt(WAYS);
            }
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
