package com.mitchej123.hodgepodge.util;

import com.mitchej123.hodgepodge.config.TweaksConfig;

/**
 * Chat message length limits.
 */
public final class ChatLimits {

    private ChatLimits() {}

    /** Longest message a player can send in vanilla. */
    public static final int VANILLA_SENT_MESSAGE = 100;

    /** Longest message a player can send when longer sent messages are enabled. */
    public static final int LONGER_SENT_MESSAGE = 256;

    /**
     * Longest message a player can send with the current configuration, given the vanilla limit.
     */
    public static int sentMessageLength(int constant) {
        return TweaksConfig.longerSentMessages ? LONGER_SENT_MESSAGE : constant;
    }

    /**
     * Longest message a player can send with the current configuration.
     */
    public static int sentMessageLength() {
        return sentMessageLength(VANILLA_SENT_MESSAGE);
    }
}
