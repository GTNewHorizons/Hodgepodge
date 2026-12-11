package com.mitchej123.hodgepodge.util;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;

/**
 * Utilities for sanitizing file paths generated with user input
 */
public final class PathSanitizer {

    // This class just has some static utilities
    private PathSanitizer() {}

    // On Linux it's just /, macOS forbids / and :
    // On Windows it's <>:"/\|?*
    private static final Pattern ILLEGAL_FILE_NAME_CHARS = Pattern.compile("[/\\\\<>:\"|?*]");

    /**
     * Linux and Android do not accept these characters in a file name.
     */
    private static final String LINUX_FORBIDDEN_CHARS = "/\\x00";
    /**
     * macOS does not accept these characters in a file name.
     */
    private static final String MACOS_FORBIDDEN_CHARS = "/:\\x00";
    /**
     * Windows does not accept these characters in a file name.
     *
     * @see <a href="https://learn.microsoft.com/windows/win32/fileio/naming-a-file">Naming Files, Paths, and
     *      Namespaces</a>
     */
    private static final String WINDOWS_FORBIDDEN_CHARS = "<>:\"/\\\\|?*\\x00-\\x1F";
    /**
     * UTF-8 cannot encode an unpaired surrogate.
     */
    private static final String UNPAIRED_SURROGATE = "\\p{Cs}";
    /**
     * You cannot see these characters in a file name.
     */
    private static final String INVISIBLE_CHARS = "\\p{Cc}\\p{Cf}\\p{Co}\\p{Zl}\\p{Zp}";
    /**
     * Characters to replace in a portable file name.
     */
    private static final Pattern NON_PORTABLE_CHARS = Pattern.compile(
            "[" + LINUX_FORBIDDEN_CHARS
                    + MACOS_FORBIDDEN_CHARS
                    + WINDOWS_FORBIDDEN_CHARS
                    + UNPAIRED_SURROGATE
                    + INVISIBLE_CHARS
                    + "]");
    /**
     * A sequence of spaces of any type looks like one plain space, but it is difficult to type in a path.
     */
    private static final Pattern UNICODE_SPACES = Pattern.compile("\\p{Zs}+");
    /**
     * Spaces at the end of a base name are difficult to see. A mark keeps the name distinct from the same name without
     * them.
     */
    private static final Pattern TRAILING_SPACES = Pattern.compile(" +$");
    /**
     * Windows maps these names to devices, even with an extension.
     *
     * @see <a href="https://learn.microsoft.com/windows/win32/fileio/naming-a-file">Naming Files, Paths, and
     *      Namespaces</a>
     */
    private static final Pattern WINDOWS_RESERVED_NAME = Pattern
            .compile("(CON|PRN|AUX|NUL|(COM|LPT)[0-9\\u00B9\\u00B2\\u00B3])(\\..*)?", Pattern.CASE_INSENSITIVE);
    /**
     * The Windows shell and user interface reject a name that ends with a space or a dot.
     *
     * @see <a href="https://learn.microsoft.com/windows/win32/fileio/naming-a-file">Naming Files, Paths, and
     *      Namespaces</a>
     */
    private static final Pattern TRAILING_SPACE_OR_DOT = Pattern.compile("[ .](?=[ .]*$)");
    /**
     * Linux, macOS and Android limit a name to 255 UTF-8 bytes, and Windows to 255 UTF-16 units, which 255 UTF-8 bytes
     * never exceed. The game limits what a player types, but not what other tools or mods write.
     */
    public static final int MAX_NAME_BYTES = 255;
    /**
     * Marks the place where a part of a file name was not safe.
     */
    public static final String UNSAFE_PART_MARK = "-";

    /**
     * Replaces all illegal characters (including directory separators) for a file name from input with dashes.
     *
     * @param input The untrusted file name
     * @return A name that can be trusted to be safe for file reading/creation
     */
    public static String sanitizeFileName(String input) {
        return ILLEGAL_FILE_NAME_CHARS.matcher(input).replaceAll(UNSAFE_PART_MARK).replace("\0", UNSAFE_PART_MARK);
    }

    /**
     * Makes a file name from input safe on Linux, macOS, Windows and Android.
     *
     * @param input The untrusted file name
     * @return A name that can be trusted to be safe for file reading/creation
     */
    public static String sanitizePortableFileName(String input) {
        final String name = replaceNonPortableChars(input);
        final String baseName = FilenameUtils.removeExtension(name);
        final String extension = name.substring(baseName.length());
        return sanitizePortableFileName(baseName, extension);
    }

    /**
     * Makes a file name from a base name and an extension safe on Linux, macOS, Windows and Android.
     *
     * @param baseName  The untrusted name without its extension
     * @param extension Kept at the end of the name regardless of truncations
     * @return A name that can be trusted to be safe for file reading/creation
     */
    public static String sanitizePortableFileName(String baseName, String extension) {
        final String safeBaseName = replaceNonPortableChars(baseName);
        final String safeExtension = replaceNonPortableChars(extension);
        String name = truncateBaseName(safeBaseName, safeExtension);
        name = WINDOWS_RESERVED_NAME.matcher(name).matches()
                ? truncateBaseName(UNSAFE_PART_MARK + safeBaseName, safeExtension)
                : name;
        return TRAILING_SPACE_OR_DOT.matcher(name).replaceAll(UNSAFE_PART_MARK);
    }

    private static String replaceNonPortableChars(String text) {
        return NON_PORTABLE_CHARS.matcher(UNICODE_SPACES.matcher(text).replaceAll(" ")).replaceAll(UNSAFE_PART_MARK);
    }

    private static String truncateBaseName(String baseName, String extension) {
        final String keptBaseName = markTrailingSpaces(StringUtils.stripStart(baseName, " "));
        final int baseMaxBytes = MAX_NAME_BYTES - extension.getBytes(StandardCharsets.UTF_8).length;
        if (baseMaxBytes < 0) return truncateUtf8(keptBaseName + extension, MAX_NAME_BYTES);
        return markTrailingSpaces(truncateUtf8(keptBaseName, baseMaxBytes)) + extension;
    }

    private static String markTrailingSpaces(String baseName) {
        return TRAILING_SPACES.matcher(baseName).replaceFirst(UNSAFE_PART_MARK);
    }

    private static String truncateUtf8(String name, int maxBytes) {
        final ByteBuffer bytes = ByteBuffer.allocate(maxBytes);
        StandardCharsets.UTF_8.newEncoder().encode(CharBuffer.wrap(name), bytes, true);
        bytes.flip();
        return StandardCharsets.UTF_8.decode(bytes).toString();
    }
}
