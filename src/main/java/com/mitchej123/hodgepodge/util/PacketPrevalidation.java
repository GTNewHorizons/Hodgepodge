package com.mitchej123.hodgepodge.util;

import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;

import com.google.common.base.Utf8;
import com.mitchej123.hodgepodge.Common;
import com.mitchej123.hodgepodge.config.FixesConfig;

/**
 * Utilities for checking packet data at encoding time to print out the precise cause of bad data, before it reaches the
 * receiver which prints out a useless stacktrace.
 */
public final class PacketPrevalidation {

    // This class just has some static utilities
    private PacketPrevalidation() {}

    public static void validationError(String errorType, String badData) {
        final IllegalArgumentException validationEx = new IllegalArgumentException(
                "Invalid packet data encoded: " + errorType
                        + "; data=\""
                        + StringEscapeUtils.escapeJava(badData)
                        + "\"");
        Common.log.error("Packet validation error", validationEx);
        if (FixesConfig.validatePacketEncodingBeforeSendingShouldCrash) {
            throw validationEx;
        }
    }

    public static void validateLimitedString(String value, int maxLen) {
        if (value == null) {
            validationError("Null string passed to a ByteBuf encoder", "null");
            return;
        }
        final int utf8Len = Utf8.encodedLength(value);
        if (utf8Len > maxLen) {
            validationError("String longer than " + maxLen, StringUtils.substring(value, 0, maxLen));
        }
    }

    /**
     * Checks a custom payload against the limit of {@link net.minecraft.network.play.client.C17PacketCustomPayload}.
     */
    public static void validateClientPayload(String channel, int size) {
        if (size >= 32767) {
            validationError("Payload of " + size + " bytes sent to the server, needs to be below 32767", channel);
        }
    }
}
