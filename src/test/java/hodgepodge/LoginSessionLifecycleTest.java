package hodgepodge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.NetworkSystem;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.server.S2EPacketCloseWindow;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.profiler.PlayerUsageSnooper;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraft.server.management.PlayerManager;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.server.network.NetHandlerLoginServer;
import net.minecraft.stats.StatisticsFile;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.storage.IPlayerFileData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.mockito.MockedStatic;

import com.mitchej123.hodgepodge.HodgepodgeEventHandler;
import com.mitchej123.hodgepodge.config.TweaksConfig;
import com.mitchej123.hodgepodge.mixins.interfaces.EntityPlayerMPExt_CloseWindows;
import com.mitchej123.hodgepodge.mixins.interfaces.LoginSessionState;
import com.mitchej123.hodgepodge.util.LoginSessionIndex;
import com.mojang.authlib.GameProfile;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.ICrashCallable;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.LoaderState;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.eventhandler.EventBus;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.common.network.handshake.NetworkDispatcher;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.channel.embedded.EmbeddedChannel;

/** Runs the production mixins against Minecraft's lifecycle, with no sockets, world generation or mod handshake. */
class LoginSessionLifecycleTest {

    @TestFactory
    Stream<DynamicTest> lifecycle() throws Exception {
        return MixinScenarios.run(getClass());
    }

    // Use named test methods so JUnit cannot discover and execute this fixture without the transforming classloader.
    public static class Scenarios {

        private static final UUID PLAYER_UUID = UUID.fromString("11111111-1111-1111-1111-111111111111");
        private final List<EmbeddedChannel> channels = new ArrayList<>();
        private final List<NetworkManager> managers = new ArrayList<>();
        private final List<Integer> savedInventory = new ArrayList<>();
        private final List<EntityPlayerMP> saveOverrides = new ArrayList<>();
        private final List<String> sequence = new ArrayList<>();
        private MinecraftServer server;
        private ServerConfigurationManager scm;
        private NetworkSystem network;
        private WorldServer world;
        private EventBus fmlBus;
        private MockedStatic<Loader> loaderLookup;
        private MockedStatic<FMLCommonHandler> fmlLookup;
        private MockedStatic<MinecraftServer> serverLookup;
        private MockedStatic<FMLNetworkHandler> handshake;
        private int disconnectPosts;
        private boolean goldKillsWhenTossed;
        private boolean cancelDeath;
        private HodgepodgeEventHandler returnItems;
        private boolean oldReturnSetting;
        private Container openAtLogoutEvent;
        private final List<Float> savedHealth = new ArrayList<>();
        private final List<ItemStack> graveItems = new ArrayList<>();

        public void setUp() throws Exception {
            loaderLookup = mockStatic(Loader.class);
            Loader loader = mock(Loader.class);
            when(loader.getCallableCrashInformation()).thenReturn(mock(ICrashCallable.class));
            ModContainer owner = mock(ModContainer.class);
            when(owner.getModId()).thenReturn("minecraft");
            when(loader.activeModContainer()).thenReturn(owner);
            loaderLookup.when(Loader::instance).thenReturn(loader);
            fmlLookup = mockStatic(FMLCommonHandler.class);
            FMLCommonHandler fml = mock(FMLCommonHandler.class);
            fmlLookup.when(FMLCommonHandler::instance).thenReturn(fml);
            // Expected listener failures should propagate without invoking Forge's global crash-reporting logger.
            fmlBus = new EventBus((bus, event, listeners, index, failure) -> {});
            when(fml.bus()).thenReturn(fmlBus);
            doCallRealMethod().when(fml).firePlayerLoggedOut(any());
            Bootstrap.func_151354_b();
            fmlBus.register(this);
            MinecraftForge.EVENT_BUS.register(this);

            server = mock(MinecraftServer.class);
            scm = spy(new ServerConfigurationManager(server) {

                @Override
                protected void writePlayerData(EntityPlayerMP player) {
                    // The injected condition must run before a subclass's save, too (integrated-server host NBT).
                    saveOverrides.add(player);
                    super.writePlayerData(player);
                }
            });
            network = new NetworkSystem(server);
            assertTrue(network instanceof LoginSessionIndex.Provider, "Production mixins must be applied");
            setField(NetworkSystem.class, network, "networkManagers", managers);
            when(server.getConfigurationManager()).thenReturn(scm);
            when(server.func_147137_ag()).thenReturn(network);
            serverLookup = mockStatic(MinecraftServer.class);
            serverLookup.when(MinecraftServer::getServer).thenReturn(server);
            handshake = mockStatic(FMLNetworkHandler.class);
            // Player construction/world loading and the remote FML client are outside this fixture.
            doAnswer(call -> {
                sequence.add("replacement created");
                return mock(EntityPlayerMP.class);
            }).when(scm).createPlayerForUser(any());

            world = mock(WorldServer.class);
            setField(World.class, world, "provider", mock(WorldProvider.class));
            world.playerEntities = new ArrayList<>();
            world.theChunkProviderServer = mock(ChunkProviderServer.class);
            when(world.getPlayerManager()).thenReturn(mock(PlayerManager.class));
            when(server.worldServerForDimension(0)).thenReturn(world);
            doCallRealMethod().when(world).removeEntity(any());
            IPlayerFileData playerData = mock(IPlayerFileData.class);
            doAnswer(call -> {
                EntityPlayerMP player = call.getArgument(0);
                ItemStack stack = player.inventory.getStackInSlot(0);
                savedInventory.add(stack == null ? 0 : stack.stackSize);
                savedHealth.add(player.getHealth());
                sequence.add("save");
                return null;
            }).when(playerData).writePlayerData(any());
            setField(ServerConfigurationManager.class, scm, "playerNBTManagerObj", playerData);
        }

        public void tearDown() {
            channels.forEach(EmbeddedChannel::finish);
            if (fmlBus != null) fmlBus.unregister(this);
            MinecraftForge.EVENT_BUS.unregister(this);
            if (returnItems != null) {
                MinecraftForge.EVENT_BUS.unregister(returnItems);
                TweaksConfig.avoidDroppingItemsWhenClosing = oldReturnSetting;
            }
            if (handshake != null) handshake.close();
            if (serverLookup != null) serverLookup.close();
            if (fmlLookup != null) fmlLookup.close();
            if (loaderLookup != null) loaderLookup.close();
        }

        public void testChunkWorkSubmittedDuringQueueRetirement() throws Exception {
            checkChunkQueueRetirement(new java.util.concurrent.CountDownLatch(1), false);
        }

        public void testChunkQueueCallbackTimeoutKeepsWorkerAlive() throws Exception {
            java.util.concurrent.CountDownLatch release = mock(java.util.concurrent.CountDownLatch.class);
            when(release.await(10, java.util.concurrent.TimeUnit.SECONDS)).thenReturn(false);
            checkChunkQueueRetirement(release, true);
        }

        public void testChunkQueueCallbackInterruptionKeepsWorkerAlive() throws Exception {
            java.util.concurrent.CountDownLatch release = mock(java.util.concurrent.CountDownLatch.class);
            when(release.await(10, java.util.concurrent.TimeUnit.SECONDS)).thenThrow(new InterruptedException());
            checkChunkQueueRetirement(release, true);
        }

        private void checkChunkQueueRetirement(java.util.concurrent.CountDownLatch release, boolean expectFailure)
                throws Exception {
            java.nio.file.Path root = java.nio.file.Files.createTempDirectory("chunk-queue-race-");
            java.util.concurrent.CountDownLatch idle = new java.util.concurrent.CountDownLatch(1);
            java.util.concurrent.atomic.AtomicReference<Throwable> callbackFailure = new java.util.concurrent.atomic.AtomicReference<>();
            class Loader extends net.minecraft.world.chunk.storage.AnvilChunkLoader {

                private boolean paused;

                Loader() {
                    super(root.toFile());
                }

                void enqueue(int x) {
                    net.minecraft.nbt.NBTTagCompound tag = new net.minecraft.nbt.NBTTagCompound();
                    tag.setInteger("value", x);
                    addChunkToPending(new net.minecraft.world.ChunkCoordIntPair(x, 0), tag);
                }

                @Override
                public boolean writeNextIO() {
                    boolean more = super.writeNextIO();
                    if (!more && !paused) {
                        paused = true;
                        idle.countDown();
                        try {
                            if (!release.await(10, java.util.concurrent.TimeUnit.SECONDS))
                                callbackFailure.set(new AssertionError("Producer timed out"));
                        } catch (InterruptedException e) {
                            callbackFailure.set(e);
                        }
                    }
                    return more;
                }
            }
            Loader loader = new Loader();
            try {
                loader.enqueue(0);
                try {
                    assertTrue(idle.await(10, java.util.concurrent.TimeUnit.SECONDS));
                    loader.enqueue(1);
                } finally {
                    release.countDown();
                }
                net.minecraft.world.storage.ThreadedFileIOBase.threadedIOInstance.waitForFinish();
                if (expectFailure) {
                    org.junit.jupiter.api.Assertions.assertNotNull(callbackFailure.get());
                } else {
                    assertNull(callbackFailure.get(), () -> "I/O callback failed: " + callbackFailure.get());
                }
                // Also cover resubmission after a completed drain.
                loader.enqueue(2);
                net.minecraft.world.storage.ThreadedFileIOBase.threadedIOInstance.waitForFinish();
                for (int x = 0; x < 3; x++) {
                    try (java.io.DataInputStream input = net.minecraft.world.chunk.storage.RegionFileCache
                            .getChunkInputStream(root.toFile(), x, 0)) {
                        org.junit.jupiter.api.Assertions.assertNotNull(input, "Missing chunk " + x);
                        assertEquals(x, net.minecraft.nbt.CompressedStreamTools.read(input).getInteger("value"));
                    }
                }
            } finally {
                release.countDown();
                net.minecraft.world.storage.ThreadedFileIOBase.threadedIOInstance.waitForFinish();
                net.minecraft.world.chunk.storage.RegionFileCache.clearRegionFileReferences();
                try (java.util.stream.Stream<java.nio.file.Path> paths = java.nio.file.Files.walk(root)) {
                    for (java.nio.file.Path path : paths.sorted(java.util.Comparator.reverseOrder())
                            .collect(java.util.stream.Collectors.toList())) {
                        java.nio.file.Files.deleteIfExists(path);
                    }
                }
            }
        }

        /** Chunk loader that hands back the NBT a load chose instead of building a Chunk (no World needed). */
        static class LoadProbe extends net.minecraft.world.chunk.storage.AnvilChunkLoader {

            LoadProbe(java.io.File dir) {
                super(dir);
            }

            void enqueue(int x, int value) {
                net.minecraft.nbt.NBTTagCompound root = new net.minecraft.nbt.NBTTagCompound();
                net.minecraft.nbt.NBTTagCompound level = new net.minecraft.nbt.NBTTagCompound();
                level.setInteger("value", value);
                root.setTag("Level", level);
                addChunkToPending(new net.minecraft.world.ChunkCoordIntPair(x, 0), root);
            }

            @Override
            protected Object[] checkedReadChunkFromNBT__Async(World world, int x, int z,
                    net.minecraft.nbt.NBTTagCompound nbt) {
                return new Object[] { null, nbt };
            }

            /** The value a load would see right now, or -1 if the chunk would be generated. */
            int load(int x) throws java.io.IOException {
                Object[] data = loadChunk__Async(null, x, 0);
                return data == null ? -1
                        : ((net.minecraft.nbt.NBTTagCompound) data[1]).getCompoundTag("Level").getInteger("value");
            }

            boolean pending(int x) throws Exception {
                Field set = net.minecraft.world.chunk.storage.AnvilChunkLoader.class
                        .getDeclaredField("pendingAnvilChunksCoordinates");
                Field lock = net.minecraft.world.chunk.storage.AnvilChunkLoader.class
                        .getDeclaredField("syncLockObject");
                set.setAccessible(true);
                lock.setAccessible(true);
                synchronized (lock.get(this)) {
                    return ((Set<?>) set.get(this)).contains(new net.minecraft.world.ChunkCoordIntPair(x, 0));
                }
            }
        }

        private void withChunkDir(java.util.function.Consumer<java.nio.file.Path> body) throws Exception {
            java.nio.file.Path root = java.nio.file.Files.createTempDirectory("chunk-load-during-save-");
            try {
                body.accept(root);
            } finally {
                net.minecraft.world.storage.ThreadedFileIOBase.threadedIOInstance.waitForFinish();
                net.minecraft.world.chunk.storage.RegionFileCache.clearRegionFileReferences();
                try (java.util.stream.Stream<java.nio.file.Path> paths = java.nio.file.Files.walk(root)) {
                    for (java.nio.file.Path path : paths.sorted(java.util.Comparator.reverseOrder())
                            .collect(java.util.stream.Collectors.toList())) {
                        java.nio.file.Files.deleteIfExists(path);
                    }
                }
            }
        }

        /** Waits until the IO thread has taken chunk x off the pending list (it then blocks writing to the region). */
        private static void awaitInFlight(LoadProbe loader, int x) throws Exception {
            long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(10);
            while (loader.pending(x)) {
                assertTrue(System.nanoTime() < deadline, "IO thread did not pick up chunk " + x);
                Thread.sleep(1);
            }
        }

        public void testChunkLoadDuringSaveReadsTheSaveBeingWritten() throws Exception {
            withChunkDir(root -> {
                try {
                    LoadProbe loader = new LoadProbe(root.toFile());
                    loader.enqueue(0, 1);
                    net.minecraft.world.storage.ThreadedFileIOBase.threadedIOInstance.waitForFinish();
                    assertEquals(1, loader.load(0), "old version on disk");

                    // Holding the region file's monitor stops the IO thread inside the write (RegionFile.write is
                    // synchronized), i.e. after the chunk left the pending list but before the new data is on disk.
                    net.minecraft.world.chunk.storage.RegionFile region = net.minecraft.world.chunk.storage.RegionFileCache
                            .createOrLoadRegionFile(root.toFile(), 0, 0);
                    synchronized (region) {
                        loader.enqueue(0, 2);
                        awaitInFlight(loader, 0);
                        assertEquals(2, loader.load(0), "load while the save is being written must not read disk");

                        // A newer save queued meanwhile wins over the one being written.
                        loader.enqueue(0, 3);
                        assertEquals(3, loader.load(0), "pending save must win over the in-flight one");
                    }
                    net.minecraft.world.storage.ThreadedFileIOBase.threadedIOInstance.waitForFinish();
                    assertEquals(3, loader.load(0), "newest version on disk after the writes");
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        }

        /** /save-all flush writes on another thread; finishing its own save must not hide the IO thread's one. */
        public void testFlushWhileIoThreadWritesKeepsBothVisible() throws Exception {
            withChunkDir(root -> {
                try {
                    LoadProbe loader = new LoadProbe(root.toFile());
                    loader.enqueue(0, 1);
                    loader.enqueue(1, 1);
                    net.minecraft.world.storage.ThreadedFileIOBase.threadedIOInstance.waitForFinish();
                    net.minecraft.world.chunk.storage.RegionFile region = net.minecraft.world.chunk.storage.RegionFileCache
                            .createOrLoadRegionFile(root.toFile(), 0, 0);
                    synchronized (region) {
                        loader.enqueue(0, 2);
                        awaitInFlight(loader, 0);
                        // The flush runs on this thread, which holds the region monitor, so it completes its write
                        // while the IO thread is still stuck in the middle of writing chunk 0.
                        loader.enqueue(1, 2);
                        loader.saveExtraData();
                        assertEquals(2, loader.load(1), "flushed chunk is on disk");
                        assertEquals(2, loader.load(0), "chunk still being written by the IO thread stays visible");
                    }
                    net.minecraft.world.storage.ThreadedFileIOBase.threadedIOInstance.waitForFinish();
                    assertEquals(2, loader.load(0));
                    assertEquals(2, loader.load(1));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        }

        public void testChunkExistsDuringFirstSave() throws Exception {
            withChunkDir(root -> {
                try {
                    LoadProbe loader = new LoadProbe(root.toFile());
                    assertFalse(loader.chunkExists(null, 5, 0));
                    // Create the region file first so the IO thread blocks on it, not on the file cache.
                    loader.enqueue(4, 0);
                    net.minecraft.world.storage.ThreadedFileIOBase.threadedIOInstance.waitForFinish();
                    net.minecraft.world.chunk.storage.RegionFile region = net.minecraft.world.chunk.storage.RegionFileCache
                            .createOrLoadRegionFile(root.toFile(), 5, 0);
                    synchronized (region) {
                        loader.enqueue(5, 7);
                        awaitInFlight(loader, 5);
                        assertTrue(loader.chunkExists(null, 5, 0), "a chunk being saved for the first time exists");
                        assertEquals(7, loader.load(5), "and loads instead of being regenerated");
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        }

        public void testWorldDataFlushAndCrashShutdown() throws Exception {
            java.nio.file.Path root = java.nio.file.Files.createTempDirectory("hodgepodge-world-save-");
            java.nio.file.Path file = root.resolve("data.dat");
            java.nio.file.Path blocked = root.resolve("map.dat");
            java.nio.file.Path blocker = blocked.resolve("keep");
            com.mitchej123.hodgepodge.util.WorldDataSaver saver = com.mitchej123.hodgepodge.util.WorldDataSaver.INSTANCE;
            net.minecraft.nbt.NBTTagCompound data = new net.minecraft.nbt.NBTTagCompound();
            data.setString("value", "saved");
            server.worldServers = new WorldServer[] { world };
            try {
                saver.saveData(file.toFile(), data, false, false);
                new net.minecraft.command.server.CommandSaveAll()
                        .processCommand(mock(net.minecraft.command.ICommandSender.class), new String[] { "flush" });
                assertEquals("saved", net.minecraft.nbt.CompressedStreamTools.read(file.toFile()).getString("value"));

                java.nio.file.Files.createDirectory(blocked);
                java.nio.file.Files.write(blocker, new byte[] { 1 });
                saver.saveData(blocked.toFile(), data, false, false);
                assertThrows(
                        net.minecraft.command.CommandException.class,
                        () -> new net.minecraft.command.server.CommandSaveAll().processCommand(
                                mock(net.minecraft.command.ICommandSender.class),
                                new String[] { "flush" }));
                org.mockito.Mockito.doThrow(new IllegalStateException("injected shutdown failure")).when(server)
                        .stopServer();
                doCallRealMethod().when(server).run();
                server.run();
                java.nio.file.Files.delete(blocker);
                java.nio.file.Files.delete(blocked);
                net.minecraft.nbt.NBTTagCompound restored = new net.minecraft.nbt.NBTTagCompound();
                restored.setString("value", "restored");
                net.minecraft.nbt.CompressedStreamTools.write(restored, blocked.toFile());
                saver.saveData(file.toFile(), data, false, false);
                saver.flush();
                assertEquals(
                        "restored",
                        net.minecraft.nbt.CompressedStreamTools.read(blocked.toFile()).getString("value"));
            } finally {
                saver.closeSession();
                if (java.nio.file.Files.isDirectory(blocked)) java.nio.file.Files.deleteIfExists(blocker);
                java.nio.file.Files.deleteIfExists(blocked);
                java.nio.file.Files.deleteIfExists(file);
                java.nio.file.Files.delete(root);
            }
        }

        @SubscribeEvent
        public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
            sequence.add("logout event");
            openAtLogoutEvent = event.player.openContainer;
        }

        @SubscribeEvent
        public void onLivingDeath(LivingDeathEvent event) {
            if (!cancelDeath) return;
            sequence.add("death event");
            event.entityLiving.setHealth(5.0F);
            event.setCanceled(true);
        }

        @SubscribeEvent
        public void onToss(ItemTossEvent event) {
            ItemStack stack = event.entityItem.getEntityItem();
            sequence.add("drop " + stack.stackSize);
            if (goldKillsWhenTossed && stack.getItem() == Items.gold_ingot) {
                event.player.attackEntityFrom(new DamageSource("gold").setDamageBypassesArmor(), Float.MAX_VALUE);
            }
        }

        @SubscribeEvent
        public void onDrops(PlayerDropsEvent event) {
            event.drops.forEach(drop -> graveItems.add(drop.getEntityItem()));
            event.setCanceled(true);
        }

        @SubscribeEvent
        public void onNetworkDisconnect(FMLNetworkEvent.ServerDisconnectionFromClientEvent event) {
            disconnectPosts++;
            throw new IllegalStateException("disconnect listener failed");
        }

        public void testDeniedDuplicateDoesNotKickPreviousSession() throws Exception {
            EntityPlayerMP previous = player(true);
            NetworkManager previousManager = previous.playerNetServerHandler.func_147362_b();
            doReturn("Denied by admission check").when(scm).allowUserToConnect(any(), any());
            NetworkManager replacement = login();
            network.networkTick();
            network.networkTick();

            assertFalse(replacement.isChannelOpen());
            assertEquals("Denied by admission check", replacement.getExitMessage().getUnformattedText());
            assertNull(LoginSessionState.getAcceptedUuid(replacement));
            assertTrue(previousManager.isChannelOpen());
            assertFalse(LoginSessionState.isSuperseded(previousManager));
            assertTrue(scm.playerEntityList.contains(previous));
            verify(previous.playerNetServerHandler, never()).kickPlayerFromServer(any());
            assertTrue(sequence.isEmpty(), "A denied login must not create a player or log out the existing one");
            assertTrue(saveOverrides.isEmpty());
        }

        public void testReconnectWaitsForRealSaveAndCursorAndCraftingCleanup() throws Exception {
            EntityPlayerMP previous = player(true);
            previous.inventory.setInventorySlotContents(0, new ItemStack(Items.diamond, 64));
            previous.inventory.setItemStack(new ItemStack(Items.diamond, 2));
            ContainerWorkbench workbench = new ContainerWorkbench(previous.inventory, world, 0, 0, 0) {

                @Override
                public void onCraftMatrixChanged(IInventory inventory) {
                    // Recipe discovery is unrelated to closing the real crafting inventory.
                }
            };
            workbench.craftMatrix.setInventorySlotContents(0, new ItemStack(Items.diamond, 3));
            previous.openContainer = workbench;
            NetworkManager replacement = login();

            network.networkTick();
            assertFalse(previous.playerNetServerHandler.func_147362_b().isChannelOpen());
            assertNull(LoginSessionState.getAcceptedUuid(replacement));
            assertTrue(savedInventory.isEmpty());
            verify(scm, never()).createPlayerForUser(any());

            network.networkTick();
            assertEquals(Arrays.asList("logout event", "drop 2", "drop 3", "save", "replacement created"), sequence);
            assertEquals(Arrays.asList(64), savedInventory);
            assertTrue(previous.isDead);
            assertNull(previous.inventory.getItemStack());
            assertNull(workbench.craftMatrix.getStackInSlot(0));
            assertFalse(scm.playerEntityList.contains(previous));
            assertFalse(world.playerEntities.contains(previous));
            assertEquals(PLAYER_UUID, LoginSessionState.getAcceptedUuid(replacement));
        }

        public void testEarlyModLogoutThenQueuedDropGetsFinalSaveBeforeReconnect() throws Exception {
            EntityPlayerMP previous = player(true);
            previous.inventory.setInventorySlotContents(0, new ItemStack(Items.diamond, 64));
            NetworkManager previousManager = previous.playerNetServerHandler.func_147362_b();
            ((EmbeddedChannel) previousManager.channel()).writeInbound(new C07PacketPlayerDigging(3, 0, 0, 0, 0));

            // ServerUtilities' AFK cleanup calls onDisconnect without closing the still-serviced connection.
            previous.playerNetServerHandler.onDisconnect(new ChatComponentText("AFK"));
            assertEquals(Arrays.asList(64), savedInventory);
            assertTrue(previousManager.isChannelOpen());
            assertTrue(scm.playerEntityList.isEmpty());

            NetworkManager replacement = login();
            network.networkTick();
            assertNull(previous.inventory.getStackInSlot(0));
            assertTrue(sequence.contains("drop 64"), "The queued packet must really drop the inventory stack");
            assertNull(LoginSessionState.getAcceptedUuid(replacement));
            for (int i = 0; i < 5; i++) network.networkTick();
            assertFalse(previousManager.isChannelOpen());
            assertEquals(Arrays.asList(64), savedInventory);
            assertNull(LoginSessionState.getAcceptedUuid(replacement));

            network.networkTick();
            assertEquals(Arrays.asList(64, 0), savedInventory);
            assertEquals(PLAYER_UUID, LoginSessionState.getAcceptedUuid(replacement));
            verify(previous.playerNetServerHandler, times(2)).onDisconnect(any());
        }

        public void testUnfinishedHandshakeClosesWithoutSavingOrClosingContainers() throws Exception {
            EntityPlayerMP arriving = player(false);
            NetworkManager manager = arriving.playerNetServerHandler.func_147362_b();
            // FML installs the play handler before the player enters the world, and clears this field meanwhile.
            arriving.playerNetServerHandler = null;
            NetworkManager replacement = login();
            for (int i = 0; i < 5; i++) {
                network.networkTick();
                assertTrue(manager.isChannelOpen());
                assertNull(LoginSessionState.getAcceptedUuid(replacement));
            }
            network.networkTick();
            assertFalse(manager.isChannelOpen());
            assertTrue(LoginSessionState.isPreWorldClose(manager));
            assertNull(LoginSessionState.getAcceptedUuid(replacement));
            network.networkTick();
            assertTrue(savedInventory.isEmpty());
            assertTrue(saveOverrides.isEmpty());
            assertFalse(arriving.isDead);
            assertEquals(PLAYER_UUID, LoginSessionState.getAcceptedUuid(replacement));
            assertEquals(0, server.getTickCounter(), "Network deadlines also work while world ticking is paused");
        }

        public void testSupersededHandshakeClosingEarlySkipsLogout() throws Exception {
            EntityPlayerMP arriving = player(false);
            NetworkManager manager = arriving.playerNetServerHandler.func_147362_b();
            arriving.playerNetServerHandler = null;
            when(server.isSinglePlayer()).thenReturn(true);
            when(server.getServerOwner()).thenReturn("test-player");
            NetworkManager replacement = login();
            network.networkTick();
            assertTrue(manager.isChannelOpen());
            assertNull(LoginSessionState.getAcceptedUuid(replacement));

            // The client can cancel before the barrier's five-tick forced close.
            manager.closeChannel(new ChatComponentText("Client cancelled handshake"));
            network.networkTick();
            assertEquals(Arrays.asList("replacement created"), sequence);
            assertTrue(savedInventory.isEmpty());
            assertTrue(saveOverrides.isEmpty(), "Never enter the integrated-server host NBT save override");
            assertFalse(arriving.isDead);
            verify(server, never()).initiateShutdown();
            assertEquals(PLAYER_UUID, LoginSessionState.getAcceptedUuid(replacement));
        }

        public void testWaitersShareGraceWhenHandshakeCompletesBeforeForcedClose() throws Exception {
            EntityPlayerMP arriving = player(false);
            NetHandlerPlayServer handler = arriving.playerNetServerHandler;
            NetworkManager manager = handler.func_147362_b();
            arriving.playerNetServerHandler = null;
            NetworkManager first = login();
            NetworkManager second = login();
            for (int i = 0; i < 4; i++) network.networkTick();
            assertTrue(manager.isChannelOpen());
            assertTrue(LoginSessionState.isPreWorldClose(manager));
            verify(handler, never()).kickPlayerFromServer(any());

            // FML's main-thread completion packet may install the player before the forced-close deadline.
            arriving.playerNetServerHandler = handler;
            scm.playerLoggedIn(arriving);
            network.networkTick();
            verify(handler, times(1)).kickPlayerFromServer(any());
            assertFalse(manager.isChannelOpen());
            assertFalse(LoginSessionState.isPreWorldClose(manager));
            assertNull(LoginSessionState.getAcceptedUuid(first));
            assertNull(LoginSessionState.getAcceptedUuid(second));
            network.networkTick();
            assertEquals(Arrays.asList(arriving), saveOverrides);
            assertEquals(PLAYER_UUID, LoginSessionState.getAcceptedUuid(first));
            assertNull(
                    LoginSessionState.getAcceptedUuid(second),
                    "The first waiter reserves the UUID in the same tick");
        }

        public void testFailedTransportCloseTimesOutAllWaitersWithoutSaving() throws Exception {
            EntityPlayerMP previous = player(true);
            NetworkManager manager = previous.playerNetServerHandler.func_147362_b();
            int[] closeRequests = { 0 };
            // A broken pipeline can hold both the kick's write promise and close itself. Ordinary channels do close.
            ChannelOutboundHandlerAdapter stalled = new ChannelOutboundHandlerAdapter() {

                @Override
                public void write(ChannelHandlerContext context, Object packet, ChannelPromise promise) {
                    if (!(packet instanceof S40PacketDisconnect)) context.write(packet, promise);
                }

                @Override
                public void close(ChannelHandlerContext context, ChannelPromise promise) {
                    closeRequests[0]++;
                }
            };
            manager.channel().pipeline().addFirst(stalled);
            try {
                NetworkManager first = login();
                NetworkManager second = login();
                for (int i = 0; i < 60; i++) {
                    network.networkTick();
                    assertTrue(first.isChannelOpen());
                    assertTrue(second.isChannelOpen());
                }
                network.networkTick();
                assertFalse(first.isChannelOpen());
                assertFalse(second.isChannelOpen());
                assertTrue(manager.isChannelOpen());
                assertEquals(1, closeRequests[0]);
                verify(previous.playerNetServerHandler, times(1)).kickPlayerFromServer(any());
                assertTrue(savedInventory.isEmpty());
                verify(scm, never()).createPlayerForUser(any());
            } finally {
                manager.channel().pipeline().remove(stalled);
            }
        }

        public void testAmbiguousStrandedSaveIsBlockedBeforeSubclassAndLiveLogoutStillSaves() throws Exception {
            EntityPlayerMP stranded = player(true);
            managers.remove(stranded.playerNetServerHandler.func_147362_b());
            EntityPlayerMP live = player(true);
            live.inventory.setInventorySlotContents(0, new ItemStack(Items.diamond, 32));
            NetworkManager replacement = login();
            network.networkTick();
            scm.saveAllPlayerData();
            assertEquals(Arrays.asList(live), saveOverrides);
            assertEquals(Arrays.asList(32), savedInventory);
            network.networkTick();
            assertEquals(Arrays.asList(live, live), saveOverrides);
            assertEquals(Arrays.asList(32, 32), savedInventory);

            // Even an explicit mod logout must not let the stranded copy overwrite the live player's save.
            stranded.playerNetServerHandler.onDisconnect(new ChatComponentText("mod cleanup"));
            assertTrue(stranded.isDead);
            assertEquals(Arrays.asList(live, live), saveOverrides);
            network.networkTick();
            assertEquals(PLAYER_UUID, LoginSessionState.getAcceptedUuid(replacement));
        }

        public void testClosePostedBeforeSupersessionIsNotPostedAgain() throws Exception {
            NetworkManager manager = manager();
            NetworkDispatcher dispatcher = new NetworkDispatcher(manager, scm);
            ChannelHandlerContext context = manager.channel().pipeline().context(manager);
            assertThrows(IllegalStateException.class, () -> dispatcher.close(context, manager.channel().newPromise()));
            assertTrue(manager.isChannelOpen());
            assertEquals(1, disconnectPosts);

            LoginSessionState.markSuperseded(manager, 0);
            ChannelPromise closed = manager.channel().newPromise();
            dispatcher.close(context, closed);
            assertTrue(closed.isSuccess());
            assertFalse(manager.isChannelOpen());
            assertEquals(1, disconnectPosts);
        }

        public void testSupersededCloseFinishesEvenWhenDisconnectListenerThrows() throws Exception {
            NetworkManager manager = manager();
            NetworkDispatcher dispatcher = new NetworkDispatcher(manager, scm);
            LoginSessionState.markSuperseded(manager, 0);
            ChannelPromise closed = manager.channel().newPromise();
            dispatcher.close(manager.channel().pipeline().context(manager), closed);
            assertTrue(closed.isSuccess());
            assertFalse(manager.isChannelOpen());
            assertEquals(1, disconnectPosts);
        }

        public void testLethalTossOnLogoutLeavesNoGrave() throws Exception {
            EntityPlayerMP player = livingPlayer();
            player.inventory.setInventorySlotContents(0, new ItemStack(Items.diamond, 64));
            ((ContainerPlayer) player.inventoryContainer).craftMatrix
                    .setInventorySlotContents(0, new ItemStack(Items.gold_ingot));
            player.openContainer = workbench(player, new ItemStack(Items.gold_ingot), new ItemStack(Items.diamond, 3));
            goldKillsWhenTossed = true;

            player.playerNetServerHandler.onDisconnect(new ChatComponentText("Client quit"));

            assertEquals(Arrays.asList("logout event", "drop 1", "drop 3", "drop 1", "save"), sequence);
            assertEquals(Arrays.asList(20.0F), savedHealth);
            assertEquals(Arrays.asList(64), savedInventory);
            assertTrue(graveItems.isEmpty());
            assertFalse(scm.playerEntityList.contains(player));
        }

        public void testLethalTossStillKillsWhenThePlayerClosesTheWindow() throws Exception {
            goldKillsWhenTossed = true;
            for (boolean leavingWorld : new boolean[] { false, true }) {
                sequence.clear();
                graveItems.clear();
                EntityPlayerMP player = livingPlayer();
                player.inventory.setInventorySlotContents(0, new ItemStack(Items.diamond, 64));
                // Does not clear its slots, so closing it twice would toss the diamonds twice.
                player.openContainer = new TestWindow() {

                    @Override
                    public void onContainerClosed(EntityPlayer owner) {
                        owner.dropPlayerItemWithRandomChoice(new ItemStack(Items.gold_ingot), false);
                        owner.dropPlayerItemWithRandomChoice(new ItemStack(Items.diamond, 3), false);
                    }
                };
                if (leavingWorld) player.setDead();
                else player.closeContainer();

                assertEquals(0.0F, player.getHealth());
                assertEquals(Arrays.asList("drop 1", "drop 3"), sequence);
                assertEquals(1, graveItems.size());
            }
        }

        public void testLogoutSavesItemsReturnedByTheClosedWindow() throws Exception {
            EntityPlayerMP player = livingPlayer();
            player.openContainer = workbench(player, new ItemStack(Items.diamond, 3));
            returnItemsOnClose();

            player.playerNetServerHandler.onDisconnect(new ChatComponentText("Client quit"));

            assertEquals(Arrays.asList(3), savedInventory);
            assertTrue(HodgepodgeEventHandler.closingContainers.isEmpty());
        }

        public void testFailedCloseStillSavesAndRunsOnce() throws Exception {
            EntityPlayerMP player = livingPlayer();
            player.inventory.setInventorySlotContents(0, new ItemStack(Items.diamond, 64));
            player.openContainer = new TestWindow() {

                @Override
                public void onContainerClosed(EntityPlayer owner) {
                    sequence.add("close");
                    throw new IllegalStateException("close failed");
                }
            };

            player.playerNetServerHandler.onDisconnect(new ChatComponentText("Client quit"));

            assertEquals(Arrays.asList("logout event", "close", "save"), sequence);
            assertEquals(Arrays.asList(64), savedInventory);
            assertFalse(scm.playerEntityList.contains(player));
        }

        public void testServerStopClosesEveryWindowBeforeSaving() throws Exception {
            EntityPlayerMP first = livingPlayer();
            EntityPlayerMP second = livingPlayer();
            first.openContainer = savesOnClose();
            second.openContainer = savesOnClose();

            stopServer();

            assertEquals(Arrays.asList("close", "close", "save", "save"), sequence);
            assertEquals(Arrays.asList(7, 7), savedInventory);
        }

        public void testServerStopProtectsNearbyPlayers() throws Exception {
            EntityPlayerMP first = livingPlayer();
            EntityPlayerMP second = livingPlayer();
            first.inventory.setInventorySlotContents(0, new ItemStack(Items.diamond, 9));
            second.inventory.setInventorySlotContents(0, new ItemStack(Items.diamond, 9));
            // Each hurts the other, so the order they close in does not matter.
            first.openContainer = killsOnClose(second);
            second.openContainer = killsOnClose(first);

            stopServer();

            assertEquals(Arrays.asList(20.0F, 20.0F), savedHealth);
            assertEquals(Arrays.asList(9, 9), savedInventory);
            assertTrue(graveItems.isEmpty());
        }

        public void testItemsLeftAfterALethalClickAreNotLost() throws Exception {
            returnItemsOnClose();
            goldKillsWhenTossed = true;
            for (boolean logout : new boolean[] { false, true }) {
                EntityPlayerMP player = livingPlayer();
                player.inventory.setItemStack(new ItemStack(Items.gold_ingot));
                player.openContainer = workbench(player, new ItemStack(Items.diamond, 3));
                throwHeldItem(player, 0);
                clearInvocations(world);

                if (logout) player.playerNetServerHandler.onDisconnect(new ChatComponentText("Client quit"));
                else player.playerNetServerHandler.processCloseWindow(mock(C0DPacketCloseWindow.class));

                assertNull(player.inventory.getStackInSlot(0));
                verify(world, times(1)).spawnEntityInWorld(any());
            }
        }

        public void testItemsLeftAfterALethalClickAreReturnedWithKeepInventory() throws Exception {
            returnItemsOnClose();
            goldKillsWhenTossed = true;
            EntityPlayerMP player = livingPlayer();
            world.getGameRules().setOrCreateGameRule("keepInventory", "true");
            player.inventory.setItemStack(new ItemStack(Items.gold_ingot));
            player.openContainer = workbench(player, new ItemStack(Items.diamond, 3));

            throwHeldItem(player, 0);
            player.closeContainer();

            assertEquals(0.0F, player.getHealth());
            assertEquals(3, player.inventory.getStackInSlot(0).stackSize);
        }

        public void testItemsLeftAfterALethalCloseAreNotLost() throws Exception {
            returnItemsOnClose();
            goldKillsWhenTossed = true;
            EntityPlayerMP player = livingPlayer();
            player.inventory.setInventorySlotContents(0, new ItemStack(Items.diamond, 64));
            player.openContainer = workbench(player, new ItemStack(Items.gold_ingot), new ItemStack(Items.diamond, 3));
            clearInvocations(world);

            player.closeContainer();

            assertEquals(1, graveItems.size());
            assertNull(player.inventory.getStackInSlot(0));
            verify(world, times(2)).spawnEntityInWorld(any());
            assertTrue(HodgepodgeEventHandler.closingContainers.isEmpty());
        }

        public void testDeathPutsTheItemsOfTheWindowInTheGrave() throws Exception {
            returnItemsOnClose();
            EntityPlayerMP player = livingPlayer();
            player.openContainer = workbench(player, new ItemStack(Items.diamond, 3));

            player.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);

            assertEquals(1, graveItems.size());
            assertEquals(3, graveItems.get(0).stackSize);
        }

        public void testDeathClosesTheWindowBeforeDrops() throws Exception {
            EntityPlayerMP player = livingPlayer();
            player.openContainer = savesOnClose();

            player.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);
            player.setDead();

            assertEquals(Arrays.asList("close"), sequence);
            assertEquals(1, graveItems.size());
            assertEquals(7, graveItems.get(0).stackSize);
        }

        public void testLogoutListenersStillSeeTheOpenWindow() throws Exception {
            EntityPlayerMP player = livingPlayer();
            Container window = savesOnClose();
            player.openContainer = window;

            player.playerNetServerHandler.onDisconnect(new ChatComponentText("Client quit"));

            assertEquals(window, openAtLogoutEvent);
            assertEquals(Arrays.asList("logout event", "close", "save"), sequence);
            assertEquals(Arrays.asList(7), savedInventory);
        }

        public void testLethalThrowOfTheHeldItemLeavesTheClickIntact() throws Exception {
            goldKillsWhenTossed = true;
            for (int button : new int[] { 0, 1 }) {
                sequence.clear();
                graveItems.clear();
                EntityPlayerMP player = livingPlayer();
                player.inventory.setInventorySlotContents(0, new ItemStack(Items.diamond, 64));
                player.inventory.setItemStack(new ItemStack(Items.gold_ingot));
                player.openContainer = workbench(player);

                throwHeldItem(player, button);

                assertEquals(0.0F, player.getHealth());
                assertNull(player.inventory.getItemStack());
                assertEquals(Arrays.asList("drop 1"), sequence);
                assertEquals(1, graveItems.size());
            }
        }

        public void testDeathAfterAClickStillClosesTheWindow() throws Exception {
            EntityPlayerMP player = livingPlayer();
            player.openContainer = savesOnClose();
            player.inventory.setItemStack(new ItemStack(Items.gold_ingot));
            throwHeldItem(player, 0);

            player.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);

            assertEquals(Arrays.asList("drop 1", "close"), sequence);
            assertEquals(1, graveItems.size());
        }

        public void testCanceledDeathClosesTheWindowFirstAndLeavesThePlayerVulnerable() throws Exception {
            EntityPlayerMP player = livingPlayer();
            player.openContainer = savesOnClose();
            cancelDeath = true;

            player.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);

            assertEquals(Arrays.asList("close", "death event"), sequence);
            assertEquals(5.0F, player.getHealth());
            player.hurtResistantTime = 0;
            assertTrue(player.attackEntityFrom(DamageSource.outOfWorld, 1.0F));
        }

        public void testFailedClosePacketStillClosesTheWindow() throws Exception {
            EntityPlayerMP player = livingPlayer();
            player.openContainer = savesOnClose();
            doThrow(new IllegalStateException("send failed")).when(player.playerNetServerHandler)
                    .sendPacket(isA(S2EPacketCloseWindow.class));

            player.playerNetServerHandler.onDisconnect(new ChatComponentText("Client quit"));

            assertEquals(Arrays.asList("logout event", "close", "save"), sequence);
            assertEquals(Arrays.asList(7), savedInventory);
        }

        public void testAutosaveKeepsWindowsOpen() throws Exception {
            EntityPlayerMP player = livingPlayer();
            Container window = savesOnClose();
            player.openContainer = window;

            scm.saveAllPlayerData();

            assertEquals(Arrays.asList("save"), sequence);
            assertEquals(window, player.openContainer);
        }

        private void returnItemsOnClose() {
            oldReturnSetting = TweaksConfig.avoidDroppingItemsWhenClosing;
            TweaksConfig.avoidDroppingItemsWhenClosing = true;
            returnItems = new HodgepodgeEventHandler();
            MinecraftForge.EVENT_BUS.register(returnItems);
        }

        private void stopServer() throws Exception {
            when(Loader.instance().hasReachedState(LoaderState.SERVER_STARTED)).thenReturn(true);
            setField(MinecraftServer.class, server, "serverConfigManager", scm);
            setField(MinecraftServer.class, server, "usageSnooper", mock(PlayerUsageSnooper.class));
            doCallRealMethod().when(server).stopServer();
            server.stopServer();
        }

        private Container killsOnClose(EntityPlayer victim) {
            return new TestWindow() {

                @Override
                public void onContainerClosed(EntityPlayer owner) {
                    victim.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);
                }
            };
        }

        /** Clicks outside the open window: button 0 throws the whole stack, 1 a single item. */
        private void throwHeldItem(EntityPlayerMP player, int button) {
            C0EPacketClickWindow click = mock(C0EPacketClickWindow.class);
            when(click.func_149548_c()).thenReturn(player.openContainer.windowId);
            when(click.func_149544_d()).thenReturn(-999);
            when(click.func_149543_e()).thenReturn(button);
            player.playerNetServerHandler.processClickWindow(click);
        }

        /** Like a backpack or cloak: the player's items only change when the window closes. */
        private Container savesOnClose() {
            return new TestWindow() {

                @Override
                public void onContainerClosed(EntityPlayer owner) {
                    sequence.add("close");
                    owner.inventory.setInventorySlotContents(0, new ItemStack(Items.diamond, 7));
                }
            };
        }

        private abstract static class TestWindow extends Container {

            @Override
            public boolean canInteractWith(EntityPlayer ignored) {
                return true;
            }
        }

        private ContainerWorkbench workbench(EntityPlayerMP player, ItemStack... grid) {
            ContainerWorkbench workbench = new ContainerWorkbench(player.inventory, world, 0, 0, 0) {

                @Override
                public void onCraftMatrixChanged(IInventory ignored) {}
            };
            for (int i = 0; i < grid.length; i++) workbench.craftMatrix.setInventorySlotContents(i, grid[i]);
            return workbench;
        }

        /** A real player, for damage, death and drops. */
        private EntityPlayerMP livingPlayer() throws Exception {
            when(world.getBlock(anyInt(), anyInt(), anyInt())).thenReturn(Blocks.air);
            when(world.getSpawnPoint()).thenReturn(new ChunkCoordinates(0, 64, 0));
            when(world.provider.getRandomizedSpawnPoint()).thenReturn(new ChunkCoordinates(0, 64, 0));
            when(world.getGameRules()).thenReturn(new GameRules());
            when(world.getScoreboard()).thenReturn(new Scoreboard());
            doReturn(mock(StatisticsFile.class)).when(scm).func_152602_a(any());
            EntityPlayerMP player = new EntityPlayerMP(
                    server,
                    world,
                    new GameProfile(PLAYER_UUID, "test-player"),
                    new ItemInWorldManager(world));
            setField(EntityPlayerMP.class, player, "field_147101_bU", 0);
            NetworkManager manager = manager();
            manager.setConnectionState(EnumConnectionState.PLAY);
            NetHandlerPlayServer handler = spy(new NetHandlerPlayServer(server, manager, player));
            manager.setNetHandler(handler);
            player.playerNetServerHandler = handler;
            world.playerEntities.add(player);
            scm.playerLoggedIn(player);
            return player;
        }

        private EntityPlayerMP player(boolean installed) throws Exception {
            EntityPlayerMP player = mock(EntityPlayerMP.class);
            when(player.getUniqueID()).thenReturn(PLAYER_UUID);
            when(player.getCommandSenderName()).thenReturn("test-player");
            when(player.getServerForPlayer()).thenReturn(world);
            player.worldObj = world;
            player.inventory = new InventoryPlayer(player);
            player.capturedDrops = new ArrayList<>();
            setField(Entity.class, player, "rand", new Random(0));
            player.inventoryContainer = new Container() {

                @Override
                public boolean canInteractWith(EntityPlayer ignored) {
                    return true;
                }
            };
            player.openContainer = player.inventoryContainer;
            doCallRealMethod().when(player).setDead();
            doCallRealMethod().when(player).closeScreen();
            doCallRealMethod().when(player).closeContainer();
            doCallRealMethod().when((EntityPlayerMPExt_CloseWindows) player).hodgepodge$closeWindows();
            doCallRealMethod().when(player).dropOneItem(anyBoolean());
            doCallRealMethod().when(player).dropPlayerItemWithRandomChoice(any(), anyBoolean());
            doCallRealMethod().when(player).func_146097_a(any(), anyBoolean(), anyBoolean());
            doCallRealMethod().when(player).joinEntityItemWithWorld(any());
            NetworkManager manager = manager();
            manager.setConnectionState(EnumConnectionState.PLAY);
            NetHandlerPlayServer handler = spy(new NetHandlerPlayServer(server, manager, player));
            manager.setNetHandler(handler);
            player.playerNetServerHandler = handler;
            // Keep-alives/world updates need a running server; packet processing and disconnect remain real.
            doNothing().when(handler).onNetworkTick();
            LoginSessionState.setAcceptedUuid(manager, PLAYER_UUID);
            if (installed) {
                world.playerEntities.add(player);
                scm.playerLoggedIn(player);
            }
            return player;
        }

        private NetworkManager login() {
            NetworkManager manager = manager();
            manager.setConnectionState(EnumConnectionState.LOGIN);
            NetHandlerLoginServer handler = new NetHandlerLoginServer(server, manager);
            manager.setNetHandler(handler);
            ((EmbeddedChannel) manager.channel())
                    .writeInbound(new C00PacketLoginStart(new GameProfile(PLAYER_UUID, "test-player")));
            return manager;
        }

        private NetworkManager manager() {
            NetworkManager manager = new NetworkManager(false);
            EmbeddedChannel channel = new EmbeddedChannel(manager);
            channels.add(channel);
            managers.add(manager);
            return manager;
        }

        private static void setField(Class<?> owner, Object target, String name, Object value) throws Exception {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        }
    }
}
