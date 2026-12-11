package com.mitchej123.hodgepodge.client.chat;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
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

    public static final String HISTORY_DIRECTORY = "localdata/command_history";
    public static final String LOCAL_DIRECTORY = "local";
    public static final String SERVER_DIRECTORY = "server";
    public static final String HISTORY_FILE_EXTENSION = ".txt";
    /**
     * In some cases with --server option, server data is not set. This is FML's default name.
     *
     * @see cpw.mods.fml.client.FMLClientHandler#connectToServerAtStartup(String, int)
     */
    public static final String COMMAND_LINE_SERVER_NAME = "Command Line";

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
    @SuppressWarnings({ "UnstableApiUsage", "BlockingMethodInNonBlockingContext" })
    public static void onWorldLoad(WorldEvent.Load event) {
        // Not a world of the client: the integrated server also loads its own worlds.
        if (!event.world.isRemote) return;
        final Minecraft minecraft = Minecraft.getMinecraft();
        // Not a join: on a dimension change, the client still has its previous world.
        if (minecraft.theWorld != null) return;
        final List<String> sentMessages = minecraft.ingameGUI.getChatGUI().getSentMessages();
        sentMessages.clear();
        final File file = currentHistoryFile();
        if (!file.isFile()) return;
        final int maxMessageLength = ChatLimits.sentMessageLength();
        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            final EvictingQueue<String> lastLines = EvictingQueue.create(TweaksConfig.commandHistoryLength);
            reader.lines().filter((String line) -> line.length() <= maxMessageLength).forEach(lastLines::add);
            sentMessages.addAll(lastLines);
        } catch (IOException | UncheckedIOException e) {
            Common.log.warn("Could not load the command history file {}", file, e);
        }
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
        final File file = currentHistoryFile();
        try {
            FileUtils.writeLines(file, StandardCharsets.UTF_8.name(), kept);
        } catch (IOException e) {
            Common.log.warn("Could not save the command history file {}", file, e);
        }
    }

    /**
     * Removes the history of a local world that the player deletes.
     */
    @SubscribeEvent
    public static void onWorldDeletion(WorldDeletionEvent event) {
        final File historyFile = historyFile(LOCAL_DIRECTORY, event.worldName);
        if (!historyFile.isFile()) return;
        try {
            FileUtils.forceDelete(historyFile);
        } catch (IOException e) {
            Common.log.warn("Could not delete the command history file {}", historyFile, e);
        }
    }

    private static File currentHistoryFile() {
        final Minecraft minecraft = Minecraft.getMinecraft();
        final IntegratedServer server = minecraft.getIntegratedServer();
        if (server != null) return historyFile(LOCAL_DIRECTORY, server.getFolderName());
        final ServerData serverData = minecraft.func_147104_D();
        return historyFile(SERVER_DIRECTORY, serverData == null ? COMMAND_LINE_SERVER_NAME : serverData.serverName);
    }

    private static File historyFile(String kindDirectory, String name) {
        return FileUtils
                .getFile(Minecraft.getMinecraft().mcDataDir, HISTORY_DIRECTORY, kindDirectory, distinctFileName(name));
    }

    private static String distinctFileName(String name) {
        final String plainName = name + HISTORY_FILE_EXTENSION;
        if (PathSanitizer.sanitizePortableFileName(name, HISTORY_FILE_EXTENSION).equals(plainName)) return plainName;
        final CRC32 crc = new CRC32();
        final byte[] nameBytes = name.getBytes(StandardCharsets.UTF_8);
        crc.update(nameBytes, 0, nameBytes.length);
        // The hash restores some of the entropy lost to sanitization
        return PathSanitizer.sanitizePortableFileName(
                name,
                String.format("-%04x", crc.getValue() & 0xFFFFL) + HISTORY_FILE_EXTENSION);
    }
}
