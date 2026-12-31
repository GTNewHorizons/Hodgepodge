package com.mitchej123.hodgepodge.config;

import com.gtnewhorizon.gtnhlib.config.Config;

@Config(modid = "hodgepodge", category = "fixes")
@Config.RequiresMcRestart
public class FixesConfig {

    /* ====== Minecraft fixes start ===== */

    @Config.Comment("Prevent pending chunk saves from losing their place in the file IO queue")
    @Config.DefaultBoolean(true)
    public static boolean fixChunkSaveQueueRace;

    @Config.Comment("Prevent a chunk from being loaded from disk (outdated, or regenerated if never saved) while its newer save is being written")
    @Config.DefaultBoolean(true)
    public static boolean fixChunkLoadDuringSave;

    @Config.Comment("Track which populations wrote into a chunk and save it in the chunk NBT. A chunk only has all its blocks once its own, west, north and north-west populations ran, mods can check this before reading it")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean trackChunkPopulationState;

    @Config.Comment("Report writes of populations into chunks that already have all their blocks, which happens when a feature reaches beyond the chunks its population owns, so mods can update what they read from those chunks. [Requires trackChunkPopulationState]")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean trackChunkPopulationWrites;

    @Config.Comment("Fix Vanilla IOOBE when rendering chunks at a distance larger than 16")
    @Config.DefaultBoolean(true)
    public static boolean fixVanillaIOOBERenderDistance;

    @Config.Comment("Only load languages once per File instead of once per Mod")
    @Config.DefaultBoolean(true)
    public static boolean onlyLoadLanguagesOnce;

    @Config.Comment("Count the size of NBT arrays correctly")
    @Config.DefaultBoolean(true)
    public static boolean fixNbtArraySizeTracking;

    @Config.Comment("Modify the maximum NBT size limit when received as a network packet, to avoid large NBT-related crashes")
    @Config.DefaultBoolean(true)
    public static boolean changeMaxNetworkNbtSizeLimit;

    @Config.Comment("Safely enlarge the potion array before other mods")
    @Config.DefaultBoolean(true)
    public static boolean enlargePotionArray;

    @Config.Comment("Fix sleeping in beds at Y >= 128 moving players into the void on multiplayer")
    @Config.DefaultBoolean(true)
    public static boolean fixBedHeightOverflow;

    @Config.Comment("Fix bogus FMLProxyPacket NPEs on integrated server crashes.")
    @Config.DefaultBoolean(true)
    public static boolean fixBogusIntegratedServerNPEs;

    @Config.Comment("Stop a failed send on an FML mod channel (e.g. to a FakePlayer) from kicking the next player to use that channel. Logs the failure once, throttled, instead.")
    @Config.DefaultBoolean(true)
    public static boolean fixFMLSharedChannelSendFailures;

    @Config.Comment("Patch Forge's @Optional.Interface processor to also strip Signature attribute entries (fixes TypeNotPresentException from Class.getGenericInterfaces when an optional interface's mod is missing)")
    @Config.DefaultBoolean(true)
    public static boolean fixForgeOptionalInterfaceSignature;

    @Config.Comment("Do not flip bottom face textures (1.8+ behavior, see MC-47811)")
    @Config.DefaultBoolean(true)
    public static boolean fixBottomFaceUV;

    @Config.Comment("Fix wrapped chat lines missing colors")
    @Config.DefaultBoolean(true)
    public static boolean fixChatWrappedColors;

    @Config.Comment("Fix text fields cutting off pasted or typed text when replacing a selection made with Ctrl+A or Shift+Home")
    @Config.DefaultBoolean(true)
    public static boolean fixTextFieldSelectionReplaceLength;

    @Config.Comment("Fix /say, /tell, /me losing formatting after the first word")
    @Config.DefaultBoolean(true)
    public static boolean fixCommandFormattingLoss;

    @Config.Comment("Fix disconnect screen button overlapping long kick messages")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixDisconnectScreenLayout;

    @Config.Comment("Fix doors dropping twice in some cases")
    @Config.DefaultBoolean(true)
    public static boolean fixDoorDoubleDrops;

    @Config.Comment("Prevents crash if server sends container with wrong itemStack size")
    @Config.DefaultBoolean(true)
    public static boolean fixContainerPutStacksInSlots;

    @Config.Comment("Backports 1.12's slot shift clicking to prevent recursion when crafting items")
    @Config.DefaultBoolean(true)
    public static boolean fixContainerShiftClickRecursion;

    @Config.Comment("Fixes the debug hitbox of the player beeing offset")
    @Config.DefaultBoolean(true)
    public static boolean fixDebugBoundingBox;

    @Config.Comment("Fix losing attributes on dimension change")
    @Config.DefaultBoolean(true)
    public static boolean fixDimensionChangeAttributes;

    @Config.Comment("Fix a stale player copy left behind when entering the End, which can make the player fall through an empty world after leaving it")
    @Config.DefaultBoolean(true)
    public static boolean fixEndGhostPlayer;

    @Config.Comment("Use current player positions for entity tracking range checks so teleported players become visible")
    @Config.DefaultBoolean(true)
    public static boolean fixPlayerTrackingAfterTeleport;

    @Config.Comment("Hold the player in place after a teleport until their chunk has arrived, so they don't sink into the ground and get stuck")
    @Config.DefaultBoolean(true)
    public static boolean fixStuckAfterTeleport;

    @Config.Comment("Fix duplicate sounds from playing when closing a gui.")
    @Config.DefaultBoolean(true)
    public static boolean fixDuplicateSounds;

    @Config.Comment("Fix vanilla item frame duplication.")
    @Config.DefaultBoolean(true)
    public static boolean fixItemFrameDupe;

    @Config.Comment("Remove stacks with a size of 0 or less from the player inventory and cursor on clicks and don't accept them in item frames")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean removeEmptyStacks;

    @Config.Comment("Prevent players from picking up item entities that are already removed")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixDeadItemPickup;

    @Config.Comment("Fix deleting stack when eating mushroom stew")
    @Config.DefaultBoolean(true)
    public static boolean fixEatingStackedStew;

    @Config.Comment("Fix a class name typo in MinecraftForge's initialize method")
    @Config.DefaultBoolean(true)
    public static boolean fixEffectRendererClassTypo;

    @Config.Comment("Update EntityFX.interpPos before rendering layer-3 lit particles so they do not lag one frame behind camera movement")
    @Config.DefaultBoolean(true)
    public static boolean fixLitParticlesInterpPos;

    @Config.Comment("Fix enchantment levels not displaying properly above a certain value")
    @Config.DefaultBoolean(true)
    public static boolean fixEnchantmentNumerals;

    @Config.Comment("Fix fence connections with other types of fence")
    @Config.DefaultBoolean(true)
    public static boolean fixFenceConnections;

    @Config.Comment("Fix vanilla fire spread sometimes causing NPE on thermos")
    @Config.DefaultBoolean(true)
    public static boolean fixFireSpread;

    @Config.Comment("Fix Forge fluid container registry key")
    @Config.DefaultBoolean(true)
    public static boolean fixFluidContainerRegistryKey;

    @Config.Comment("Replace recursion with iteration in FontRenderer line wrapping code")
    @Config.DefaultBoolean(true)
    public static boolean fixFontRendererLinewrapRecursion;

    @Config.Comment("Fix windowId being set on openContainer even if openGui failed")
    @Config.DefaultBoolean(true)
    public static boolean fixForgeOpenGuiHandlerWindowId;

    @Config.Comment("Fix the Forge update checker")
    @Config.DefaultBoolean(true)
    public static boolean fixForgeUpdateChecker;

    @Config.Comment("Fix vanilla issue where player sounds register as animal sounds")
    @Config.DefaultBoolean(true)
    public static boolean fixFriendlyCreatureSounds;

    @Config.Comment("Fix vanilla furnaces' burn time overflowing from long burn time fuel")
    @Config.DefaultBoolean(true)
    public static boolean fixFuelOverflow;

    @Config.Comment("Fix Volume Slider is ineffective until reaching the lower end")
    @Config.DefaultBoolean(true)
    public static boolean logarithmicVolumeControl;

    @Config.Comment("Fix vanilla light calculation sometimes cause NPE on thermos")
    @Config.DefaultBoolean(true)
    public static boolean fixGetBlockLightValue;

    @Config.Comment("Fix vanilla GL state bugs causing lighting glitches in various perspectives (MC-10135).")
    @Config.DefaultBoolean(true)
    public static boolean fixGlStateBugs;

    @Config.Comment("Fix Game Over GUI buttons disabled if switching fullscreen")
    @Config.DefaultBoolean(true)
    public static boolean fixGuiGameOver;

    @Config.Comment("Fix arm not swinging when having too much haste")
    @Config.DefaultBoolean(true)
    public static boolean fixHasteArmSwing;

    @Config.Comment("Fix Drawer + Hopper voiding items")
    @Config.DefaultBoolean(true)
    public static boolean fixHopperVoidingItems;

    @Config.Comment("Fix oversized chat message kicking player.")
    @Config.DefaultBoolean(true)
    public static boolean fixHugeChatKick;

    @Config.Comment("Send a translatable message instead of a hardcoded English one when rejecting logins while the server is still starting")
    @Config.DefaultBoolean(true)
    public static boolean fixHandshakeStartingKickTranslatable;

    @Config.Comment("Answer one status request and one ping per server list connection and then close it, like later Minecraft versions")
    @Config.DefaultBoolean(true)
    public static boolean answerServerListPingOnce;

    @Config.Comment("Fix the bug that makes fireballs stop moving when chunk unloads")
    @Config.DefaultBoolean(true)
    public static boolean fixImmobileFireballs;

    @Config.Comment("Fix crash in the controls menu when two keybind categories share the same localized name")
    @Config.DefaultBoolean(true)
    public static boolean fixKeybindCategorySorting;

    @Config.Comment("Fix Sugar Cane inability to replace replaceable blocks indirectly.")
    @Config.DefaultBoolean(true)
    public static boolean fixSugarCanePlacement;

    @Config.Comment("Fix an overflow of the dimension id when a player logins on a server")
    @Config.DefaultBoolean(true)
    public static boolean fixLoginDimensionIDOverflow;

    @Config.Comment("Fixes the damage of the Thick Neutron Reflectors in the MT Core recipe (Advanced Solar Panels)")
    @Config.DefaultBoolean(true)
    public static boolean fixMTCoreRecipe;

    @Config.Comment("Allows the server to assign the logged in UUID to the same username when online_mode is false")
    @Config.DefaultBoolean(true)
    public static boolean fixNetHandlerLoginServerOfflineMode;

    @Config.Comment("Hold back a login until any earlier session for the same UUID has finished leaving the world, "
            + "instead of letting both exist at once and duplicating the player's inventory")
    @Config.DefaultBoolean(true)
    public static boolean fixPlayerCloningOnReconnect;

    @Config.Comment("Close a player's windows before saving them on logout or server stop, before dropping their items on "
            + "death and before changing dimension, so that nothing changes their items afterwards")
    @Config.DefaultBoolean(true)
    public static boolean closeWindowsBeforePlayerSave;

    @Config.Comment("Prevents crash if server sends itemStack with index larger than client's container")
    @Config.DefaultBoolean(true)
    public static boolean fixNetHandlerPlayClientHandleSetSlot;

    @Config.Comment("Fix NPE in Netty's Bootstrap class")
    @Config.DefaultBoolean(true)
    public static boolean fixNettyNPE;

    @Config.Comment("Fix northwest bias on RandomPositionGenerator")
    @Config.DefaultBoolean(true)
    public static boolean fixNorthWestBias;

    @Config.Comment("Prevent tall grass and such to affect the perspective camera")
    @Config.DefaultBoolean(true)
    public static boolean fixPerspectiveCamera;

    @Config.Comment("Orient particles from the render view entity instead of the player, so detached cameras (freecam, spectator-likes) do not tilt them (MC-46445)")
    @Config.DefaultBoolean(true)
    public static boolean fixCameraParticleRotation;

    @Config.Comment("Allow some mods to properly fetch the player skin")
    @Config.DefaultBoolean(true)
    public static boolean fixPlayerSkinFetching;

    @Config.Comment("Cache the local player's skin texture profile to disk by UUID so skins and capes still load offline from assets/skins")
    @Config.DefaultBoolean(true)
    public static boolean cacheLocalPlayerSkinProfile;

    @Config.Comment("Preserve the order of quads in terrain pass 1")
    @Config.DefaultBoolean(true)
    public static boolean fixPreserveQuadOrder;

    @Config.Comment("Properly display level of potion effects in the inventory and on tooltips")
    @Config.DefaultBoolean(true)
    public static boolean fixPotionEffectNumerals;

    @Config.Comment("Fix crashes with ConcurrentModificationException because of incorrectly iterating over active potions")
    @Config.DefaultBoolean(true)
    public static boolean fixPotionIterating;

    @Config.Comment("Fix potion effect panel rendering glitched when certain items are held on the cursor (Forge GL state bug)")
    @Config.DefaultBoolean(true)
    public static boolean fixPotionEffectAlphaTest;

    @Config.Comment("Fix creative tab backgrounds showing black corners when alpha test is left disabled by item rendering (Forge GL state bug)")
    @Config.DefaultBoolean(true)
    public static boolean fixCreativeTabAlphaTest;

    @Config.Comment("Fix XP and jump bar transparent pixels turning black when alpha test is left disabled by item rendering (Forge GL state bug)")
    @Config.DefaultBoolean(true)
    public static boolean fixXpBarAlphaTest;

    @Config.Comment("Fix potions >= 128")
    @Config.DefaultBoolean(true)
    public static boolean fixPotionLimit;

    @Config.Comment("Fix powered, detector and activator rails dropping twice in some cases")
    @Config.DefaultBoolean(true)
    public static boolean fixRailDoubleDrops;

    @Config.Comment({ "Properly sync with the client potion durations longer than 27 minutes" })
    @Config.DefaultBoolean(true)
    public static boolean fixLongPotionDuration;

    @Config.Comment("Display timers longer than an hour as h:mm:ss instead of vanilla's unbounded mm:ss")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixLongTimerFormat;

    @Config.Comment("Fix game window becoming not resizable after toggling fullscrean in any way")
    @Config.DefaultBoolean(true)
    public static boolean fixResizableFullscreen;

    @Config.Comment("Only use a server resource pack on the server that sent it: ignore one sent before the join, store each download under its own address, and unload it on leaving even if a later download failed")
    @Config.DefaultBoolean(true)
    public static boolean fixServerResourcePackLifetime;

    @Config.Comment("Fix resource pack folder not opening on Windows if file path has a space")
    @Config.DefaultBoolean(true)
    public static boolean fixResourcePackOpening;

    @Config.Comment("Fix too many allocations from Chunk Coordinate Int Pair")
    @Config.DefaultBoolean(true)
    public static boolean fixTooManyAllocationsChunkPositionIntPair;

    @Config.Comment("[Experimental] Add option to separate simulation distance from rendering distance (Incompatible with optifine, will automatically be disabled). WARNING: May lead to TPS issues")
    @Config.DefaultBoolean(false)
    public static boolean addSimulationDistance_WIP;

    @Config.Comment("Fix RCON Threading by forcing it to run on the main thread")
    @Config.DefaultBoolean(true)
    public static boolean fixRconThreading;

    @Config.Comment("Fix vanilla disconnect messages being sent as hardcoded English text instead of translation keys")
    @Config.DefaultBoolean(true)
    public static boolean fixUnlocalizedDisconnectMessages;

    @Config.Comment("Fix exiting fullscreen when you tab out of the game")
    @Config.DefaultBoolean(true)
    public static boolean fixUnfocusedFullscreen;

    @Config.Comment("Fix URISyntaxException in forge.")
    @Config.DefaultBoolean(true)
    public static boolean fixUrlDetection;

    @Config.Comment("Fixes full bounding box ladder unchecked getBlock() calls")
    @Config.DefaultBoolean(true)
    public static boolean fixFullBoundingBoxLadderUncheckedGetBlock;

    @Config.Comment("Fixes various unchecked vanilla getBlock() methods")
    @Config.DefaultBoolean(true)
    public static boolean fixVanillaUnprotectedGetBlock;

    @Config.Comment("Fixes village unchecked getBlock() calls")
    @Config.DefaultBoolean(true)
    public static boolean fixVillageUncheckedGetBlock;

    @Config.Comment("Increase the maximum network packet size from the default of 2MiB")
    @Config.DefaultBoolean(true)
    public static boolean increasePacketSizeLimit;

    @Config.Comment("Stacks picked up per tick")
    @Config.RangeInt(min = 1, max = 64)
    @Config.DefaultInt(36)
    public static int itemStacksPickedUpPerTick;

    @Config.Comment("Log oversized chat message to console. WARNING: might create huge log files if this happens very often.")
    @Config.DefaultBoolean(true)
    public static boolean logHugeChat;

    @Config.Comment("The maximum memory in bytes that NBT received as a network packet can use. Vanilla allows 2097152 (2 MiB), but only counts the data itself.")
    @Config.RangeInt(min = 1024, max = 1024 * 1024 * 1024)
    @Config.DefaultInt(256 * 1024 * 1024)
    public static int maxNetworkNbtSizeLimit;

    @Config.Comment("Fix too early light initialization")
    @Config.DefaultBoolean(true)
    public static boolean optimizeWorldUpdateLight;

    @Config.Comment("The maximum size limit in bytes of a network packet to accept, the vanilla value is 2097152 (2 MiB).")
    @Config.RangeInt(min = 1024, max = 1024 * 1024 * 1024)
    @Config.DefaultInt(256 * 1024 * 1024)
    public static int packetSizeLimit;

    @Config.Comment("Spigot-style extended chunk format to remove the 2MB chunk size limit")
    @Config.DefaultBoolean(true)
    public static boolean remove2MBChunkLimit;

    @Config.Comment("Change incoming packet processing from a fixed 1001 packet limit to a time limit allowing for potentially more packets to be processed")
    @Config.DefaultBoolean(true)
    public static boolean changeReceivedPacketCountLimitToTimeLimit;

    @Config.Comment("Max time spent processing received packets in nanoseconds (1ms = 1_000_000ns)")
    @Config.RangeInt(min = 1_000, max = 50_000_000)
    @Config.DefaultInt(5_000_000)
    public static int receivedPacketTimeLimit;

    @Config.Comment("Disable the creative search tab since it can be very laggy in large modpacks")
    @Config.DefaultBoolean(true)
    public static boolean removeCreativeSearchTab;

    @Config.Comment("Stop \"You can only sleep at night\" message filling the chat")
    @Config.DefaultBoolean(true)
    public static boolean squashBedErrorMessage;

    @Config.Comment("Limits the amount of times the ItemPickupEvent triggers per tick since it can lead to a lot of lag")
    @Config.DefaultBoolean(true)
    public static boolean throttleItemPickupEvent;

    @Config.Comment("Adds the thrower tag to all dropped EntityItems")
    @Config.DefaultBoolean(true)
    public static boolean addThrowerTagToDroppedItems;

    @Config.Comment("Triggers all conflicting key bindings on key press instead of a random one")
    @Config.DefaultBoolean(true)
    public static boolean triggerAllConflictingKeybindings;

    @Config.Comment("Validate vanilla packet encodings before sending in addition to on reception")
    @Config.DefaultBoolean(true)
    public static boolean validatePacketEncodingBeforeSending;

    @Config.Comment("Should the extended packet validation error cause a crash (true) or just print out an error to the log (false)")
    @Config.DefaultBoolean(false)
    public static boolean validatePacketEncodingBeforeSendingShouldCrash;

    @Config.Comment("Checks saved TileEntity coordinates earlier to provide a more descriptive error message")
    @Config.DefaultBoolean(true)
    public static boolean earlyChunkTileCoordinateCheck;

    @Config.Comment("Fix the temperature can go below absolute zero at very high place")
    @Config.DefaultBoolean(true)
    public static boolean fixNegativeKelvin;

    @Config.Comment("Destroy and log TileEntities failing the safe coordinate instead of crashing the game (can cause loss of data)")
    @Config.DefaultBoolean(false)
    public static boolean earlyChunkTileCoordinateCheckDestructive;

    @Config.Comment("Fix forge command handler not checking for a / and also not running commands with any case")
    @Config.DefaultBoolean(true)
    public static boolean fixSlashCommands;

    @Config.Comment("Fix the command handler not allowing you to run commands typed in any case")
    @Config.DefaultBoolean(true)
    public static boolean fixCaseCommands;

    // A stack overflow with water updates happens somewhere above 300 updates with default Java settings
    @Config.Comment("Limit the number of recursive cascading block updates during world generation to prevent stack overflow crashes, set to -1 to disable the limit.")
    @Config.RangeInt(min = -1)
    @Config.DefaultInt(256)
    public static int limitRecursiveBlockUpdateDepth;

    @Config.Comment("Prevent recursive immediate block updates during WorldGenLiquids spring generation")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixWorldGenLiquidsRecursion;

    @Config.Comment("Fix the buttons not being centered in the GuiConfirmOpenLink")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixButtonsGuiConfirmOpenLink;

    @Config.Comment("Fix an array out of bounds caused by the GameSettings getKeyDisplayString method")
    @Config.DefaultBoolean(true)
    public static boolean fixGameSettingsArrayOutOfBounds;

    @Config.Comment("Fix the vanilla method to open chat links not working for every OS")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixChatOpenLink;

    @Config.Comment("Fix nametags of spiders, endermen and ender dragons being rendered too dark")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixNametagBrightness;

    @Config.Comment("Fix spiders, endermen and ender dragons being rendered too red when hit")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixHitEffectBrightness;

    @Config.Comment("Fix server-side check of block placement distance by players being not identical client-side checks")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixWrongBlockPlacementDistanceCheck;

    @Config.Comment("Validate player positions when players move and when their data is loaded")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean validatePlayerPosition;

    @Config.Comment("Fix ghost blocks when breaking blocks instantly")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixInstantMineGhostBlocks;

    @Config.Comment({ "Override the server-side 'moved too quickly' speed check threshold.",
            "Vanilla value is 100.0 (squared distance per tick, i.e. 10 blocks/tick in a single axis).",
            "Increase this if fast-movement items like GraviChestplate + ThaumicBoots trigger the check.",
            "A value of 200.0 accommodates ~14 blocks/tick and covers known modded items.",
            "Set to a very large number (e.g. 1.7976931348623157E308) to effectively disable the check.",
            "Values below 100.0 are ignored and the vanilla default is used instead." })
    @Config.DefaultDouble(100.0)
    @Config.RequiresMcRestart
    public static double movedTooQuicklyThreshold;

    @Config.Comment("Fix inventory sync lag: prevents client to check recipes on empty slots. Particularly fixes lag when trying to eat food when full.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixInventorySyncLag;

    @Config.Comment("Prevent the client from crashing due to invalid entity attributes range (MC-150405)")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixEntityAttributesRange;

    @Config.Comment("Fixes items bouncing on stairs and other blocks with odd hitboxes")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixEntityBouncing;

    @Config.Comment("Fix Glass Bottles filling with Water from some other Fluid blocks")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixGlassBottleWaterFilling;

    @Config.Comment("Validate writable books with the same limits as the book screen")
    @Config.DefaultBoolean(true)
    public static boolean validateWritableBooks;

    @Config.Comment("Fix the player arm swinging when right clicking a fence")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixFenceRightClick;

    @Config.Comment("Fix arrow forgetting its owner upon owner reloading (MC-59626) to allow enchantments and HEE charms to work")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixArrowOwner;

    @Config.Comment("Use correct egg particles instead of snowball ones (MC-7807)")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixEggParticles;

    @Config.Comment("Fixes entity having buggy gravity")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixEntityGravity;

    @Config.Comment("Render the house character (\u2302 - Unicode index 2302) in the Minecraft font.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixHouseCharRendering;

    @Config.Comment("""
            [Game Breaking Config] Prevents block and entity updates from loading unloaded chunks.
            This is very likely to break some behaviors in game in favor of better TPS stability.
            This is intended for server owners facing TPS issues. If you play singleplayer just be
            sure all your infrastructure is properly chunk loaded. If you are still facing TPS issues
            make a CPU profile and we'll try to patch the mod causing it.
            DO NOT report any bugs if you have this enabled.
            Disable the setting and see if the bug still happens before reporting anything""")
    @Config.DefaultBoolean(false)
    @Config.RequiresMcRestart
    public static boolean preventChunkLoadingFromBlockUpdates;

    @Config.Comment("Remove invalid Entities in chunks.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean removeInvalidChunkEntites;

    @Config.Comment("Fixes pistons with metadata over 5 from crashing worlds when powered.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixInvalidPistonCrashes;

    @Config.Comment("Fix instant item texture switch when switching an item in hand with different NBT")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixInstantHandItemTextureSwitch;

    @Config.Comment("Updates the difficulty on every connected client when the difficulty of the server changes via /difficulty or the difficulty button.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean updateClientDifficultyOnServer;

    @Config.Comment("Fix slimes resetting their health to maximum when being loaded from NBT (world reload, dimension change, etc.)")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean maintainSlimeHealth;

    @Config.Comment("Prevent moving mouse cursor to the center when pressing Esc in GUIs")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean preventMouseCenteringOnEscInGUIs;

    @Config.Comment("Fix printed errors about json files when running a server for the first time")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixFileNotFoundExceptionsServerFirstBoot;

    @Config.Comment("Clear stale clicks made on the loading screen and prevent them from firing in the main menu")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean clearStaleLoadingScreenInput;

    @Config.Comment("Fix breaking electric and other special armor when Thorns enchantment is applied")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixBreakingSpecialArmorWithThornsEnchantment;

    @Config.Comment("Fix breaking electric and other special armor helmet when a block falls on your head")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixBreakingSpecialArmorHelmetOnBlockFall;

    @Config.Comment("Fix Minecraft creating new world in folders that already exists")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixSaveFileWrittenToExistingDirectory;

    @Config.Comment("Fix a crash in the Superflat world customization screen when a layer's block has no registered ItemBlock")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixFlatWorldLayerMissingItemBlockCrash;

    @Config.Comment("Fix a crash caused when a mod tries to send a chat message to a FakePlayer")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixFakePlayerChatCrash;

    @Config.Comment("Fix resetRainAndThunder (called when sleeping) setting rain and thunder timers to 0, which can cause immediate rain on world load if saved at that moment")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixResetRainAndThunder;

    @Config.Comment("Update WorldClient.skylightSubtracted each tick so night and weather properly darken entity shadows, water overlay, and vignette")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixClientSkylightSubtracted;

    @Config.Comment("Send raw thunder strength on player join/dimension change to avoid double-weighting and sync client WorldInfo.isThundering()")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixThunderSync;

    @Config.Comment("Make a deep copy when sending objects from the data watcher to the client in SinglePlayer")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean deepCopyDataWatcherInSP;

    @Config.Comment("Fix the enchant glint being applied multiple times for items with multiple render passes")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixMultipleEnchantGlint;

    @Config.Comment("Prevents the entity rendered in the player inventory GUI and the horse GUI from overflowing their boxes.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean clipPlayerRenderInGuis;

    @Config.Comment("Sets a minimum of 0 for Looting. Negative values still exist, but are treated as 0 for most purposes. Fixes crashes when killing mobs with negative looting, if you somehow manage to achieve it.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean minLootingIsZero;

    @Config.Comment("Prevent Zombies & Skeletons from flickering with fire when exposed to the sun while immune to fire (in particular, Wither Skeletons)")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean preventFireImmuneUndeadFlicker;

    @Config.Comment("Fix Villagers only updating out-of-stock state after reopening GUI")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixVillagerTradingDesync;

    @Config.Comment("Fix death messages containing English-localized entity names even on non-English clients.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean entityNameLocalization;

    @Config.Comment("Makes Wither Skeletons not appear as just \"Skeleton\" in death messages and WAILA.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean witherSkeletonSpecialName;

    @Config.Comment("Raise FPS limit in the FML missing items screen (or any other FML StartupQuery).")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean raiseMissingItemsFPS;

    @Config.Comment("Fix block hit delay after game mode changed from creative to survival.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixBlockHitDelay;

    @Config.Comment("Make the Furnace save the max burn time of the current fuel to NBT, so WAILA can determine the percent fuel remaining.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean furnaceSaveItemBurnTimeToNBT;

    @Config.Comment("Draw the full hotbar selection frame, which vanilla cuts 2 pixels short. Also applies to Witchery's vampire power bar.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixHotbarSelectionHeight;

    @Config.Comment("Show the food bar when riding entities that have no health bar, such as boats and minecarts")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixMountedFoodBar;

    @Config.Comment("Split mob drops larger than the item's max stack size into multiple valid sized stacks")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean splitOversizeMobDrops;
    /* ====== Minecraft fixes end ===== */

    // bukkit fixes

    @Config.Comment("Fix crash on Bukkit with BetterQuesting")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixBukkitBetterQuestingCrash;

    // affecting multiple mods

    @Config.Comment("Remove old/stale/outdated update checks.")
    @Config.DefaultBoolean(true)
    public static boolean removeUpdateChecks;

    @Config.Comment("Fix broken modlist entries due to wrong mcmod.info files")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixModlistEntries;

    // BetterHUD

    @Config.Comment("Maximum hp for BetterHUD to render as hearts")
    @Config.RangeInt(min = 1, max = 100000)
    @Config.DefaultInt(5000)
    public static int betterHUDHPRenderLimit;

    @Config.Comment("Fix BetterHUD armor bar rendering breaking with skulls")
    @Config.DefaultBoolean(true)
    public static boolean fixBetterHUDArmorDisplay;

    @Config.Comment("Fix BetterHUD freezing the game when trying to render high amounts of hp")
    @Config.DefaultBoolean(true)
    public static boolean fixBetterHUDHPDisplay;

    // Bibliocraft

    @Config.Comment("Fix Bibliocraft packet exploits")
    @Config.DefaultBoolean(true)
    public static boolean fixBibliocraftPackets;

    @Config.Comment("Fix Bibliocraft armor stands breaking their other half without checking if the other half is an Armor Stand.")
    @Config.DefaultBoolean(true)
    public static boolean fixBibliocraftArmorStandBreak;

    @Config.Comment("""
            Mark Bibliocraft inventories (armor stands, shelves, tables, bookcases, racks, ...) to save when their contents are changed without going through their GUI
            (e.g. right-clicking an item onto them, hoppers or shift-right-clicking), preventing the items from rolling back on save (and potentially duplicating / voiding).""")
    @Config.DefaultBoolean(true)
    public static boolean bibliocraftInventoriesMarkDirty;

    @Config.Comment("Fix Bibliocraft path sanitization")
    @Config.DefaultBoolean(true)
    public static boolean fixBibliocraftPathSanitization;

    @Config.Comment("Don't pause the game when using the Bibliocraft clipboard GUI")
    @Config.DefaultBoolean(true)
    public static boolean noPauseGuiClipboard;

    @Config.Comment("Fix Bibliocraft PaintingUtil getting it's own jar path")
    @Config.DefaultBoolean(true)
    public static boolean fixBibliocraftPaintingUtilPath;

    @Config.Comment("Prevent Bibliocraft from crashing the game when it encounters an item with invalid metadata.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean bibliocraftNoCrashOnInvalidMeta;

    // Bibliowoods Forestry

    @Config.Comment("Fix Bibliowoods Forestry recipes")
    @Config.DefaultBoolean(true)
    public static boolean fixBibliowoodsForestryRecipes;

    @Config.Comment("Prevent Bibliowoods from crashing the game when it encounters an item with invalid metadata.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean bibliowoodsNoCrashOnInvalidMeta;

    // Biomes O' Plenty

    @Config.Comment("Make Biomes O' Plenty emerald generation respect its OreGeneration config")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixBOPEmeraldGeneration;

    @Config.Comment("Removes duplicate Fermenter and Squeezer recipes and flower registration")
    @Config.DefaultBoolean(true)
    public static boolean deduplicateForestryCompatInBOP;

    @Config.Comment("BiomesOPlenty Java 12 compatibility patches.")
    @Config.DefaultBoolean(true)
    public static boolean java12BopCompat;

    @Config.Comment("Remove the BOP warning on first world generation (ignored when dreamcraft is present)")
    @Config.DefaultBoolean(false)
    public static boolean removeBOPWarning;

    @Config.Comment("Fixes cascading worldgen caused by Biomes O' Plenty Kelp.")
    @Config.DefaultBoolean(true)
    public static boolean fixBOPCascadingKelp;

    @Config.Comment("Fix EndlessIds incompatibility with BoP")
    @Config.DefaultBoolean(true)
    public static boolean fixBoPEid;

    @Config.Comment("Fix BOP sapling icon showing the wrong type when the growth stage bit is set in meta")
    @Config.DefaultBoolean(true)
    public static boolean fixBOPSaplingIcon;

    // Candycraft

    @Config.Comment("Fix NPE when interacting with sugar block")
    @Config.DefaultBoolean(true)
    public static boolean fixCandycraftBlockSugarNPE;

    // Cofh

    @Config.Comment("Fix NPE in COFH's oredict")
    @Config.DefaultBoolean(true)
    public static boolean fixCofhOreDictNPE;

    @Config.Comment("Fix race condition in COFH's oredict")
    @Config.DefaultBoolean(true)
    public static boolean fixCofhOreDictCME;

    @Config.Comment("Fix logic of /cofh tpx")
    @Config.DefaultBoolean(true)
    public static boolean fixCofhTpxCommand;

    @Config.Comment("Fix NBTTagSmartByteArray sending null to NBTTagByteArray causing NPE when saving chunks")
    @Config.DefaultBoolean(true)
    public static boolean fixCofhNullByteArray;

    @Config.Comment("Improve handling of COFH's friends list")
    @Config.DefaultBoolean(true)
    public static boolean fixCofhFriendsList;

    // Extra TiC

    @Config.Comment("Disable ExtraTic's Integration with Metallurgy 3 Precious Materials Module: (Brass, Silver, Electrum & Platinum)")
    @Config.DefaultBoolean(false)
    public static boolean fixExtraTiCTEConflict;

    // Extra Utilities

    @Config.Comment("Fix Extra Utilities drums eating IC2 cells and Forestry capsules")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesDrumEatingCells;

    @Config.Comment("Fix Extra Utilities drums caching tinted fluid colors per shared icon")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesDrumFluidColor;

    @Config.Comment("Fix Extra Utilities Lapis Caelestis microblocks rendering")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesGreenscreenMicroblocks;

    @Config.Comment("Fixes rendering issues with transparent items from Extra Utilities")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesItemRendering;

    @Config.Comment("Fix dupe bug with Division Sigil removing enchantment")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesUnEnchanting;

    @Config.Comment("Fix Extra Utilities spikes losing NBT tags (other than enchantments) when being placed on the ground")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesPreserveSpikeNBT;

    @Config.Comment("Remove rain from the Last Millenium (Extra Utilities)")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesLastMilleniumRain;

    @Config.Comment("Remove creatures from the Last Millenium (Extra Utilities)")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesLastMilleniumCreatures;

    @Config.Comment("Prevent fluid retrieval node from voiding (Extra Utilities)")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesFluidRetrievalNode;

    @Config.Comment("Fix Filing Cabinet rendering of enchanted items")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesFilingCabinetEnchantedRendering;

    @Config.Comment("Caps hotkey'd stacks to their maximum stack size in filing cabinets")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesFilingCabinetDupe;

    @Config.Comment("Fixes shift clicking items from filing cabinets voiding what was left down to a stack")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesFilingCabinetShiftClick;

    @Config.Comment("Prevent hotkeying other items onto item filters while they are open")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesFilterDupe;

    @Config.Comment("Fixes Ender Quarry get stuck at a mostly random location under certain conditions")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesEnderQuarryFreeze;

    @Config.Comment("Fixes the healing axe not healing mobs when attacking them")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesHealingAxeHeal;

    @Config.Comment("Fixes the healing axe to be unbreakable during damage checks that aren't breaking blocks or attacking.")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesHealingAxeUnbreakable;

    @Config.Comment("Fixes the erosion shovel to be unbreakable during damage checks that aren't breaking blocks or attacking.")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesErosionShovelUnbreakable;

    @Config.Comment("Fix Extra Utilities chests not updating comparator redstone signals when their inventories change")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesChestComparatorUpdate;

    @Config.Comment("Make Etheric Sword truly unbreakable")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesEthericSwordUnbreakable;

    @Config.Comment("Prevent Extra Utilities Ender Collector from inserting into auto-dropping Blocks that create a crash-loop")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesEnderCollectorCrash;

    @Config.Comment("Fix Division Sigil not activating with enchantment tables and beacons from other mods")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesDivisionSigilActivation;

    @Config.Comment("Read Extra Utilities network data with the same limits as vanilla")
    @Config.DefaultBoolean(true)
    public static boolean fixExtraUtilitiesNetworkLimits;

    // Galacticraft

    @Config.Comment("Fix time commands with Galacticraft")
    @Config.DefaultBoolean(true)
    public static boolean fixTimeCommandWithGC;

    // Gliby's Voice Chat

    @Config.Comment("Fix Gliby's voice chat not shutting down its thread cleanly")
    @Config.DefaultBoolean(true)
    public static boolean fixGlibysVoiceChatThreadStop;

    // Hunger Overhaul

    @Config.Comment("Fix Hunger Overhaul low stat effects")
    @Config.DefaultBoolean(true)
    public static boolean fixHungerOverhaul;

    @Config.Comment("Fix some items restore 0 hunger")
    @Config.DefaultBoolean(true)
    public static boolean fixHungerOverhaulRestore0Hunger;

    // Immersive Engineering

    @Config.Comment("Immersive Engineering Java 12 compatibility patch")
    @Config.DefaultBoolean(true)
    public static boolean java12ImmersiveEngineeringCompat;

    // Industrialcraft

    @Config.Comment("Fix lag caused by IC2 armor tick")
    @Config.DefaultBoolean(true)
    public static boolean fixIc2ArmorLag;

    @Config.Comment("Fix IC2's direct inventory access")
    @Config.DefaultBoolean(true)
    public static boolean fixIc2DirectInventoryAccess;

    @Config.Comment("Fix IC2's armor hover mode")
    @Config.DefaultBoolean(true)
    public static boolean fixIc2HoverMode;

    @Config.Comment("Prevent IC2's nightvision from blinding you")
    @Config.DefaultBoolean(true)
    public static boolean fixIc2Nightvision;

    @Config.Comment("Fix IC2's reactor dupe")
    @Config.DefaultBoolean(true)
    public static boolean fixIc2ReactorDupe;

    @Config.Comment("Fix IC2 not loading translations from resource packs")
    @Config.DefaultBoolean(true)
    public static boolean fixIc2ResourcePackTranslation;

    @Config.Comment("Fixes various unchecked IC2 getBlock() methods")
    @Config.DefaultBoolean(true)
    public static boolean fixIc2UnprotectedGetBlock;

    @Config.Comment("Optimize inventory access to IC2 nuclear reactor")
    @Config.DefaultBoolean(true)
    public static boolean optimizeIc2ReactorInventoryAccess;

    @Config.Comment("Fix IC2 Crops trampling any types of farmland to dirt when sprinting")
    @Config.DefaultBoolean(true)
    public static boolean fixIc2CropTrampling;

    @Config.Comment("Fix IC2 Keybinds activating in GUIs")
    @Config.DefaultBoolean(true)
    public static boolean fixIc2KeybindsInGuis;

    @Config.Comment("Fix IC2 keybinds using hardware key state instead of KeyBinding state, preventing other mods from suppressing keys")
    @Config.DefaultBoolean(true)
    public static boolean fixIc2KeybindsIgnoreKeyState;

    @Config.Comment("Fix IC2 filled tin cans not running logic on both client and server")
    @Config.DefaultBoolean(true)
    public static boolean fixIc2TinCan;

    @Config.Comment("Fix IC2 rubber saplings consuming bone meal twice and allowing the stack size to underflow")
    @Config.DefaultBoolean(true)
    public static boolean fixIc2RubberSaplingBonemeal;

    @Config.Comment("Fix EndlessIds incompatibility with IC2")
    @Config.DefaultBoolean(true)
    public static boolean fixIc2Eid;

    // Journey Map

    @Config.Comment("Prevents journeymap from using illegal character in file paths")
    @Config.DefaultBoolean(true)
    public static boolean fixJourneymapFilePath;

    @Config.Comment("Fix jumpy scrolling in the waypoint manager screen")
    @Config.DefaultBoolean(true)
    public static boolean fixJourneymapJumpyScrolling;

    @Config.Comment("Prevent unbound keybinds from triggering when pressing certain keys")
    @Config.DefaultBoolean(true)
    public static boolean fixJourneymapKeybinds;

    // The Lord of the Rings Mod

    @Config.Comment("Lotr Java 12 compatibility patch")
    @Config.DefaultBoolean(true)
    public static boolean java12LotrCompat;

    @Config.Comment("Set lotr updateLangFiles to false by default, as it is incompatible with the Gradle cache (breaking dev environments) and very rarely needed")
    @Config.DefaultBoolean(true)
    public static boolean lotrLanguageHelperDefault;

    // Minechem

    @Config.Comment("Minechem Java 12 compatibility patch")
    @Config.DefaultBoolean(true)
    public static boolean java12MineChemCompat;

    // Minefactory Reloaded

    @Config.Comment("Prevents Sacred Rubber Tree Generation")
    @Config.DefaultBoolean(false)
    public static boolean disableMassiveSacredTreeGeneration;

    // Morpheus

    @Config.Comment("Fix not properly waking players if not everyone is sleeping")
    @Config.DefaultBoolean(true)
    public static boolean fixMorpheusWaking;

    // Optifine

    @Config.Comment("Forces the chunk loading option from optifine to default since other values can crash the game")
    @Config.DefaultBoolean(true)
    public static boolean fixOptifineChunkLoadingCrash;

    // Pam's Harvest the Nether

    @Config.Comment("Fix Axis aligned Bounding Box of Ignis Fruit")
    @Config.DefaultBoolean(true)
    public static boolean fixIgnisFruitAABB;

    @Config.Comment("If fancy graphics are enabled, Nether Leaves render sides with other Nether Leaves adjacent too")
    @Config.DefaultBoolean(true)
    public static boolean fixNetherLeavesFaceRendering;

    @Config.Comment("Fix ItemNetherSeed.getPlant method to return an actual Block instead of null")
    @Config.DefaultBoolean(true)
    public static boolean fixNetherSeedPlantBlockNull;

    // PortalGun

    @Config.Comment("Fix outdated URLs used in the PortalGun mod to download the sound pack")
    @Config.DefaultBoolean(true)
    public static boolean fixPortalGunURLs;

    // Thaumcraft

    @Config.Comment("Fix Thaumcraft Aspects being sorted by tag instead of by name")
    @Config.DefaultBoolean(true)
    public static boolean fixThaumcraftAspectSorting;

    @Config.Comment("Fix golem's marker loading failure when dimensionId larger than MAX_BYTE")
    @Config.DefaultBoolean(true)
    public static boolean fixThaumcraftGolemMarkerLoading;

    @Config.Comment("Implement a proper hashing method for WorldCoordinates")
    @Config.DefaultBoolean(true)
    public static boolean fixThaumcraftWorldCoordinatesHashingMethod;

    @Config.Comment("Fix Thaumcraft leaves frequent ticking")
    @Config.DefaultBoolean(true)
    public static boolean fixThaumcraftLeavesLag;

    @Config.Comment("Fix Thaumcraft wand pedestal vis duplication")
    @Config.DefaultBoolean(true)
    public static boolean fixWandPedestalVisDuplication;

    @Config.Comment("Fix handling of null stacks in ItemWispEssence")
    @Config.DefaultBoolean(true)
    public static boolean fixNullHandlingItemWispEssence;

    @Config.Comment("Fix check for EE3 item in Thaumcraft to prevent issues on modern Java.")
    @Config.DefaultBoolean(true)
    public static boolean fixThaumcraftEE3Check;

    // Thermal Dynamics

    @Config.Comment("Prevent crash with Thermal Dynamics from Negative Array Exceptions from item duct transfers")
    @Config.DefaultBoolean(true)
    public static boolean preventThermalDynamicsNASE;

    @Config.Comment("Prevent ClassCastException on forming invalid Thermal Dynamic fluid grid")
    @Config.DefaultBoolean(true)
    public static boolean preventFluidGridCrash;

    // Travellers' Gear

    @Config.Comment({ "Return items placed in Traveller's Gear slots after the mod is removed when players log in.",
            "Sends messages to the log that start with \"[Hodgepodge]: [TG Recovery]\".",
            "Removes players from the TG items file after returning items. Deletes it if it's empty.",
            "Automatically disables itself on servers after deleting the TG items file.",
            "Clients leave it on to allow for joining multiple SP worlds with TG items." })
    @Config.DefaultBoolean(true)
    public static boolean returnTravellersGearItems;

    // VoxelMap

    @Config.Comment("Fix some NullPointerExceptions")
    @Config.DefaultBoolean(true)
    public static boolean fixVoxelMapChunkNPE;

    @Config.Comment("Fix Y coordinate being off by one")
    @Config.DefaultBoolean(true)
    public static boolean fixVoxelMapYCoord;

    // Witchery

    @Config.Comment("Disable Witchery potion extender for Java 12 compat")
    @Config.DefaultBoolean(true)
    public static boolean disableWitcheryPotionExtender;

    @Config.Comment("Fixes Witchery player skins reflections with inhabited mirrors")
    @Config.DefaultBoolean(true)
    public static boolean fixWitcheryReflections;

    @Config.Comment("Enhanced Witchery Thunder Detection for rituals and Witch Hunters")
    @Config.DefaultBoolean(true)
    public static boolean fixWitcheryThunderDetection;

    @Config.Comment("Fixes some potential errors in Witchery Rendering")
    @Config.DefaultBoolean(true)
    public static boolean fixWitcheryRendering;

    @Config.Comment({ "Prevent the Witchery Demon's trading menu from opening when shift-clicking.",
            "This allows for some item interactions that are otherwise impossible,",
            "such as capturing the Demon in an EnderIO Soul Vial." })
    @Config.DefaultBoolean(true)
    public static boolean fixWitcheryDemonShiftClick;

    @Config.Comment("Fix EndlessIds incompatibility with Witchery")
    @Config.DefaultBoolean(true)
    public static boolean fixWitcheryEid;

    // Xaero's Minimap
    @Config.Comment("Fixes the player entity dot rendering when arrow is chosen")
    @Config.DefaultBoolean(true)
    public static boolean fixXaerosMinimapEntityDot;

    // Xaero's World Map

    @Config.Comment("Fix scrolling in the world map screen")
    @Config.DefaultBoolean(true)
    public static boolean fixXaerosWorldMapScroll;

    // ZTones

    @Config.Comment("Fix ZTones packet exploits")
    @Config.DefaultBoolean(true)
    public static boolean fixZTonesPackets;

}
