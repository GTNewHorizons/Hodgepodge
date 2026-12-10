package com.mitchej123.hodgepodge.client.chat;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.google.common.base.Strings;
import com.gtnewhorizon.gtnhlib.client.event.WorldDeletionEvent;
import com.mitchej123.hodgepodge.config.ChatLimits;
import com.mitchej123.hodgepodge.config.TweaksConfig;

class CommandHistoryTest {

    private static final String WORLD_NAME = "Junit Test World";
    private static final String SERVER_NAME = "Junit Test Server";
    private static final int LONG_NAME_LENGTH = 300;
    private static final int HISTORY_LENGTH = 50;
    private static final int OVERLY_LONG_HISTORY_LENGTH = 60;

    @TempDir
    Path dataDirectory;

    private final Minecraft minecraft = mock(Minecraft.class);
    private final List<String> sentMessages = new ArrayList<>();
    private Minecraft savedMinecraft;
    private int savedHistoryLength;
    private boolean savedLongerSentMessages;

    @BeforeEach
    void installGame() throws ReflectiveOperationException {
        savedMinecraft = Minecraft.getMinecraft();
        savedHistoryLength = TweaksConfig.commandHistoryLength;
        savedLongerSentMessages = TweaksConfig.longerSentMessages;
        TweaksConfig.commandHistoryLength = HISTORY_LENGTH;
        TweaksConfig.longerSentMessages = false;
        writeField(Minecraft.class, "mcDataDir", minecraft, dataDirectory.toFile());
        writeField(Minecraft.class, "theMinecraft", null, minecraft);
    }

    @AfterEach
    void restoreGame() throws ReflectiveOperationException {
        writeField(Minecraft.class, "theMinecraft", null, savedMinecraft);
        TweaksConfig.commandHistoryLength = savedHistoryLength;
        TweaksConfig.longerSentMessages = savedLongerSentMessages;
    }

    @Test
    void localWorldHistoryHasTheWorldFolderName() {
        joinLocalWorld();
        assertEquals(historyPath("local", WORLD_NAME + ".txt"), CommandHistory.currentHistoryFile());
    }

    @Test
    void serverHistoryHasTheServerName() {
        when(minecraft.func_147104_D()).thenReturn(new ServerData(SERVER_NAME, "example.com"));
        assertEquals(historyPath("server", SERVER_NAME + ".txt"), CommandHistory.currentHistoryFile());
    }

    @Test
    void serverWithoutServerDataHasTheFmlName() {
        when(minecraft.func_147104_D()).thenReturn(null);
        assertEquals(historyPath("server", "Command Line.txt"), CommandHistory.currentHistoryFile());
    }

    @Test
    void deletedWorldHistoryIsRemoved() throws Exception {
        writeHistoryFile(utf8Lines(Collections.singletonList("message")));
        final WorldDeletionEvent event = mock(WorldDeletionEvent.class);
        writeField(WorldDeletionEvent.class, "worldName", event, WORLD_NAME);
        CommandHistory.onWorldDeletion(event);
        assertFalse(Files.exists(localHistoryPath()));
    }

    @Test
    void namesThatSanitizeAlikeGetDistinctFileNames() {
        assertNotEquals(CommandHistory.distinctFileName("a:b"), CommandHistory.distinctFileName("a?b"));
    }

    @Test
    void longNamesThatDifferAfterTheCutGetDistinctFileNames() {
        final String start = Strings.repeat("a", LONG_NAME_LENGTH - 1);
        assertNotEquals(CommandHistory.distinctFileName(start + "b"), CommandHistory.distinctFileName(start + "c"));
    }

    @Test
    void overlyLongHistoryFileRestoresOnlyTheLastMessages() throws Exception {
        final List<String> messages = overlyLongHistory();
        writeHistoryFile(utf8Lines(messages));
        joinLocalWorldWithChat();
        loadWorld();
        assertEquals(lastMessages(messages), sentMessages);
    }

    @Test
    @SuppressWarnings("BlockingMethodInNonBlockingContext")
    void overlyLongHistorySavesOnlyTheLastMessages() throws IOException {
        final List<String> messages = overlyLongHistory();
        sentMessages.addAll(messages);
        joinLocalWorldWithChat();
        CommandHistory.onWorldLeave();
        assertEquals(lastMessages(messages), Files.readAllLines(localHistoryPath(), StandardCharsets.UTF_8));
    }

    @Test
    void onlyLinesWithinTheVanillaLimitAreRestored() throws Exception {
        assertOnlyLinesWithinTheLimitAreRestored(ChatLimits.VANILLA_SENT_MESSAGE);
    }

    @Test
    void onlyLinesWithinTheLongerLimitAreRestored() throws Exception {
        TweaksConfig.longerSentMessages = true;
        assertOnlyLinesWithinTheLimitAreRestored(ChatLimits.LONGER_SENT_MESSAGE);
    }

    @Test
    void failedLoadLeavesAnEmptyHistory() throws IOException {
        writeHistoryFile(new byte[] { (byte) 0xC3, (byte) 0x28 });
        sentMessages.add("previous message");
        joinLocalWorldWithChat();
        assertDoesNotThrow(this::loadWorld);
        assertTrue(sentMessages.isEmpty(), sentMessages.toString());
    }

    @Test
    @SuppressWarnings("BlockingMethodInNonBlockingContext")
    void failedSaveDoesNotThrow() throws IOException {
        Files.createDirectories(localHistoryPath());
        sentMessages.add("message");
        joinLocalWorldWithChat();
        assertDoesNotThrow(CommandHistory::onWorldLeave);
    }

    private void assertOnlyLinesWithinTheLimitAreRestored(int limit) throws Exception {
        final String longestLine = Strings.repeat("a", limit);
        writeHistoryFile(utf8Lines(Arrays.asList(longestLine, Strings.repeat("b", limit + 1))));
        joinLocalWorldWithChat();
        loadWorld();
        assertEquals(Collections.singletonList(longestLine), sentMessages);
    }

    private void joinLocalWorld() {
        final IntegratedServer server = mock(IntegratedServer.class);
        when(server.getFolderName()).thenReturn(WORLD_NAME);
        when(minecraft.getIntegratedServer()).thenReturn(server);
    }

    private void joinLocalWorldWithChat() {
        joinLocalWorld();
        final GuiNewChat chat = mock(GuiNewChat.class);
        when(chat.getSentMessages()).thenReturn(sentMessages);
        final GuiIngame ingame = mock(GuiIngame.class);
        when(ingame.getChatGUI()).thenReturn(chat);
        minecraft.ingameGUI = ingame;
    }

    private void loadWorld() throws ReflectiveOperationException {
        final World world = mock(World.class);
        world.isRemote = true;
        final WorldEvent.Load event = mock(WorldEvent.Load.class);
        writeField(WorldEvent.class, "world", event, world);
        CommandHistory.onWorldLoad(event);
    }

    @SuppressWarnings("BlockingMethodInNonBlockingContext")
    private void writeHistoryFile(byte[] content) throws IOException {
        Files.createDirectories(localHistoryPath().getParent());
        Files.write(localHistoryPath(), content);
    }

    private static byte[] utf8Lines(List<String> lines) {
        return String.join("\n", lines).getBytes(StandardCharsets.UTF_8);
    }

    private Path localHistoryPath() {
        return historyPath("local", WORLD_NAME + ".txt").toPath();
    }

    private File historyPath(String kindDirectory, String fileName) {
        return dataDirectory.resolve("localdata").resolve("command_history").resolve(kindDirectory).resolve(fileName)
                .toFile();
    }

    private static List<String> overlyLongHistory() {
        final List<String> messages = new ArrayList<>();
        for (int number = 1; number <= OVERLY_LONG_HISTORY_LENGTH; number++) messages.add("message " + number);
        return messages;
    }

    private static List<String> lastMessages(List<String> messages) {
        return messages.subList(messages.size() - HISTORY_LENGTH, messages.size());
    }

    private static void writeField(Class<?> owner, String name, Object target, Object value)
            throws ReflectiveOperationException {
        final Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
