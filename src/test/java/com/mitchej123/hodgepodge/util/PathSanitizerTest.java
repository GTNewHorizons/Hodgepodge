package com.mitchej123.hodgepodge.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import com.google.common.base.Strings;

class PathSanitizerTest {

    private static final String EXTENSION = "-1a2b.txt";

    @Test
    void validNameIsUnchanged() {
        assertEquals("Junit Test World.txt", PathSanitizer.sanitizePortableFileName("Junit Test World.txt"));
    }

    @Test
    void nonPortableCharactersBecomeDashes() {
        assertEquals(
                "a-b-c-d-e-f-g-h-i-j-k-l-m-n-o-p.txt",
                PathSanitizer.sanitizePortableFileName(
                        "a\u200Bb\uE000c\u2028d\u2029e/f:g<h>i\"j\\k|l?m*n\u0001o\uD800p.txt"));
    }

    @Test
    void unicodeSpacesInsideTheNameBecomeOnePlainSpace() {
        assertEquals("a b.txt", PathSanitizer.sanitizePortableFileName("a\u00A0\u2003b.txt"));
    }

    @Test
    void longNameWithoutExtensionIsCut() {
        assertEquals(
                Strings.repeat("a", PathSanitizer.MAX_NAME_BYTES),
                PathSanitizer.sanitizePortableFileName(Strings.repeat("a", PathSanitizer.MAX_NAME_BYTES + 1)));
    }

    @Test
    void cutKeepsMultiByteCharactersWhole() {
        final String fittingStart = Strings.repeat("a", PathSanitizer.MAX_NAME_BYTES - 1);
        assertEquals(fittingStart, PathSanitizer.sanitizePortableFileName(fittingStart + "é"));
    }

    @Test
    void extensionLongerThanTheLimitIsCut() {
        assertEquals(
                "a." + Strings.repeat("b", PathSanitizer.MAX_NAME_BYTES - "a.".length()),
                PathSanitizer.sanitizePortableFileName("a." + Strings.repeat("b", PathSanitizer.MAX_NAME_BYTES + 1)));
    }

    @Test
    void windowsReservedNamesGetADashFirst() {
        assertEquals("-CON", PathSanitizer.sanitizePortableFileName("CON"));
        assertEquals("-con.txt", PathSanitizer.sanitizePortableFileName("con.txt"));
        assertEquals("-COM1.txt", PathSanitizer.sanitizePortableFileName("COM1.txt"));
        assertEquals("-LPT¹.txt", PathSanitizer.sanitizePortableFileName("LPT¹.txt"));
    }

    @Test
    void reservedNameWithAnOverlyLongExtensionIsMarkedAndFits() {
        final String fileName = PathSanitizer
                .sanitizePortableFileName("CON." + Strings.repeat("x", PathSanitizer.MAX_NAME_BYTES + 1));
        assertTrue(fileName.startsWith(PathSanitizer.UNSAFE_PART_MARK), fileName);
        assertTrue(fileName.getBytes(StandardCharsets.UTF_8).length <= PathSanitizer.MAX_NAME_BYTES, fileName);
        assertEquals(fileName, PathSanitizer.sanitizePortableFileName(fileName));
    }

    @Test
    void trailingDotsBecomeDashes() {
        assertEquals("foo--", PathSanitizer.sanitizePortableFileName("foo.."));
    }

    @Test
    void illegalCharactersBecomeDashesInTheSimpleSanitizer() {
        assertEquals("a-b-c-d-e-f-g-h-i-j-k", PathSanitizer.sanitizeFileName("a/b\\c<d>e:f\"g|h?i*j\0k"));
    }

    @Test
    void leadingSpacesAreRemoved() {
        assertEquals("foo.txt", PathSanitizer.sanitizePortableFileName(" foo.txt"));
    }

    @Test
    void trailingSpacesBeforeTheExtensionBecomeOneDash() {
        assertEquals("foo-.txt", PathSanitizer.sanitizePortableFileName("foo \u3000.txt"));
    }

    @Test
    void trailingSpacesWithoutExtensionBecomeOneDash() {
        assertEquals("foo-", PathSanitizer.sanitizePortableFileName("foo  "));
    }

    @Test
    void baseNameOfOnlySpacesIsRemoved() {
        assertEquals(".txt", PathSanitizer.sanitizePortableFileName("   .txt"));
    }

    @Test
    void nameOfOnlySpacesBecomesEmpty() {
        assertEquals("", PathSanitizer.sanitizePortableFileName("   "));
    }

    @Test
    void trailingSpaceLeftByTheCutBecomesOneDash() {
        final String keptEnd = PathSanitizer.UNSAFE_PART_MARK + ".txt";
        final String keptStart = Strings.repeat("a", PathSanitizer.MAX_NAME_BYTES - keptEnd.length());
        final String longName = keptStart + " " + Strings.repeat("b", 10) + ".txt";
        assertEquals(keptStart + keptEnd, PathSanitizer.sanitizePortableFileName(longName));
    }

    @Test
    void extensionIsKeptOnALongBaseName() {
        final String fileName = PathSanitizer
                .sanitizePortableFileName(Strings.repeat("é", PathSanitizer.MAX_NAME_BYTES), EXTENSION);
        assertTrue(fileName.endsWith(EXTENSION), fileName);
        assertTrue(fileName.getBytes(StandardCharsets.UTF_8).length <= PathSanitizer.MAX_NAME_BYTES, fileName);
    }

    @Test
    void trailingSpaceBeforeTheGivenExtensionBecomesOneDash() {
        assertEquals("foo-" + EXTENSION, PathSanitizer.sanitizePortableFileName("foo ", EXTENSION));
    }

    @Test
    void baseNameWithADotIsCutBeforeTheGivenExtension() {
        final String dottedStart = "a.";
        final String cutBaseName = dottedStart
                + Strings.repeat("b", PathSanitizer.MAX_NAME_BYTES - dottedStart.length() - EXTENSION.length());
        assertEquals(
                cutBaseName + EXTENSION,
                PathSanitizer.sanitizePortableFileName(
                        dottedStart + Strings.repeat("b", PathSanitizer.MAX_NAME_BYTES),
                        EXTENSION));
    }
}
