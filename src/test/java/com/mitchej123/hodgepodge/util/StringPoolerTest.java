package com.mitchej123.hodgepodge.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

class StringPoolerTest {

    private final StringPooler pooler = new StringPooler.CachePooler();

    @Test
    void repeatedStringsShareOneInstance() {
        for (String name : new String[] { "", "id", "Count", "tag" }) {
            String first = pooler.getString(new String(name));
            assertSame(first, pooler.getString(new String(name)));
        }
    }

    @Test
    void stringsWithTheSameHashStayDistinct() {
        String first = pooler.getString("Aa");
        String second = pooler.getString("BB");
        assertEquals("Aa", first);
        assertEquals("BB", second);
        assertSame(first, pooler.getString(new String("Aa")));
        assertSame(second, pooler.getString(new String("BB")));
    }

    @Test
    void commonStringsStaySharedAfterManyOthers() {
        for (int i = 0; i < 300_000; i++) pooler.getString("other" + i);
        String[] common = new String[4_000];
        for (int pass = 0; pass < 10; pass++) {
            for (int i = 0; i < common.length; i++) common[i] = pooler.getString("common" + i);
        }
        int shared = 0;
        for (int i = 0; i < common.length; i++) {
            if (pooler.getString("common" + i) == common[i]) shared++;
        }
        assertTrue(shared > common.length * 0.98, shared + " of " + common.length + " are shared");
    }

    @Test
    void concurrentLookupsReturnEqualStrings() {
        IntStream.range(0, 200_000).parallel().forEach(i -> {
            String name = "name" + i % 50_000;
            assertEquals(name, pooler.getString(name));
        });
    }
}
