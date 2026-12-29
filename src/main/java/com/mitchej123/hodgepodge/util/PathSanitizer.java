package com.mitchej123.hodgepodge.util;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.apache.commons.io.FilenameUtils;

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
    private static final int MAX_NAME_BYTES = 255;

    /**
     * Replaces all illegal characters (including directory separators) for a file name from input with dashes.
     *
     * @param input The untrusted file name
     * @return A name that can be trusted to be safe for file reading/creation
     */
    public static String sanitizeFileName(String input) {
        return ILLEGAL_FILE_NAME_CHARS.matcher(input).replaceAll("-").replace('\0', '-');
    }

    /**
     * Makes a file name from input safe on Linux, macOS, Windows and Android.
     *
     * @param input The untrusted file name
     * @return A name that can be trusted to be safe for file reading/creation
     */
    public static String sanitizePortableFileName(String input) {
        String name = UNICODE_SPACES.matcher(input).replaceAll(" ");
        name = NON_PORTABLE_CHARS.matcher(name).replaceAll("-");
        name = truncateKeepingExtension(name);
        name = WINDOWS_RESERVED_NAME.matcher(name).matches() ? truncateKeepingExtension("-" + name) : name;
        return TRAILING_SPACE_OR_DOT.matcher(name).replaceAll("-");
    }

    private static String truncateKeepingExtension(String name) {
        final int extensionIndex = FilenameUtils.indexOfExtension(name);
        if (extensionIndex < 0) return truncateUtf8(name, MAX_NAME_BYTES);
        final String extension = name.substring(extensionIndex);
        final int baseMaxBytes = MAX_NAME_BYTES - extension.getBytes(StandardCharsets.UTF_8).length;
        if (baseMaxBytes < 0) return truncateUtf8(name, MAX_NAME_BYTES);
        return truncateUtf8(name.substring(0, extensionIndex), baseMaxBytes) + extension;
    }

    private static String truncateUtf8(String name, int maxBytes) {
        final ByteBuffer bytes = ByteBuffer.allocate(maxBytes);
        StandardCharsets.UTF_8.newEncoder().encode(CharBuffer.wrap(name), bytes, true);
        bytes.flip();
        return StandardCharsets.UTF_8.decode(bytes).toString();
    }
}
