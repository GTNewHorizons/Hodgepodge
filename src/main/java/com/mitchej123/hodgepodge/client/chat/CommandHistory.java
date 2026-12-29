package com.mitchej123.hodgepodge.client.chat;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.zip.CRC32;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraftforge.event.world.WorldEvent;

import org.apache.commons.io.FileUtils;

import com.google.common.collect.EvictingQueue;
import com.gtnewhorizon.gtnhlib.client.event.WorldDeletionEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.mitchej123.hodgepodge.Common;
import com.mitchej123.hodgepodge.config.ChatLimits;
import com.mitchej123.hodgepodge.config.TweaksConfig;
import com.mitchej123.hodgepodge.util.PathSanitizer;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;

/**
 * Keeps the history of sent chat and command for each local world and server.
 */
@EventBusSubscriber(side = Side.CLIENT)
public final class CommandHistory {

    private static final String LOCAL_DATA_DIRECTORY = "localdata";
    private static final String HISTORY_DIRECTORY = "command_history";
    private static final String LOCAL_DIRECTORY = "local";
    private static final String SERVER_DIRECTORY = "server";
    private static final String HISTORY_FILE_EXTENSION = ".txt";

    private CommandHistory() {}

    /**
     * Enables the history persistence only when its tweak is on.
     */
    @EventBusSubscriber.Condition
    public static boolean isEnabled() {
        return TweaksConfig.persistCommandHistory;
    }

    /**
     * Restores the history when the client joins a local world or a server.
     */
    @SubscribeEvent
    public static void onWorldLoad(WorldEvent.Load event) {
        // Not a world of the client: the integrated server also loads its own worlds.
        if (!event.world.isRemote) return;
        final Minecraft minecraft = Minecraft.getMinecraft();
        // Not a join: on a dimension change, the client still has its previous world.
        if (minecraft.theWorld != null) return;
        final List<String> sentMessages = minecraft.ingameGUI.getChatGUI().getSentMessages();
        sentMessages.clear();
        findHistoryFile(minecraft).ifPresent((File file) -> sentMessages.addAll(load(file)));
    }

    /**
     * Persists the history just before the client leaves a local world or a server, while the history and the server
     * information still exist.
     *
     * @see com.mitchej123.hodgepodge.mixins.early.minecraft.chat.MixinMinecraft_PersistCommandHistory
     */
    public static void onWorldLeave() {
        final Minecraft minecraft = Minecraft.getMinecraft();
        final List<String> sentMessages = minecraft.ingameGUI.getChatGUI().getSentMessages();
        final int first = Math.max(0, sentMessages.size() - TweaksConfig.commandHistoryLength);
        final List<String> kept = sentMessages.subList(first, sentMessages.size());
        findHistoryFile(minecraft).ifPresent((File file) -> save(file, kept));
    }

    /**
     * Removes the history of a local world that the player deletes.
     */
    @SubscribeEvent
    public static void onWorldDeletion(WorldDeletionEvent event) {
        final File historyFile = localHistoryFile(Minecraft.getMinecraft(), event.worldName);
        if (!historyFile.isFile()) return;
        try {
            FileUtils.forceDelete(historyFile);
        } catch (IOException e) {
            Common.log.warn("Could not delete the command history file {}", historyFile, e);
        }
    }

    private static Optional<File> findHistoryFile(Minecraft minecraft) {
        final IntegratedServer integratedServer = minecraft.getIntegratedServer();
        if (integratedServer != null) return Optional.of(localHistoryFile(minecraft, integratedServer.getFolderName()));
        final ServerData serverData = minecraft.func_147104_D();
        if (serverData != null) return Optional.of(serverHistoryFile(minecraft, serverData.serverName));
        return Optional.empty();
    }

    private static File localHistoryFile(Minecraft minecraft, String worldFolderName) {
        return historyFile(minecraft, LOCAL_DIRECTORY, worldFolderName);
    }

    private static File serverHistoryFile(Minecraft minecraft, String serverName) {
        return historyFile(minecraft, SERVER_DIRECTORY, serverName);
    }

    private static File historyFile(Minecraft minecraft, String kindDirectory, String baseName) {
        return FileUtils.getFile(
                minecraft.mcDataDir,
                LOCAL_DATA_DIRECTORY,
                HISTORY_DIRECTORY,
                kindDirectory,
                // shortHash prevents sanitized name collisions
                PathSanitizer.sanitizePortableFileName(baseName + "-" + shortHash(baseName) + HISTORY_FILE_EXTENSION));
    }

    /**
     * Gives a short hexadecimal hash of a text.
     */
    private static String shortHash(String text) {
        final CRC32 crc = new CRC32();
        final byte[] textBytes = text.getBytes(StandardCharsets.UTF_8);
        crc.update(textBytes, 0, textBytes.length);
        return String.format("%04x", crc.getValue() & 0xFFFFL);
    }

    @SuppressWarnings({ "UnstableApiUsage", "BlockingMethodInNonBlockingContext" })
    private static List<String> load(File historyFile) {
        if (!historyFile.isFile()) return Collections.emptyList();
        final int maxMessageLength = ChatLimits.sentMessageLength();
        try (BufferedReader reader = Files.newBufferedReader(historyFile.toPath(), StandardCharsets.UTF_8)) {
            final EvictingQueue<String> lastLines = EvictingQueue.create(TweaksConfig.commandHistoryLength);
            reader.lines().filter((String line) -> line.length() <= maxMessageLength).forEach(lastLines::add);
            return new ArrayList<>(lastLines);
        } catch (IOException | UncheckedIOException e) {
            Common.log.warn("Could not load the command history file {}", historyFile, e);
            return Collections.emptyList();
        }
    }

    private static void save(File historyFile, List<String> commandList) {
        try {
            FileUtils.writeLines(historyFile, StandardCharsets.UTF_8.name(), commandList);
        } catch (IOException e) {
            Common.log.warn("Could not save the command history file {}", historyFile, e);
        }
    }
}
