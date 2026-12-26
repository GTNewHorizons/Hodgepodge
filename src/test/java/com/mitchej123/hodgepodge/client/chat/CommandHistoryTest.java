package com.mitchej123.hodgepodge.client.chat;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.WorldClient;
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
import com.mitchej123.hodgepodge.util.PathSanitizer;

class CommandHistoryTest {

    private static final String WORLD_NAME = "Junit Test World";
    private static final String SERVER_NAME = "Junit Test Server";
    private static final int LONG_NAME_LENGTH = PathSanitizer.MAX_NAME_BYTES + 1;
    private static final int HISTORY_LENGTH = 50;
    private static final int OVERLY_LONG_HISTORY_LENGTH = HISTORY_LENGTH + 10;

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
        CommandHistory.onWorldLeave();
        assertTrue(Files.isRegularFile(localHistoryPath()));
    }

    @Test
    void serverHistoryHasTheServerName() {
        joinServer(new ServerData(SERVER_NAME, "example.com"));
        CommandHistory.onWorldLeave();
        assertTrue(Files.isRegularFile(serverHistoryPath(SERVER_NAME)));
    }

    @Test
    void serverWithoutServerDataHasTheFmlName() {
        joinServer(null);
        CommandHistory.onWorldLeave();
        assertTrue(Files.isRegularFile(serverHistoryPath(CommandHistory.COMMAND_LINE_SERVER_NAME)));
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
    void namesThatSanitizeAlikeGetDistinctFileNames() throws IOException {
        assumeTrue(PathSanitizer.sanitizePortableFileName("a:b").equals(PathSanitizer.sanitizePortableFileName("a?b")));
        leaveServer("a:b");
        leaveServer("a?b");
        assertEquals(2L, serverHistoryFileCount());
    }

    @Test
    void longNamesThatDifferAfterTheCutGetDistinctFileNames() throws IOException {
        final String start = Strings.repeat("a", LONG_NAME_LENGTH - 1);
        leaveServer(start + "b");
        leaveServer(start + "c");
        assertEquals(2L, serverHistoryFileCount());
    }

    @Test
    void loadedHistoryHasOnlyTheLastMessagesOfTheFile() throws Exception {
        final List<String> messages = overlyLongHistory();
        writeHistoryFile(utf8Lines(messages));
        sentMessages.add("previous message");
        joinLocalWorld();
        loadWorld();
        assertEquals(lastMessages(messages), sentMessages);
    }

    @Test
    void dimensionChangeKeepsTheHistory() throws Exception {
        final List<String> fileMessages = Collections.singletonList("message from the file");
        writeHistoryFile(utf8Lines(fileMessages));
        sentMessages.addAll(fileMessages);
        sentMessages.add("message of the session");
        final List<String> history = new ArrayList<>(sentMessages);
        joinLocalWorld();
        minecraft.theWorld = mock(WorldClient.class);
        loadWorld();
        assertEquals(history, sentMessages);
    }

    @Test
    @SuppressWarnings("BlockingMethodInNonBlockingContext")
    void overlyLongHistorySavesOnlyTheLastMessages() throws IOException {
        final List<String> messages = overlyLongHistory();
        sentMessages.addAll(messages);
        joinLocalWorld();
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
        joinLocalWorld();
        assertDoesNotThrow(this::loadWorld);
        assertTrue(sentMessages.isEmpty(), sentMessages.toString());
    }

    @Test
    @SuppressWarnings("BlockingMethodInNonBlockingContext")
    void failedSaveDoesNotThrow() throws IOException {
        Files.createDirectories(localHistoryPath());
        sentMessages.add("message");
        joinLocalWorld();
        assertDoesNotThrow(CommandHistory::onWorldLeave);
    }

    private void assertOnlyLinesWithinTheLimitAreRestored(int limit) throws Exception {
        final String longestLine = Strings.repeat("a", limit);
        writeHistoryFile(utf8Lines(Arrays.asList(longestLine, Strings.repeat("b", limit + 1))));
        joinLocalWorld();
        loadWorld();
        assertEquals(Collections.singletonList(longestLine), sentMessages);
    }

    private void joinLocalWorld() {
        final IntegratedServer server = mock(IntegratedServer.class);
        when(server.getFolderName()).thenReturn(WORLD_NAME);
        when(minecraft.getIntegratedServer()).thenReturn(server);
        installChat();
    }

    private void joinServer(ServerData serverData) {
        when(minecraft.func_147104_D()).thenReturn(serverData);
        installChat();
    }

    private void leaveServer(String serverName) {
        joinServer(new ServerData(serverName, "example.com"));
        CommandHistory.onWorldLeave();
    }

    private void installChat() {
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

    @SuppressWarnings("BlockingMethodInNonBlockingContext")
    private long serverHistoryFileCount() throws IOException {
        try (Stream<Path> files = Files.list(historyDirectory(CommandHistory.SERVER_DIRECTORY))) {
            return files.count();
        }
    }

    private static byte[] utf8Lines(List<String> lines) {
        return String.join("\n", lines).getBytes(StandardCharsets.UTF_8);
    }

    private Path localHistoryPath() {
        return historyDirectory(CommandHistory.LOCAL_DIRECTORY)
                .resolve(WORLD_NAME + CommandHistory.HISTORY_FILE_EXTENSION);
    }

    private Path serverHistoryPath(String serverName) {
        return historyDirectory(CommandHistory.SERVER_DIRECTORY)
                .resolve(serverName + CommandHistory.HISTORY_FILE_EXTENSION);
    }

    private Path historyDirectory(String kindDirectory) {
        return dataDirectory.resolve(CommandHistory.HISTORY_DIRECTORY).resolve(kindDirectory);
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
