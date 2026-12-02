package com.mitchej123.hodgepodge.config;

import com.gtnewhorizon.gtnhlib.config.Config;

@Config(modid = "hodgepodge", category = "tweaks")
@Config.RequiresMcRestart
public class TweaksConfig {

    // Minecraft

    @Config.Comment("Sign input counts visible characters only, ignoring color format codes like &RRGGBB")
    @Config.DefaultBoolean(true)
    public static boolean signInputIgnoresFormatCodes;

    @Config.Comment("Adds a button in the sounds menu to reload the sound system without needing to press F3 + S")
    @Config.DefaultBoolean(true)
    public static boolean reloadSoundsButton;

    @Config.Comment("Adds a button in the sounds menu for Hodgepodge's sound enhancements")
    @Config.DefaultBoolean(true)
    public static boolean soundEnhancementsButton;

    @Config.Comment("Adds system info to the F3 overlay (Java version and vendor; GPU name; OpenGL version; CPU cores; OS name, version and architecture)")
    @Config.DefaultBoolean(true)
    public static boolean addSystemInfo;

    @Config.Comment("Adds the 'get' subcommand to /time to query the current time")
    @Config.DefaultBoolean(false)
    public static boolean addTimeGet;

    @Config.Comment("Add a debug message in the chat when toggling vanilla debug options")
    @Config.DefaultBoolean(true)
    public static boolean addToggleDebugMessage;

    @Config.Comment("Max hold time for F3+C to copy player location instead of causing a crash. Set to 0 to disable this.")
    @Config.RangeInt(min = 0, max = 1000)
    @Config.DefaultInt(500)
    public static int maxHoldF3CForCopy;

    @Config.Comment("Uses arabic numbers for enchantment levels and potion amplifier levels instead of roman numbers")
    @Config.DefaultBoolean(false)
    public static boolean arabicNumbersForEnchantsPotions;

    @Config.Comment("Show \"cannot sleep\" messages above hotbar")
    @Config.DefaultBoolean(true)
    public static boolean bedMessageAboveHotbar;

    @Config.Comment("Clicking on a bed while in a valid dimension will always set the player spawn")
    @Config.DefaultBoolean(true)
    public static boolean bedAlwaysSetsSpawn;

    @Config.Comment("Moves the sprint keybind to the movement category")
    @Config.DefaultBoolean(true)
    public static boolean changeSprintCategory;

    @Config.Comment("Amount of chat lines kept (Vanilla: 100)")
    @Config.RangeInt(min = 100, max = 32767)
    @Config.DefaultInt(8191)
    public static int chatLength;

    @Config.Comment("Compacts identical consecutive chat messages together")
    @Config.DefaultBoolean(true)
    public static boolean compactChat;

    @Config.Comment("Override the vanilla delay between in-game music tracks using musicDelayMinSeconds/musicDelayMaxSeconds.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean configurableMusicDelay;

    @Config.Comment("Minimum delay between in-game music tracks, in seconds. 1.7.10 GAME: 600. Modern GAME: 5. Only applies to long-form music types (game/creative/nether/end), not menu/credits.")
    @Config.RangeInt(min = 0, max = 3600)
    @Config.DefaultInt(5)
    public static int musicDelayMinSeconds;

    @Config.Comment("Maximum delay between in-game music tracks, in seconds. 1.7.10 GAME: 1200. Modern GAME: 300. Clamped to >= musicDelayMinSeconds at use time.")
    @Config.RangeInt(min = 0, max = 3600)
    @Config.DefaultInt(300)
    public static int musicDelayMaxSeconds;

    @Config.Comment("Specify default LAN port to open an integrated server on. Set to 0 to always open the server on an automatically allocated port.")
    @Config.RangeInt(min = 0, max = 65535)
    @Config.DefaultInt(25565)
    public static int defaultLanPort;

    @Config.Comment("Disable Minecraft Realms button on main menu")
    @Config.DefaultBoolean(true)
    public static boolean disableRealmsButton;

    @Config.Comment("Translate Forge's Mod Options button in the pause menu")
    @Config.DefaultBoolean(true)
    public static boolean localizeForgeModOptionsButton;

    @Config.Comment("Stop inverting colors of crosshair")
    @Config.DefaultBoolean(false)
    public static boolean dontInvertCrosshairColor;

    @Config.Comment("Drop picked loot on entity despawn")
    @Config.DefaultBoolean(true)
    public static boolean dropPickedLootOnDespawn;

    @Config.Comment("Open an integrated server on a static port.")
    @Config.DefaultBoolean(true)
    public static boolean enableDefaultLanPort;

    @Config.Comment("Use CTRL (CMD on MacOS) to COPY / PASTE / SELECT ALL / CUT in text fields (Chat, NEI, Server IP etc.), fixes these shortcuts not working with some keyboard layouts")
    @Config.DefaultBoolean(true)
    public static boolean enableTextFieldCtrlShortcuts;

    @Config.Comment("Shows renderer's impact on FPS in vanilla lagometer")
    @Config.DefaultBoolean(true)
    public static boolean enableTileRendererProfiler;

    @Config.Comment("Remove the blueish sky tint from night vision")
    @Config.DefaultBoolean(false)
    public static boolean enhanceNightVision;

    @Config.Comment("Replaces night vision expiry effect with a fade-out effect")
    @Config.DefaultBoolean(true)
    public static boolean fadeNightVision;

    @Config.Comment("Night vision fade-out duration (in ticks)")
    @Config.DefaultInt(50)
    public static int fadeNightVisionDuration;

    @Config.Comment("Allows blocks to be placed at a faster rate (toggleable via keybind)")
    @Config.DefaultBoolean(false)
    public static boolean fastBlockPlacing;

    @Config.Comment("Add a accurate hitbox to the redstone wire")
    @Config.DefaultBoolean(true)
    public static boolean improvedRedstoneWireHitbox;

    @Config.Comment("Give blocks like stairs, fences, walls and anvils shaped selection outlines and hit areas.")
    @Config.DefaultBoolean(true)
    public static boolean shapedBlockOutlines;

    @Config.Comment("Allow players on your server to use fast block placement")
    @Config.DefaultBoolean(true)
    public static boolean fastBlockPlacingServerSide;

    @Config.Comment("Prevents the inventory from shifting when the player has active potion effects")
    @Config.DefaultBoolean(true)
    public static boolean fixPotionRenderOffset;

    @Config.Comment("Show potion effect icons in inventory screens")
    @Config.DefaultBoolean(true)
    public static boolean showInventoryEffectIcons;

    @Config.Comment("Uses a new player inventory texture and moves the 2x2 crafting grid, its output slot and the crafting title 2 pixels right and 4 pixels up.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean moveInventoryCraftingGrid;

    @Config.Comment("Stops rendering the crosshair when you are playing in third person")
    @Config.DefaultBoolean(true)
    public static boolean hideCrosshairInThirdPerson;

    @Config.Comment("Stops rendering the crosshair when a GUI screen (e.g. an inventory) is open")
    @Config.DefaultBoolean(true)
    public static boolean hideCrosshairInGui;

    @Config.Comment("Increase particle limit")
    @Config.DefaultBoolean(true)
    public static boolean increaseParticleLimit;

    @Config.Comment("Makes the chat history longer instead of 100 lines")
    @Config.DefaultBoolean(true)
    public static boolean longerChat;

    @Config.Comment("Allows you to send longer chat messages, up to 256 characters, instead of 100 in vanilla.")
    @Config.DefaultBoolean(true)
    public static boolean longerSentMessages;

    @Config.Comment("Adds pick block functionality to survival mode")
    @Config.DefaultBoolean(true)
    public static boolean modernPickBlock;

    @Config.Comment("Particle limit (Vanilla: 4000)")
    @Config.RangeInt(min = 4000, max = 16000)
    @Config.DefaultInt(8000)
    public static int particleLimit;

    @Config.Comment("Prevent monsters from picking up loot.")
    @Config.DefaultBoolean(true)
    public static boolean preventPickupLoot;

    @Config.Comment("Stop playing a sound when spawning a minecart in the world")
    @Config.DefaultBoolean(true)
    public static boolean removeSpawningMinecartSound;

    @Config.Comment("Doesn't render the black box behind messages when the chat is closed")
    @Config.DefaultBoolean(true)
    public static boolean transparentChat;

    @Config.Comment("Use a custom textured scrollbar")
    @Config.DefaultBoolean(true)
    public static boolean texturedScrollbar;

    @Config.Comment("Draw the anvil enchantment cost text with a normal shadow on a translucent box and add the Inventory label, like modern vanilla")
    @Config.DefaultBoolean(true)
    public static boolean modernAnvilLabels;

    @Config.Comment("Sets the interval for auto saves in ticks (20 ticks = 1 second)")
    @Config.RangeInt(min = 1)
    @Config.DefaultInt(900)
    public static int autoSaveInterval;

    @Config.Comment("Reduces water opacity from 3 to 1, to match modern")
    @Config.DefaultBoolean(false)
    public static boolean useLighterWater;

    @Config.Comment("Entirely remove Endermen's ability to grab blocks. Should also work for any modded entities that extend EntityEnderman and call its onLivingUpdate")
    @Config.DefaultBoolean(false)
    @Config.RequiresMcRestart
    public static boolean endermanBlockGrabDisable;

    @Config.Comment("Entirely remove Endermen's ability to place blocks. Should also work for any modded entities that extend EntityEnderman and call its onLivingUpdate")
    @Config.DefaultBoolean(false)
    @Config.RequiresMcRestart
    public static boolean endermanBlockPlaceDisable;

    @Config.Comment("Enable the blacklist (defined in endermanBlockPlaceBlacklistBlocks) for blocks that Endermen are unable to place held blocks on top of. Ignored if endermanBlockPlaceDisable is true. Should also work for any modded entities that extend EntityEnderman and call its onLivingUpdate")
    @Config.DefaultBoolean(false)
    @Config.RequiresMcRestart
    public static boolean endermanBlockPlaceBlacklist;

    @Config.Comment("Fix the metadata of potions dropped and thrown by witches.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean witchPotionMetadata;

    @Config.Comment("The list of blocks that Endermen are unable to place held blocks on top of. Requires endermanBlockPlaceBlacklist to be true. Ignored if endermanBlockPlaceDisable is true. Add entries in the format modId:blockName(:meta optional), with meta of 32767 to prevent endermen from placing on blocks of any meta value with the same id")
    @Config.RequiresMcRestart
    public static String[] endermanBlockPlaceBlacklistBlocks;

    @Config.Comment("Better ModList")
    @Config.DefaultBoolean(true)
    public static boolean betterModList;

    @Config.Comment("Handle mouse input of scrolling lists (GuiSlot, GuiScrollingList) in mouse events instead of drawScreen, and keep the scroll bar drag anchored to the pressed point")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean fixScrollingLists;

    @Config.Comment({ "Controls the default sorting on the mod list GUI.", "0 - Default sort (load order)",
            "1 - A to Z sort", "2 - Z to A sort" })
    @Config.RangeInt(min = 0, max = 2)
    public static int defaultModSort = 1;

    @Config.Comment("Skips playing empty sounds.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean skipEmptySounds;

    @Config.Comment("Hides the texture errors in the log.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean hideTextureErrors;

    @Config.Comment("Allows players in Creative to eat food.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean allowEatingFoodInCreative;

    @Config.Comment({ "Removes all void fog.", "0 = keep void fog", "1 = disable for DEFAULT worldtype only",
            "2 = disable for all world types" })
    @Config.DefaultInt(1)
    @Config.RangeInt(min = 0, max = 2)
    public static int disableVoidFog = 1;

    @Config.Comment("The max amount of XP levels an anvil recipe can use.")
    @Config.DefaultInt(40)
    public static int anvilMaxLevel = 40;

    @Config.Comment("Disable collisions for all EntityFX particles for performance")
    @Config.DefaultBoolean(false)
    @Config.RequiresMcRestart
    public static boolean disableParticleCollisions;

    @Config.Comment("Removes the color codes from the chat logs")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean cleanChatLogs = true;

    @Config.Comment("Enable extra F1 toggle to hide GUI but keep rendering hand")
    @Config.DefaultBoolean(false)
    @Config.RequiresMcRestart
    public static boolean f1ShowHand;

    @Config.Comment("""
            Merge mob drops before they spawn as entities to prevent lag spikes caused by heavy mob drops at a high looting level.
            0 - RESPECT_MAX_STACK_SIZE - Merge drops up to the vanilla stack size limit, which is at most 64.
            1 - FORCE_MERGE_INTO_ONE - Spawn each item type as a single item entity. This bypasses the vanilla stack size limit.
            WARNING: Item entities with stackSize greater than 127 will be voided when unloaded! This is because stackSize is an int, while Count NBT is a byte. (1 sign bit + 7 bits)
            2 - HYBRID - Use #0 if the total number of items to be spawned is less than the mergeMobDropsModeHybridThreshold. Otherwise, use #1.
            3 - HYBRID_AVARITIA - Similar to HYBRID, but spawn Avaritia matter clusters instead of switching to #1. Falls back to HYBRID when the Avaritia is not installed.""")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean mergeMobDrops;

    public enum MergeMobDropsMode {
        RESPECT_MAX_STACK_SIZE,
        FORCE_MERGE_INTO_ONE,
        HYBRID,
        HYBRID_AVARITIA
    }

    @Config.Comment("The mode used in mergeMobDrops")
    @Config.DefaultEnum("HYBRID_AVARITIA")
    public static MergeMobDropsMode mergeMobDropsMode;

    @Config.Comment("The threshold used by HYBRID and HYBRID_AVARITIA modes in mergeMobDrops.")
    @Config.RangeInt(min = 64 * 16, max = 64 * 256)
    @Config.DefaultInt(64 * 64)
    public static int mergeMobDropsModeHybridThreshold;

    @Config.Comment("Always drop a single xp orb instead of subdividing into multiple, to reduce entity count and lag. Values above 32767 are still split")
    @Config.DefaultBoolean(false)
    @Config.RequiresMcRestart
    public static boolean dropSingleXpOrb;

    // NBT String Pooling

    @Config.Comment("Enable string pooling for NBT TagCompound Keys")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean enableTagCompoundStringPooling;

    @Config.Comment("Enable string pooling for NBT Strings - trades performance for memory")
    @Config.DefaultBoolean(false)
    @Config.RequiresMcRestart
    public static boolean enableNBTStringPooling;

    @Config.Comment("String pooling mode (0 = Java intern, 1 = Guava strong interner, 2 = Guava weak interner)")
    @Config.RangeInt(min = 0, max = 2)
    @Config.DefaultInt(1)
    @Config.RequiresMcRestart
    public static int stringPoolMode;

    // Threaded WorldData Saving
    @Config.Comment("Enable threaded saving for WorldData")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean threadedWorldDataSaving;

    @Config.Comment("Don't sleep on threaded IO")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean dontSleepOnThreadedIO;

    @Config.Comment({ "Save Mineshaft data (Requires threadedWorldDataSaving for changes to take effect)",
            "Might cause small worldgen issues if disabled; equivalent to removing the file on each boot if disabled" })
    @Config.DefaultBoolean(true)
    public static boolean saveMineshaftData;

    // affecting multiple mods

    @Config.Comment("Unbinds keybinds of certain ARR mods to avoid keybinds conflicts")
    @Config.DefaultBoolean(true)
    public static boolean unbindKeybindsByDefault;

    @Config.Comment("Adds non-vanilla blocks/items to the statistics")
    @Config.DefaultBoolean(true)
    public static boolean addModItemStats;

    @Config.Comment("Adds non-vanilla entities to the statistics")
    @Config.DefaultBoolean(true)
    public static boolean addModEntityStats;

    @Config.Comment("No stats will be registered for these enties (e.g. because another mod already adds them)")
    @Config.DefaultStringList({ "Mob", "Monster" })
    public static String[] entityStatsExclusions;

    @Config.Comment("Sort Mob stats lexicographically (Requires addModEntityStats)")
    @Config.DefaultBoolean(true)
    public static boolean sortEntityStats;

    @Config.Comment("Adds a search bar to the mod config GUI")
    @Config.DefaultBoolean(true)
    public static boolean addModConfigSearchBar;

    // Automagy

    @Config.Comment("Implement container for thirsty tank")
    @Config.DefaultBoolean(true)
    public static boolean thirstyTankContainer;

    // Biomes O' Plenty

    @Config.Comment("Allow 5 Fir Sapling planted together ('+' shape) to grow to a big fir tree")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean makeBigFirsPlantable;

    @Config.Comment("Remove the BOP quicksand generation")
    @Config.DefaultBoolean(false)
    @Config.RequiresMcRestart
    public static boolean removeBOPQuicksandGeneration;

    @Config.Comment("Remove the BOP donator effect which blocks the main thread when starting the game")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean removeBOPDonatorEffect;

    @Config.Comment("Add BOP lavenders to the bone meal pool in lavender fields")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean addBOPLavenderToBoneMealPool;

    // Cofh

    @Config.Comment("Improve CoFH's breakBlock method")
    @Config.DefaultBoolean(true)
    public static boolean improveCofhBreakBlock;

    // Extra Utilities

    @Config.Comment("Disables the spawn of zombie aid when zombie is killed by Extra Utilities Spikes, since it can spawn them too far.")
    @Config.DefaultBoolean(true)
    public static boolean disableAidSpawnByXUSpikes;

    // Industrialcraft

    @Config.Comment("Display fluid localized name in IC2 fluid cell tooltip")
    @Config.DefaultBoolean(true)
    public static boolean displayIc2FluidLocalizedName;

    @Config.Comment("Prevent IC2's reactor's coolant slots from being accessed by automations if not a fluid reactor")
    @Config.DefaultBoolean(true)
    public static boolean hideIc2ReactorSlots;

    @Config.Comment("Give IC2 cells containers like GregTech cells do")
    @Config.DefaultBoolean(false)
    public static boolean ic2CellWithContainer;

    @Config.Comment("IC2 seed max stack size")
    @Config.RangeInt(min = 1, max = 64)
    @Config.DefaultInt(64)
    public static int ic2SeedMaxStackSize;

    @Config.Comment("Ender Quarry RF Storage Override (ExU default value: 10000000) (0 to use default value)")
    @Config.RangeInt(min = 0)
    @Config.DefaultInt(0)
    public static int extraUtilitiesEnderQuarryOverride;

    @Config.Comment("Synchronize IC2 reactors to the world tick time, allowing for tick-perfect automation.")
    @Config.DefaultBoolean(false)
    @Config.RequiresMcRestart
    public static boolean synchronizeIC2Reactors;

    @Config.Comment("Allow Dispensers to dispense IC2 ITNT.")
    @Config.DefaultBoolean(true)
    @Config.RequiresMcRestart
    public static boolean ic2DispenserITNT;

    // Minechem

    @Config.Comment("Minechem Atropine High (Delirium) effect ID")
    @Config.RangeInt(min = 1, max = 255)
    @Config.DefaultInt(255)
    public static int atropineHighID;

    // Minefactory Reloaded

    @Config.Comment("Improves MineFactory Reloaded smasher block to support other mods manipulating its drops")
    @Config.DefaultBoolean(true)
    public static boolean improveMfrBlockSmasher;

    @Config.Comment("Improves MineFactory Reloaded breaker block to support other mods manipulating its drops")
    @Config.DefaultBoolean(true)
    public static boolean improveMfrBlockBreaker;

    // Modular Powersuits
    @Config.Comment("Prevents ModularPowerSuits from charging and draining RF energy from other non-MPS items in inventory")
    @Config.DefaultBoolean(false)
    public static boolean preventMPSEnergyTransferRF;
    @Config.Comment("Prevents ModularPowerSuits from charging and draining EU energy from other non-MPS items in inventory")
    @Config.DefaultBoolean(false)
    public static boolean preventMPSEnergyTransferEU;
    @Config.Comment("Prevents ModularPowerSuits from charging and draining ME energy from other non-MPS items in inventory")
    @Config.DefaultBoolean(false)
    public static boolean preventMPSEnergyTransferME;

    // NotEnoughItems

    @Config.Comment("Fix vanilla potion effects rendering above the NEI tooltips in the inventory")
    @Config.DefaultBoolean(true)
    public static boolean fixPotionEffectRender;

    // Optifine

    @Config.Comment("Removes the 'GL error' message that appears when using a shader in Optifine/Shadersmod")
    @Config.DefaultBoolean(true)
    public static boolean removeOptifineGLErrors;

    // ProjectRed

    @Config.Comment("Fix Project Red components popping off on unloaded chunks")
    @Config.DefaultBoolean(true)
    public static boolean fixComponentsPoppingOff;

    @Config.Comment("Fix hotbars being dark when Project Red is installed")
    @Config.DefaultBoolean(true)
    public static boolean fixHudLightingGlitch;

    // Railcraft

    @Config.Comment("Wake up passive & personal anchors on player login")
    @Config.DefaultBoolean(true)
    public static boolean installAnchorAlarm;

    // Thaumcraft

    @Config.Comment("Add CV support to Thaumcraft wand recharge pedestal")
    @Config.DefaultBoolean(true)
    public static boolean addCVSupportToWandPedestal;

    @Config.Comment("Stops rendering potion particles from yourself")
    @Config.DefaultBoolean(true)
    public static boolean hidePotionParticlesFromSelf;

    // VoxelMap

    @Config.Comment("Changes the file extension of VoxelMap's cache files from .zip to .data to stop the TechnicLauncher from deleting them when updating")
    @Config.DefaultBoolean(true)
    public static boolean changeCacheFileExtension;

    // ZTones

    @Config.Comment("Disable Z-Tones scroll swapping, along with its keybind and tooltip")
    @Config.DefaultBoolean(false)
    public static boolean ztonesDisableScrollSwap;

    @Config.Comment("Z-Tones scroll swapping uses a rebindable key instead of Alt/Ctrl and no longer blocks clicks. Only applies if ztonesDisableScrollSwap is false")
    @Config.DefaultBoolean(true)
    public static boolean ztonesCycleKeybind;

    // Chunk generation and population config

    @Config.Comment("Disable terrain generation for new generated chunks (all blocks become air, biomes remain)")
    @Config.DefaultBoolean(false)
    public static boolean disableChunkTerrainGeneration;

    @Config.Comment("Disable world type associated chunk population for new generated chunks (e.g. vanilla structures in Overworld)")
    @Config.DefaultBoolean(false)
    public static boolean disableWorldTypeChunkPopulation;

    @Config.Comment("Disable all extra mod chunk population for new generated chunks (e.g. Natura's clouds)")
    @Config.DefaultBoolean(false)
    public static boolean disableModdedChunkPopulation;

    @Config.Comment("Avoids droping items on container close, and instead places them in the player inventory. (Inspired from EFR)")
    @Config.DefaultBoolean(true)
    public static boolean avoidDroppingItemsWhenClosing;

    @Config.Comment("Simulation distance (needs addSimulationDistance_WIP to be active)")
    @Config.DefaultInt(32)
    public static int simulationDistance;

    @Config.Comment("Add a gamerule to disable hunger")
    @Config.DefaultBoolean(true)
    public static boolean hungerGameRule;

    @Config.Comment("Nether portal coordinate conversion ratio (Vanilla: 8.0). Controls how Overworld and Nether coordinates are scaled when traveling through portals")
    @Config.RangeDouble(min = 0.125, max = 64.0)
    @Config.DefaultDouble(8.0)
    @Config.RequiresMcRestart
    public static double netherPortalRatio;

    @Config.Comment("Remove the notice about numeric ID deprecation that appears when a command uses them")
    @Config.DefaultBoolean(true)
    public static boolean hideDeprecatedIdNotice;

    @Config.Comment("Allow creative tab gui title color via localization key")
    @Config.DefaultBoolean(true)
    public static boolean creativeTabLocalizationOverrides;

    @Config.Comment("Makes the int cache size more readable")
    @Config.DefaultBoolean(true)
    public static boolean moreReadableIntCacheSize;
}
