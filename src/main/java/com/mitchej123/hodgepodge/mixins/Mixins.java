package com.mitchej123.hodgepodge.mixins;

import javax.annotation.Nonnull;

import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;
import com.mitchej123.hodgepodge.config.ASMConfig;
import com.mitchej123.hodgepodge.config.DebugConfig;
import com.mitchej123.hodgepodge.config.FixesConfig;
import com.mitchej123.hodgepodge.config.MemoryConfig;
import com.mitchej123.hodgepodge.config.SoundConfig;
import com.mitchej123.hodgepodge.config.SpeedupsConfig;
import com.mitchej123.hodgepodge.config.TweaksConfig;
import com.mitchej123.hodgepodge.core.shared.EarlyConfig;
import com.mitchej123.hodgepodge.core.shared.HodgepodgeProperties;

public enum Mixins implements IMixins {

    // spotless:off
    // region Vanilla Fixes
    HODGEPODGE_F3_INFO(new MixinBuilder()
            .addClientMixins("debug.MixinIntCache")
            .setApplyIf(() -> TweaksConfig.moreReadableIntCacheSize)
            .setPhase(Phase.EARLY)),
    FIX_DATAWATCHER_SHARING_OBJECTS_IN_SP(new MixinBuilder()
            .addClientMixins("minecraft.packets.MixinDataWatcher_DeepCopyInSP")
            .setApplyIf(() -> FixesConfig.deepCopyDataWatcherInSP)
            .setPhase(Phase.EARLY)),
    ONLY_LOAD_LANGUAGES_ONCE_PER_FILE(new MixinBuilder()
            .addCommonMixins("fml.MixinLanguageRegistry_LoadOncePerFile")
            .setApplyIf(() -> FixesConfig.onlyLoadLanguagesOnce)
            .setPhase(Phase.EARLY)),
    CHANGE_CATEGORY_SPRINT_KEY(new MixinBuilder()
            .addClientMixins("minecraft.client.MixinGameSettings_SprintKey")
            .setApplyIf(() -> TweaksConfig.changeSprintCategory)
            .setPhase(Phase.EARLY)),
    CONFIGURABLE_MUSIC_DELAY(new MixinBuilder("Configurable delay between in-game music tracks")
            .addClientMixins("minecraft.sound.MixinMusicTicker")
            .setApplyIf(() -> TweaksConfig.configurableMusicDelay)
            .setPhase(Phase.EARLY)),
    FIX_CAPE_PHYSICS(new MixinBuilder("Limit cape swing and stop capes resetting at high speed")
            .addClientMixins(
                    "minecraft.entity.player.MixinEntityPlayer_CapeResetDistance",
                    "minecraft.render.MixinRenderPlayer_CapeSwing")
            .setApplyIf(() -> TweaksConfig.fixCapePhysics)
            .setPhase(Phase.EARLY)),
    SIGN_INPUT_IGNORES_FORMAT_CODES(new MixinBuilder("Sign input counts visible chars only")
            .addClientMixins(
                    "minecraft.gui.MixinGuiEditSign",
                    "minecraft.render.MixinTileEntitySignRenderer_CursorReset")
            .addCommonMixins(
                    "minecraft.network.MixinNetHandlerPlayServer_SignLimit",
                    "minecraft.packets.MixinC12PacketUpdateSign_RaiseReadLimit",
                    "minecraft.block.MixinTileEntitySign_RaiseNbtReadLimit")
            .setApplyIf(() -> TweaksConfig.signInputIgnoresFormatCodes)
            .setPhase(Phase.EARLY)),
    ANVIL_INPUT_IGNORES_FORMAT_CODES(new MixinBuilder("Anvil rename counts visible chars only, format codes don't eat the 30-char limit")
            .addCommonMixins("minecraft.network.MixinNetHandlerPlayServer_AnvilColorCodes")
            .setApplyIf(() -> TweaksConfig.signInputIgnoresFormatCodes)
            .setPhase(Phase.EARLY)),
    FIX_TOO_MANY_ALLOCATIONS_CHUNK_POSITION_INT_PAIR(new MixinBuilder("Stops MC from allocating too many ChunkPositionIntPair objects")
            .addCommonMixins(
                    "minecraft.world.chunk.MixinChunkCoordIntPair_FixAllocations",
                    "minecraft.world.MixinWorld_FixAllocations",
                    "minecraft.storage.MixinAnvilChunkLoader_FixAllocations")
            .addClientMixins("minecraft.client.MixinWorldClient_FixAllocations")
            .setApplyIf(() -> FixesConfig.fixTooManyAllocationsChunkPositionIntPair)
            .setPhase(Phase.EARLY)),
    FIX_TOO_MANY_ALLOCATIONS_CHUNK_POSITION_INT_PAIR_OPTIFINE_INCOMPAT(new MixinBuilder("Stops MC from allocating too many ChunkPositionIntPair objects")
            .addExcludedMod(TargetedMod.OPTIFINE)
            .addCommonMixins("minecraft.world.MixinWorldServer_FixAllocations")
            .setApplyIf(() -> FixesConfig.fixTooManyAllocationsChunkPositionIntPair)
            .setPhase(Phase.EARLY)),
    ADD_SIMULATION_DISTANCE_OPTION(new MixinBuilder("Add option to separate simulation distance from render distance")
            .addExcludedMod(TargetedMod.OPTIFINE)
            .addExcludedMod(TargetedMod.ULTRAMINE)
            .addCommonMixins(
                    "minecraft.world.MixinWorld_SimulationDistance",
                    "minecraft.world.MixinWorldServer_SimulationDistance",
                    "minecraft.world.chunk.MixinChunk_SimulationDistance",
                    "forge.MixinForgeChunkManagerTicket_SimulationDistance")
            .setApplyIf(() -> FixesConfig.addSimulationDistance_WIP)
            .setPhase(Phase.EARLY)),
    FIX_RCON_THREADING(new MixinBuilder("Fix RCON Threading by forcing it to run on the main thread")
            .addServerMixins("minecraft.server.MixinMinecraftServer_RconThreadingFix")
            .setApplyIf(() -> FixesConfig.fixRconThreading)
            .setPhase(Phase.EARLY)),
    ADD_SIMULATION_DISTANCE_OPTION_THERMOS_FIX(new MixinBuilder("Add option to separate simulation distance from render distance (Thermos fix)")
            .addRequiredMod(TargetedMod.BUKKIT)
            .addExcludedMod(TargetedMod.OPTIFINE)
            .addExcludedMod(TargetedMod.ULTRAMINE)
            .addCommonMixins("minecraft.world.MixinWorldServer_SimulationDistanceThermosFix")
            .setApplyIf(() -> FixesConfig.addSimulationDistance_WIP)
            .setPhase(Phase.EARLY)),
    FIX_RESOURCEPACK_FOLDER_OPENING(new MixinBuilder("Fix resource pack folder sometimes not opening on windows")
            .addClientMixins("minecraft.gui.MixinGuiScreenResourcePacks")
            .setApplyIf(() -> FixesConfig.fixResourcePackOpening)
            .setPhase(Phase.EARLY)),
    FIX_ENCHANTMENT_LEVEL_NUMERALS(new MixinBuilder("Fix enchantment levels not displaying properly above a certain value")
            .addCommonMixins("minecraft.potion.MixinEnchantment_FixRomanNumerals")
            .setApplyIf(() -> FixesConfig.fixEnchantmentNumerals || TweaksConfig.arabicNumbersForEnchantsPotions)
            .setPhase(Phase.EARLY)),
    FIX_CONTAINER_PUT_STACKS_IN_SLOTS(new MixinBuilder("Prevents crash if server sends container with wrong itemStack size")
            .addClientMixins("minecraft.inventory.MixinContainer")
            .setApplyIf(() -> FixesConfig.fixContainerPutStacksInSlots)
            .setPhase(Phase.EARLY)),
    FIX_CONTAINER_SHIFT_CLICK_RECURSION(new MixinBuilder("Backports 1.12 logic for shift clicking slots to prevent recursion")
            .addCommonMixins("minecraft.inventory.MixinContainer_FixShiftRecursion")
            .setApplyIf(() -> FixesConfig.fixContainerShiftClickRecursion)
            .setPhase(Phase.EARLY)),
    FIX_NETHANDLERPLAYCLIENT_HANDLE_SET_SLOT(new MixinBuilder("Prevents crash if server sends itemStack with index larger than client's container")
            .addClientMixins("minecraft.network.MixinNetHandlerPlayClient_FixHandleSetSlot")
            .setApplyIf(() -> FixesConfig.fixNetHandlerPlayClientHandleSetSlot)
            .setPhase(Phase.EARLY)),
    FIX_NETHANDLERLOGINSERVER_OFFLINEMODE(new MixinBuilder("Allows the server to assign the logged in UUID to the same username when online_mode is false")
            .addServerMixins("minecraft.network.MixinNetHandlerLoginServer_OfflineMode")
            .setApplyIf(() -> FixesConfig.fixNetHandlerLoginServerOfflineMode)
            .setPhase(Phase.EARLY)),
    FIX_PLAYER_CLONING_ON_RECONNECT(new MixinBuilder("Wait for an earlier session for the same UUID to leave the world before accepting a login")
            // Thermos moves logout saving/removal to disconnect(), outside the vanilla hook targets.
            .addExcludedMod(TargetedMod.BUKKIT)
            .addCommonMixins(
                    "minecraft.network.MixinNetHandlerLoginServer_AwaitPreviousSession",
                    "minecraft.network.MixinNetHandlerPlayServer_PreWorldDisconnect",
                    "minecraft.server.MixinServerConfigurationManager_LoginSessionSave",
                    "fml.MixinNetworkDispatcher_LoginSessionState",
                    "minecraft.network.MixinNetworkSystem_LoginSessionIndex")
            .setApplyIf(() -> FixesConfig.fixPlayerCloningOnReconnect)
            .setPhase(Phase.EARLY)),
    CLOSE_WINDOWS_BEFORE_PLAYER_SAVE(new MixinBuilder("Close windows before a player is saved on logout or server stop, drops items on death or changes dimension")
            // Thermos moves logout saving to disconnect(), outside the vanilla hook target.
            .addExcludedMod(TargetedMod.BUKKIT)
            .addCommonMixins(
                    "minecraft.entity.player.MixinEntityPlayer_ResetClosedContainer",
                    "minecraft.entity.player.MixinEntityPlayerMP_CloseWindows",
                    "minecraft.network.MixinNetHandlerPlayServer_CloseWindows",
                    "minecraft.server.MixinMinecraftServer_CloseWindows",
                    "minecraft.server.MixinServerConfigurationManager_CloseWindows")
            .setApplyIf(() -> FixesConfig.closeWindowsBeforePlayerSave)
            .setPhase(Phase.EARLY)),
    FIX_INVENTORY_POTION_EFFECT_NUMERALS(new MixinBuilder("Fix potion effects level not displaying properly above a certain value")
            .addClientMixins(
                    "minecraft.gui.MixinInventoryEffectRenderer_FixPotionEffectNumerals",
                    "minecraft.potion.MixinItemPotion_FixRomanNumerals")
            .setApplyIf(() -> FixesConfig.fixPotionEffectNumerals || TweaksConfig.arabicNumbersForEnchantsPotions)
            .setPhase(Phase.EARLY)),
    FIX_HASTE_ARM_SWING_ANIMATION(new MixinBuilder("Fix arm not swinging when having too much haste")
            .addCommonMixins("minecraft.entity.MixinEntityLivingBase_FixHasteArmSwing")
            .setApplyIf(() -> FixesConfig.fixHasteArmSwing)
            .setPhase(Phase.EARLY)),
    DISABLE_REALMS_BUTTON(new MixinBuilder("Disable Realms button in main menu")
            .addClientMixins("minecraft.gui.MixinGuiMainMenu_DisableRealmsButton")
            .setApplyIf(() -> TweaksConfig.disableRealmsButton)
            .setPhase(Phase.EARLY)),
    LOCALIZE_FORGE_MODS_BUTTON(new MixinBuilder("Allow translating Forge's Mods button in the main menu")
            .addClientMixins("minecraft.gui.MixinGuiMainMenu_LocalizeModsButton")
            .setPhase(Phase.EARLY)),
    LOCALIZE_FORGE_MOD_LIST(new MixinBuilder("Localize the Forge mod list")
            .addClientMixins("fml.MixinGuiModList_Localize", "fml.MixinGuiSlotModList_Localize")
            .setPhase(Phase.EARLY)),
    LOCALIZE_FORGE_MOD_OPTIONS_BUTTON(new MixinBuilder("Allow translating Forge's Mod Options button in pause menu")
            .addClientMixins("minecraft.gui.MixinGuiIngameMenu_LocalizeModOptionsButton")
            .setApplyIf(() -> TweaksConfig.localizeForgeModOptionsButton)
            .setPhase(Phase.EARLY)),
    ADD_TIME_GET(new MixinBuilder("Add /time get command")
            .addCommonMixins("minecraft.command.MixinCommandTime")
            .setApplyIf(() -> TweaksConfig.addTimeGet)
            .setPhase(Phase.EARLY)),
    OPTIMIZE_WORLD_UPDATE_LIGHT(new MixinBuilder("Optimize world updateLightByType method")
            .addCommonMixins("minecraft.world.MixinWorld_FixLightUpdateLag")
            .addExcludedMod(TargetedMod.ARCHAICFIX)
            .addExcludedMod(TargetedMod.ANGELICA)
            .addExcludedMod(TargetedMod.SUPERNOVA)
            .setApplyIf(() -> FixesConfig.optimizeWorldUpdateLight)
            .setPhase(Phase.EARLY)),
    FIX_FRIENDLY_CREATURE_SOUNDS(new MixinBuilder()
            .addClientMixins("minecraft.sound.MixinSoundHandler")
            .setApplyIf(() -> FixesConfig.fixFriendlyCreatureSounds)
            .setPhase(Phase.EARLY)),
    LOGARITHMIC_VOLUME_CONTROL(new MixinBuilder()
            .addClientMixins(
                    "minecraft.sound.MixinSoundManager",
                    "minecraft.sound.MixinSoundManagerLibraryLoader")
            .setApplyIf(() -> FixesConfig.logarithmicVolumeControl)
            .setPhase(Phase.EARLY)),
    KEEP_SOUND_ENGINE_AT_BOOT(new MixinBuilder("Keep the sound engine across the post-load resource reload")
            .addClientMixins(
                    "fml.MixinFMLClientHandler_BootSoundRefresh",
                    "minecraft.sound.MixinSoundManager_KeepBootEngine",
                    "minecraft.sound.MixinSoundSystemStarterThread_BootReload")
            .setApplyIf(() -> SpeedupsConfig.keepSoundEngineAtBoot)
            .setPhase(Phase.EARLY)),
    INITIAL_OPENAL_OUTPUT_DEVICE(new MixinBuilder()
            .addClientMixins("paulscode.MixinLibraryLWJGLOpenAL")
            .addRequiredMod(TargetedMod.LWJGL3IFY)
            .setApplyIf(() -> SoundConfig.manageOutputDevicesAtStartup)
            .setPhase(Phase.EARLY)),
    REPLACE_ARCHAICFIX_SOUND_DEVICE_RECOVERY(new MixinBuilder()
            .addClientMixins("archaicfix.MixinSoundDeviceThread")
            .addRequiredMod(TargetedMod.ARCHAICFIX)
            .addRequiredMod(TargetedMod.LWJGL3IFY)
            .setApplyIf(() -> SoundConfig.manageOutputDevicesAtStartup)
            .setPhase(Phase.LATE)),
    THROTTLE_ITEMPICKUPEVENT(new MixinBuilder("Throttle Item Pickup Event")
            .addCommonMixins("minecraft.entity.player.MixinEntityPlayer_ThrottlePickup")
            .setApplyIf(() -> FixesConfig.throttleItemPickupEvent)
            .setPhase(Phase.EARLY)),
    ADD_THROWER_TO_DROPPED_ITEM(new MixinBuilder("Adds the thrower tag to all dropped EntityItems")
            .addCommonMixins("minecraft.entity.player.MixinEntityPlayer_ItemThrower")
            .setApplyIf(() -> FixesConfig.addThrowerTagToDroppedItems)
            .setPhase(Phase.EARLY)),
    FIX_PERSPECTIVE_CAMERA(new MixinBuilder("Camera Perspective Fix")
            .addClientMixins("minecraft.render.MixinEntityRenderer")
            .addExcludedMod(TargetedMod.ARCHAICFIX)
            .addExcludedMod(TargetedMod.ANGELICA)
            .setApplyIf(() -> FixesConfig.fixPerspectiveCamera)
            .setPhase(Phase.EARLY)),
    FIX_CAMERA_PARTICLE_ROTATION(new MixinBuilder("Orient particles from the render view entity (MC-46445)")
            .addClientMixins("minecraft.render.MixinActiveRenderInfo_CameraRotation")
            .setApplyIf(() -> FixesConfig.fixCameraParticleRotation)
            .setPhase(Phase.EARLY)),
    FIX_DEBUG_BOUNDING_BOX(new MixinBuilder("Fix Bounding Box")
            .addClientMixins("minecraft.render.MixinRenderManager")
            .setApplyIf(() -> FixesConfig.fixDebugBoundingBox)
            .setPhase(Phase.EARLY)),
    FENCE_CONNECTIONS_FIX(new MixinBuilder("Fix Fence Connections")
            .addCommonMixins("minecraft.block.MixinBlockFence")
            .setApplyIf(() -> FixesConfig.fixFenceConnections)
            .setPhase(Phase.EARLY)),
    FIX_BOTTOM_FACE_UV(new MixinBuilder()
            .addClientMixins(
                    "minecraft.render.MixinRenderBlocks_FaceYNegUV",
                    "minecraft.render.MixinTessellator_BottomFaces",
                    "minecraft.render.MixinTessellator_FlushBottomFaces")
            .addExcludedMod(TargetedMod.FALSETWEAKS_LT_433)
            .setApplyIf(() -> FixesConfig.fixBottomFaceUV)
            .setPhase(Phase.EARLY)),
    FIX_INVENTORY_OFFSET_WITH_POTIONS(new MixinBuilder()
            .addClientMixins("minecraft.gui.MixinInventoryEffectRenderer_PotionOffset")
            .setApplyIf(() -> TweaksConfig.fixPotionRenderOffset)
            .setPhase(Phase.EARLY)),
    TOGGLE_INVENTORY_EFFECT_ICONS(new MixinBuilder()
            .addClientMixins("minecraft.gui.MixinInventoryEffectRenderer_TogglePotionIcons")
            .setApplyIf(() -> !TweaksConfig.showInventoryEffectIcons)
            .setPhase(Phase.EARLY)),
    INFINITE_POTION_DURATION(new MixinBuilder("Treat a potion effect duration of -1 as infinite")
            .addCommonMixins("minecraft.potion.MixinPotionEffect_InfiniteDuration", "minecraft.entity.EntityLivingBaseAccessor")
            .setApplyIf(() -> TweaksConfig.infinitePotionDuration)
            .setPhase(Phase.EARLY)),
    // Only acts on duration -1, so it stays on when the server has the option on and the client has it off.
    INFINITE_POTION_DURATION_CLIENT(new MixinBuilder("Show infinite potion effects correctly on the client")
            .addClientMixins(
                    "minecraft.potion.MixinPotion_InfiniteDuration",
                    "minecraft.network.MixinNetHandlerPlayClient_InfinitePotionDuration",
                    "minecraft.render.MixinEntityRenderer_InfiniteDuration",
                    "minecraft.entity.player.MixinEntityPlayerSP_InfiniteNausea")
            .setPhase(Phase.EARLY)),
    FIX_POTION_EFFECT_RENDERING(new MixinBuilder()
            .addClientMixins(
                    "minecraft.gui.MixinInventoryEffectRenderer_PotionEffectRendering",
                    "minecraft.gui.MixinGuiContainer_PotionEffectRendering")
            .setApplyIf(() -> TweaksConfig.fixPotionEffectRender)
            .setPhase(Phase.EARLY)),
    FIX_POTION_EFFECT_ALPHA_TEST(new MixinBuilder("Fix potion effect panel visual glitch caused by Forge leaving GL_ALPHA_TEST disabled after item rendering")
            .addClientMixins("minecraft.gui.MixinInventoryEffectRenderer_AlphaTestFix")
            .setApplyIf(() -> FixesConfig.fixPotionEffectAlphaTest)
            .setPhase(Phase.EARLY)),
    FIX_CREATIVE_TAB_ALPHA_TEST(new MixinBuilder("Fix creative tab background black corners caused by Forge leaving GL_ALPHA_TEST disabled after item rendering")
            .addClientMixins("minecraft.gui.MixinGuiContainerCreative_AlphaTestFix")
            .setApplyIf(() -> FixesConfig.fixCreativeTabAlphaTest)
            .setPhase(Phase.EARLY)),
    FIX_XP_BAR_ALPHA_TEST(new MixinBuilder("Fix XP and jump bar black pixels caused by GL_ALPHA_TEST being left disabled")
            .addClientMixins("forge.MixinGuiIngameForge_AlphaTest")
            .setApplyIf(() -> FixesConfig.fixXpBarAlphaTest)
            .setPhase(Phase.EARLY)),
    FIX_IMMOBILE_FIREBALLS(new MixinBuilder()
            .addCommonMixins("minecraft.entity.MixinEntityFireball")
            .setApplyIf(() -> FixesConfig.fixImmobileFireballs)
            .setPhase(Phase.EARLY)),
    FIX_REED_PLACING(new MixinBuilder("Fix placement of Sugar Canes")
            .addCommonMixins("minecraft.item.MixinItemReed")
            .setApplyIf(() -> FixesConfig.fixSugarCanePlacement)
            .setPhase(Phase.EARLY)),
    LONGER_CHAT(new MixinBuilder()
            .addClientMixins("minecraft.chat.MixinGuiNewChat_LongerChat")
            .setApplyIf(() -> TweaksConfig.longerChat)
            .setPhase(Phase.EARLY)),
    TRANSPARENT_CHAT(new MixinBuilder()
            .addClientMixins("minecraft.chat.MixinGuiNewChat_TransparentChat")
            .setApplyIf(() -> TweaksConfig.transparentChat)
            .setPhase(Phase.EARLY)),
    TEXTURED_SCROLLBAR(new MixinBuilder("Replace vanilla scrollbar with a textured one")
            .addClientMixins(
                    "minecraft.gui.MixinGuiSlot_TexturedScrollbar",
                    "fml.MixinGuiScrollingList_TexturedScrollbar")
            .setApplyIf(() -> TweaksConfig.texturedScrollbar)
            .setPhase(Phase.EARLY)),
    MODERN_ANVIL_LABELS(new MixinBuilder("Adds the Inventory label and modern cost text to the anvil GUI")
            .addClientMixins("minecraft.gui.MixinGuiRepair_ModernLabels")
            .setApplyIf(() -> TweaksConfig.modernAnvilLabels)
            .setPhase(Phase.EARLY)),
    CLEAN_CHAT_LOGS(new MixinBuilder()
            .addClientMixins("minecraft.chat.MixinGuiNewChat_CleanChatLogs")
            .setApplyIf(() -> TweaksConfig.cleanChatLogs)
            .setPhase(Phase.EARLY)),
    F1_SHOW_HAND(new MixinBuilder()
            .addClientMixins(
                    "minecraft.render.MixinEntityRenderer_F1ShowHand",
                    "minecraft.client.MixinMinecraft_F1ShowHand")
            .setApplyIf(() -> TweaksConfig.f1ShowHand)
            .setPhase(Phase.EARLY)),
    FIX_ENTITY_ATTRIBUTES_RANGE(new MixinBuilder()
            .addClientMixins("minecraft.network.MixinNetHandlerPlayClient_FixEntityAttributesRange")
            .setApplyIf(() -> FixesConfig.fixEntityAttributesRange)
            .setPhase(Phase.EARLY)),
    FIX_LONG_POTION_DURATION(new MixinBuilder("Fix Potion Durations Longer Than 27 Minutes")
            .addCommonMixins("minecraft.packets.MixinS1DPacketEntityEffect_LongPotionDuration")
            .addClientMixins("minecraft.network.MixinNetHandlerPlayClient_LongPotionDuration")
            .setPhase(Phase.EARLY)),
    FIX_LONG_TIMER_FORMAT(new MixinBuilder("Show Timers Longer Than An Hour As h:mm:ss")
            .addClientMixins("minecraft.gui.MixinStringUtils_LongTimer")
            .setApplyIf(() -> FixesConfig.fixLongTimerFormat)
            .setPhase(Phase.EARLY)),
    ENDERMAN_BLOCK_GRAB_DISABLE(new MixinBuilder("Disable Endermen Grabbing Blocks")
            .addCommonMixins("minecraft.entity.MixinEntityEndermanGrab")
            .setApplyIf(() -> TweaksConfig.endermanBlockGrabDisable)
            .setPhase(Phase.EARLY)),
    ENDERMAN_BLOCK_PLACE_DISABLE(new MixinBuilder("Disable Endermen Placing Held Blocks")
            .addCommonMixins("minecraft.entity.MixinEntityEndermanPlace")
            .setApplyIf(() -> TweaksConfig.endermanBlockPlaceDisable)
            .setPhase(Phase.EARLY)),
    ENDERMAN_BLOCK_PLACE_BLACKLIST(new MixinBuilder("Disable Endermen Placing Held Blocks on Configured Blocks")
            .addCommonMixins("minecraft.entity.MixinEntityEndermanPlaceBlacklist")
            .setApplyIf(() -> TweaksConfig.endermanBlockPlaceBlacklist)
            .setPhase(Phase.EARLY)),
    WITCH_POTION_METADATA(new MixinBuilder("Fix Metadata of Witch Potions")
            .addCommonMixins("minecraft.entity.MixinEntityWitch")
            .setApplyIf(() -> TweaksConfig.witchPotionMetadata)
            .setPhase(Phase.EARLY)),
    // config handled in mixin due to server->client config sync
    LONGER_MESSAGES(new MixinBuilder()
            .addClientMixins("minecraft.chat.MixinGuiChat_LongerMessages")
            .addCommonMixins("minecraft.packets.MixinC01PacketChatMessage_LongerMessages")
            .setPhase(Phase.EARLY)),
    SPEEDUP_REMOVE_FORMATTING_CODES(new MixinBuilder("Speed up the vanilla method to remove formatting codes")
            .addClientMixins("minecraft.chat.MixinEnumChatFormatting_FastFormat")
            .setApplyIf(() -> SpeedupsConfig.speedupRemoveFormatting)
            .setPhase(Phase.EARLY)),
    PREVENT_LOADING_CHUNKS_WHEN_TICKING_BLOCKS(new MixinBuilder()
            .addCommonMixins(
                    "minecraft.chunkloading.blocks.MixinBlockCocoa",
                    "minecraft.chunkloading.blocks.MixinBlockCrops",
                    "minecraft.chunkloading.blocks.MixinBlockFire",
                    "minecraft.chunkloading.blocks.MixinBlockGrass",
                    "minecraft.chunkloading.blocks.MixinBlockFarmland",
                    "minecraft.chunkloading.blocks.MixinBlockMushroom",
                    "minecraft.chunkloading.blocks.MixinBlockMycelium",
                    "minecraft.chunkloading.blocks.MixinBlockSapling",
                    "minecraft.chunkloading.blocks.MixinBlockStaticLiquid",
                    "minecraft.chunkloading.blocks.MixinBlockStem",
                    "minecraft.chunkloading.blocks.MixinBlockTorch",
                    "minecraft.chunkloading.blocks.MixinBlockVine")
            .setApplyIf(() -> SpeedupsConfig.preventLoadingChunksWhenTickingBlocks)
            .setPhase(Phase.EARLY)),
    PREVENT_LOADING_CHUNKS_WHEN_LIQUIDS_FLOW(new MixinBuilder()
            .addCommonMixins(
                    "minecraft.chunkloading.blocks.MixinBlockDynamicLiquid",
                    "minecraft.chunkloading.blocks.MixinBlockFluidClassic",
                    "minecraft.chunkloading.blocks.MixinBlockFluidFinite")
            .setApplyIf(() -> SpeedupsConfig.preventLoadingChunksWhenLiquidsFlow)
            .setPhase(Phase.EARLY)),
    PREVENT_LOADING_CHUNKS_WHEN_PATH_FINDING(new MixinBuilder()
            .addCommonMixins("minecraft.chunkloading.pathfinding.MixinPathNavigate")
            .setApplyIf(() -> SpeedupsConfig.preventLoadingChunksWhenPathfinding)
            .setPhase(Phase.EARLY)),
    SPEEDUP_CHUNK_PROVIDER_CLIENT(new MixinBuilder("Speed up ChunkProviderClient")
            .addClientMixins("minecraft.client.MixinChunkProviderClient_RemoveChunkListing")
            .addExcludedMod(TargetedMod.FASTCRAFT)
            .setApplyIf(() -> SpeedupsConfig.speedupChunkProviderClient && ASMConfig.speedupLongIntHashMap)
            .setPhase(Phase.EARLY)),
    BETTER_HASHCODES(new MixinBuilder("Optimize various Hashcode")
            .addCommonMixins(
                    "minecraft.world.chunk.MixinChunkCoordinates_BetterHash",
                    "minecraft.world.chunk.MixinChunkCoordIntPair_BetterHash")
            .setApplyIf(() -> SpeedupsConfig.speedupChunkCoordinatesHashCode)
            .setPhase(Phase.EARLY)),
    TCP_NODELAY(new MixinBuilder("Set TCP NODELAY")
            .addCommonMixins("minecraft.network.MixinTcpNoDelay")
            .setApplyIf(() -> SpeedupsConfig.tcpNoDelay)
            .setPhase(Phase.EARLY)),
    WORLD_UNPROTECTED_GET_BLOCK(new MixinBuilder("Fix world unprotected getBlock")
            .addCommonMixins("minecraft.world.MixinWorldGetBlock")
            .setApplyIf(() -> FixesConfig.fixVanillaUnprotectedGetBlock)
            .setPhase(Phase.EARLY)),
    WORLD_UNPROTECTED_LIGHT_VALUE(new MixinBuilder("Fix world unprotected light value")
            .addCommonMixins("minecraft.world.MixinWorldLightValue")
            .setApplyIf(() -> FixesConfig.fixGetBlockLightValue)
            .setPhase(Phase.EARLY)),
    VILLAGE_UNCHECKED_GET_BLOCK(new MixinBuilder("Fix Village unchecked getBlock")
            .addCommonMixins(
                    "minecraft.world.MixinVillage",
                    "minecraft.world.MixinVillageCollection")
            .setApplyIf(() -> FixesConfig.fixVillageUncheckedGetBlock)
            .setPhase(Phase.EARLY)),
    FORGE_HOOKS_UNCHECKED_GET_BLOCK(new MixinBuilder("Fix ForgeHooks unchecked getBlock")
            .addCommonMixins("forge.MixinForgeHooks_UncheckedGetBlock")
            .setApplyIf(() -> FixesConfig.fixFullBoundingBoxLadderUncheckedGetBlock)
            .setPhase(Phase.EARLY)),
    FORGE_HOOKS_URL_FIX(new MixinBuilder("Fix forge URL hooks")
            .addCommonMixins("forge.MixinForgeHooks")
            .setApplyIf(() -> FixesConfig.fixUrlDetection)
            .setPhase(Phase.EARLY)),
    FORGE_UPDATE_CHECK_FIX(new MixinBuilder("Fix the forge update checker")
            .addCommonMixins("forge.MixinForgeVersion_FixUpdateCheck")
            .setApplyIf(() -> FixesConfig.fixForgeUpdateChecker)
            .setPhase(Phase.EARLY)),
    FORGE_FIX_CLASS_TYPO(new MixinBuilder("Fix a class name typo in MinecraftForge's initialize method")
            .addCommonMixins("forge.MixinMinecraftForge")
            .setApplyIf(() -> FixesConfig.fixEffectRendererClassTypo)
            .setPhase(Phase.EARLY)),
    NORTHWEST_BIAS_FIX(new MixinBuilder("Fix Northwest Bias")
            .addCommonMixins("minecraft.entity.MixinRandomPositionGenerator")
            .setApplyIf(() -> FixesConfig.fixNorthWestBias)
            .setPhase(Phase.EARLY)),
    SPEEDUP_VANILLA_FURNACE(new MixinBuilder()
            .addCommonMixins("minecraft.block.MixinFurnaceRecipes")
            .setApplyIf(() -> SpeedupsConfig.speedupVanillaFurnace)
            .addRequiredMod(TargetedMod.GTNHLIB)
            .setPhase(Phase.EARLY)),
    FIX_FUEL_OVERFLOW(new MixinBuilder("Fix vanilla furnace fuel overflow")
            .addCommonMixins("minecraft.block.MixinTileEntityFurnace_FixFuelOverflow")
            .setApplyIf(() -> FixesConfig.fixFuelOverflow)
            .setPhase(Phase.EARLY)),
    GAMEOVER_GUI_LOCKED_DISABLED(new MixinBuilder("Fix Gameover GUI")
            .addClientMixins("minecraft.gui.MixinGuiGameOver")
            .setApplyIf(() -> FixesConfig.fixGuiGameOver)
            .setPhase(Phase.EARLY)),
    PREVENT_PICKUP_LOOT(new MixinBuilder("Prevent monsters from picking up loot")
            .addCommonMixins("minecraft.entity.MixinEntityLivingPickup")
            .setApplyIf(() -> TweaksConfig.preventPickupLoot)
            .setPhase(Phase.EARLY)),
    DROP_PICKED_LOOT_ON_DESPAWN(new MixinBuilder("Drop picked up loot on despawn")
            .addCommonMixins("minecraft.entity.MixinEntityLivingDrop")
            .setApplyIf(() -> TweaksConfig.dropPickedLootOnDespawn)
            .setPhase(Phase.EARLY)),
    FIX_UNLOCALIZED_DISCONNECT_MESSAGES(new MixinBuilder("Localize vanilla disconnect messages")
            .addCommonMixins(
                    "minecraft.network.MixinNetHandlerPlayServer_LocalizedKick",
                    "minecraft.network.MixinNetHandlerLoginServer_LocalizedKick")
            .setApplyIf(() -> FixesConfig.fixUnlocalizedDisconnectMessages)
            .setPhase(Phase.EARLY)),
    TILE_ENTITY_RENDERER_PROFILER(new MixinBuilder()
            .addClientMixins("minecraft.profiler.TileEntityRendererDispatcherMixin")
            .addClientMixins("minecraft.profiler.MinecraftMixin")
            .setApplyIf(() -> TweaksConfig.enableTileRendererProfiler)
            .setPhase(Phase.EARLY)),
    DIMENSION_CHANGE_FIX(new MixinBuilder("Dimension Change Heart Fix")
            .addCommonMixins(
                    "minecraft.server.MixinServerConfigurationManager",
                    "minecraft.entity.player.MixinEntityPlayerMP")
            .setApplyIf(() -> FixesConfig.fixDimensionChangeAttributes)
            .setPhase(Phase.EARLY)),
    FIX_END_GHOST_PLAYER(new MixinBuilder("Fix stale player copy left in the old world when entering the End")
            .addCommonMixins("minecraft.server.MixinServerConfigurationManager_FixEndGhostPlayer")
            .setApplyIf(() -> FixesConfig.fixEndGhostPlayer)
            .setPhase(Phase.EARLY)),
    FIX_PLAYER_TRACKING_AFTER_TELEPORT(new MixinBuilder("Fix missing players after distant teleports")
            .addCommonMixins("minecraft.entity.MixinEntityTrackerEntry_PlayerTrackingRange")
            .setApplyIf(() -> FixesConfig.fixPlayerTrackingAfterTeleport)
            .setPhase(Phase.EARLY)),
    FIX_STUCK_AFTER_TELEPORT(new MixinBuilder("Wait for the chunk after a teleport")
            .addClientMixins(
                    "minecraft.client.MixinEntityClientPlayerMP_WaitForChunk",
                    "minecraft.network.MixinNetHandlerPlayClient_WaitForChunk")
            .setApplyIf(() -> FixesConfig.fixStuckAfterTeleport)
            .setPhase(Phase.EARLY)),
    CONFIGURABLE_PORTAL_RATIO(new MixinBuilder("Make Nether portal travel ratio configurable")
            .addCommonMixins("minecraft.world.MixinWorldProviderHell")
            .setPhase(Phase.EARLY)),
    FIX_RESET_RAIN_AND_THUNDER(new MixinBuilder()
            .addCommonMixins("minecraft.world.MixinWorldProvider_FixResetRainAndThunder")
            .setApplyIf(() -> FixesConfig.fixResetRainAndThunder)
            .setPhase(Phase.EARLY)),
    FIX_CLIENT_SKYLIGHT_SUBTRACTED(new MixinBuilder()
            .addClientMixins("minecraft.client.MixinWorldClient_UpdateSkylightSubtracted")
            .setApplyIf(() -> FixesConfig.fixClientSkylightSubtracted)
            .setPhase(Phase.EARLY)),
    FIX_THUNDER_SYNC(new MixinBuilder()
            .addCommonMixins("minecraft.server.MixinServerConfigurationManager_FixThunderSync")
            .addClientMixins("minecraft.network.MixinNetHandlerPlayClient_SyncThundering")
            .setApplyIf(() -> FixesConfig.fixThunderSync)
            .setPhase(Phase.EARLY)),
    FIX_EATING_STACKED_STEW(new MixinBuilder("Stacked Mushroom Stew Eating Fix")
            .addCommonMixins("minecraft.item.MixinItemSoup")
            .setApplyIf(() -> FixesConfig.fixEatingStackedStew)
            .setPhase(Phase.EARLY)),
    INCREASE_PARTICLE_LIMIT(new MixinBuilder()
            .addClientMixins("minecraft.render.MixinEffectRenderer")
            .setApplyIf(() -> TweaksConfig.increaseParticleLimit)
            .setPhase(Phase.EARLY)),
    FIX_LIT_PARTICLES_INTERP_POS(new MixinBuilder("Update EntityFX.interpPos before rendering layer-3 lit particles")
            .addClientMixins("minecraft.render.MixinEffectRenderer_LitParticlesInterpPos")
            .setApplyIf(() -> FixesConfig.fixLitParticlesInterpPos)
            .setPhase(Phase.EARLY)),
    ENLARGE_POTION_ARRAY(new MixinBuilder("Make the Potion array larger")
            .addCommonMixins("minecraft.potion.MixinPotion")
            .addExcludedMod(TargetedMod.ENDLESSIDS)
            .setApplyIf(() -> FixesConfig.enlargePotionArray)
            .setPhase(Phase.EARLY)),
    FIX_POTION_LIMIT(new MixinBuilder()
            .addCommonMixins("minecraft.potion.MixinPotionEffect")
            .setApplyIf(() -> FixesConfig.fixPotionLimit)
            .setPhase(Phase.EARLY)),
    FIX_HOPPER_VOIDING_ITEMS(new MixinBuilder()
            .addCommonMixins("minecraft.block.MixinTileEntityHopper")
            .setApplyIf(() -> FixesConfig.fixHopperVoidingItems)
            .setPhase(Phase.EARLY)),
    FIX_HUGE_CHAT_KICK(new MixinBuilder()
            .addCommonMixins("minecraft.packets.MixinS02PacketChat_FixHugeChatKick")
            .setApplyIf(() -> FixesConfig.fixHugeChatKick)
            .setPhase(Phase.EARLY)),
    FIX_HANDSHAKE_STARTING_KICK_TRANSLATABLE(new MixinBuilder("Send a translatable message instead of a hardcoded English one when rejecting logins while the server is still starting")
            .addCommonMixins("minecraft.network.MixinNetHandlerHandshakeTCP_TranslatableKick")
            .setApplyIf(() -> FixesConfig.fixHandshakeStartingKickTranslatable)
            .setPhase(Phase.EARLY)),
    ANSWER_SERVER_LIST_PING_ONCE(new MixinBuilder("Close a server list connection once its status request and ping are answered")
            .addCommonMixins("minecraft.network.MixinNetHandlerStatusServer_AnswerOnce")
            .setApplyIf(() -> FixesConfig.answerServerListPingOnce)
            .setPhase(Phase.EARLY)),
    FIX_BOGUS_INTEGRATED_SERVER_NPE(new MixinBuilder("Fix bogus FMLProxyPacket NPEs on integrated server crashes")
            .addCommonMixins(
                    "fml.MixinFMLProxyPacket",
                    "fml.MixinNetworkDispatcher",
                    "minecraft.network.NetworkManagerAccessor")
            .setApplyIf(() -> FixesConfig.fixBogusIntegratedServerNPEs)
            .setPhase(Phase.EARLY)),
    FIX_FML_SHARED_CHANNEL_SEND_FAILURES(new MixinBuilder("Stop a failed send on an FML mod channel from kicking the next player to use it")
            .addCommonMixins(
                    "fml.MixinFMLChannelSends_SendFailures",
                    "fml.MixinFMLProxyPacket_SendFailures",
                    "fml.MixinFMLEmbeddedChannel_SendFailures")
            .setApplyIf(() -> FixesConfig.fixFMLSharedChannelSendFailures)
            .setPhase(Phase.EARLY)),
    FIX_LAG_ON_INVENTORY_SYNC(new MixinBuilder("Fix inventory sync lag")
            .addCommonMixins("minecraft.inventory.MixinInventoryCrafting")
            .setApplyIf(() -> FixesConfig.fixInventorySyncLag)
            .setPhase(Phase.EARLY)),
    FIX_LOGIN_DIMENSION_ID_OVERFLOW(new MixinBuilder("Fix dimension id overflowing when a player first logins on a server")
            .addCommonMixins("minecraft.packets.MixinS01PacketJoinGame_FixDimensionID")
            .setApplyIf(() -> FixesConfig.fixLoginDimensionIDOverflow)
            .setPhase(Phase.EARLY)),
    FIX_BED_HEIGHT_OVERFLOW(new MixinBuilder("Fix bed height overflowing on multiplayer")
            .addCommonMixins("minecraft.packets.MixinS0APacketUseBed_FixHeightOverflow")
            .setApplyIf(() -> FixesConfig.fixBedHeightOverflow)
            .setPhase(Phase.EARLY)),
    ADD_MEMORY_CLEANING_SHUTDOWN_HOOKS(new MixinBuilder()
            .addCommonMixins("memory.MixinMinecraftServer_ShutdownHook")
            .addClientMixins("memory.MixinMinecraft_ShutdownHook")
            .setPhase(Phase.EARLY)),
    FIX_MINECRAFT_SERVER_LEAK(new MixinBuilder()
            .addCommonMixins("memory.MixinMinecraftServer_ClearServerRef")
            .setApplyIf(() -> MemoryConfig.leaks.fixMinecraftServerLeak)
            .setPhase(Phase.EARLY)),
    FIX_WORLD_SERVER_LEAKING_UNLOADED_ENTITIES(new MixinBuilder()
            .addCommonMixins("memory.MixinWorldServerUpdateEntities")
            .setApplyIf(() -> MemoryConfig.leaks.fixWorldServerLeakingUnloadedEntities)
            .setPhase(Phase.EARLY)),
    FIX_SKIN_MANAGER_CLIENT_WORLD_LEAK(new MixinBuilder()
            .addClientMixins("memory.MixinSkinManager$2")
            .setApplyIf(() -> MemoryConfig.leaks.fixSkinManagerLeakingClientWorld)
            .setPhase(Phase.EARLY)),
    FIX_ITEM_RENDERER_ITEM_LEAK(new MixinBuilder()
            .addClientMixins("memory.ItemRendererAccessor")
            .setApplyIf(() -> MemoryConfig.leaks.fixEntityRendererItemRendererLeak)
            .setPhase(Phase.EARLY)),
    FIX_REDSTONE_TORCH_WORLD_LEAK(new MixinBuilder("Fix world leak in redstone torch")
            .addCommonMixins("memory.MixinBlockRedstoneTorch")
            .setApplyIf(() -> MemoryConfig.leaks.fixRedstoneTorchWorldLeak)
            .setPhase(Phase.EARLY)),
    FIX_WORLD_MAP_STORAGE_LEAK(new MixinBuilder()
            .addCommonMixins("memory.WorldAccessor_ClearMapStorage")
            .setApplyIf(() -> MemoryConfig.leaks.fixWorldMapStorageLeak)
            .setPhase(Phase.EARLY)),
    FIX_RENDERERS_WORLD_LEAK(new MixinBuilder()
            .addClientMixins("memory.MixinRenderGlobal_FixWordLeak")
            .setApplyIf(() -> MemoryConfig.leaks.fixRenderersWorldLeak)
            .setPhase(Phase.EARLY)),
    FIX_NETHANDLER_MAPSTORAGE_LEAK(new MixinBuilder()
            .addClientMixins("memory.MixinNetHandlerPlayClient_ClearMapStorage")
            .setApplyIf(() -> MemoryConfig.leaks.fixNetHandlerClientWorldLeak)
            .setPhase(Phase.EARLY)),
    FIX_ENTITY_RENDERER_POINTED_ENTITY_LEAK(new MixinBuilder()
            .addClientMixins("memory.MixinEntityRenderer_ClearPointedEntity")
            .setApplyIf(() -> MemoryConfig.leaks.fixPointedEntityLeak)
            .setPhase(Phase.EARLY)),
    FIX_ENCHANTMENT_HELPER_WORLD_LEAK(new MixinBuilder()
            .addCommonMixins("memory.MixinEnchantmentHelper_FixLeak")
            .setApplyIf(() -> MemoryConfig.leaks.fixEnchantmentHelperLeak)
            .addExcludedMod(TargetedMod.ARCHAICFIX)
            .setPhase(Phase.EARLY)),
    FIX_RENDER_FALLING_BLOCK_WORLD_LEAK(new MixinBuilder()
            .addClientMixins("memory.MixinRenderFallingBlock")
            .setApplyIf(() -> MemoryConfig.leaks.fixRenderFallingBlockLeak)
            .setPhase(Phase.EARLY)),
    FIX_ARROW_WRONG_LIGHTING(new MixinBuilder()
            .addClientMixins("minecraft.render.MixinRendererLivingEntity")
            .setApplyIf(() -> FixesConfig.fixGlStateBugs)
            .setPhase(Phase.EARLY)),
    FIX_RESIZABLE_FULLSCREEN(new MixinBuilder()
            .addClientMixins("minecraft.client.MixinMinecraft_ResizableFullscreen")
            .setApplyIf(() -> FixesConfig.fixResizableFullscreen)
            .setPhase(Phase.EARLY)),
    FIX_UNFOCUSED_FULLSCREEN(new MixinBuilder()
            .addClientMixins("minecraft.client.MixinMinecraft_UnfocusedFullscreen")
            .setApplyIf(() -> FixesConfig.fixUnfocusedFullscreen)
            .addExcludedMod(TargetedMod.ARCHAICFIX)
            .setPhase(Phase.EARLY)),
    FIX_OPTIFINE_CHUNKLOADING_CRASH(new MixinBuilder()
            .setApplyIf(() -> FixesConfig.fixOptifineChunkLoadingCrash)
            .addRequiredMod(TargetedMod.OPTIFINE)
            .addClientMixins(
                    "minecraft.client.MixinGameSettings_FixOFChunkLoading")
            .setPhase(Phase.EARLY)),
    ADD_TOGGLE_DEBUG_MESSAGE(new MixinBuilder("Toggle Debug Message")
            .addClientMixins("minecraft.client.MixinMinecraft_ToggleDebugMessage")
            .setApplyIf(() -> TweaksConfig.addToggleDebugMessage)
            .setPhase(Phase.EARLY)),
    OPTIMIZE_TEXTURE_LOADING(new MixinBuilder()
            .addClientMixins("minecraft.render.MixinTextureUtil")
            .addExcludedMod(TargetedMod.ANGELICA)
            .setApplyIf(() -> SpeedupsConfig.optimizeTextureLoading)
            .setPhase(Phase.EARLY)),
    HIDE_POTION_PARTICLES(new MixinBuilder()
            .addClientMixins("minecraft.entity.MixinEntityLivingBase_HidePotionParticles")
            .setApplyIf(() -> TweaksConfig.hidePotionParticlesFromSelf)
            .setPhase(Phase.EARLY)),
    DIMENSION_MANAGER_DEBUG(new MixinBuilder()
            .addCommonMixins("debug.MixinDimensionManager")
            .setApplyIf(() -> DebugConfig.dimensionManagerDebug)
            .setPhase(Phase.EARLY)),
    OPTIMIZE_TILEENTITY_REMOVAL(new MixinBuilder()
            .addCommonMixins("minecraft.world.MixinWorldUpdateEntities")
            .setApplyIf(() -> SpeedupsConfig.optimizeTileentityRemoval)
            .addExcludedMod(TargetedMod.BUKKIT)
            .setPhase(Phase.EARLY)),
    FIX_POTION_ITERATING(new MixinBuilder()
            .addCommonMixins("minecraft.entity.MixinEntityLivingBase_FixPotionException")
            .setApplyIf(() -> FixesConfig.fixPotionIterating)
            .setPhase(Phase.EARLY)),
    ENHANCE_NIGHT_VISION(new MixinBuilder("Remove the blueish sky tint from night vision")
            .addClientMixins("minecraft.render.MixinEntityRenderer_EnhanceNightVision")
            .setApplyIf(() -> TweaksConfig.enhanceNightVision)
            .setPhase(Phase.EARLY)),
    NIGHT_VISION_FADE(new MixinBuilder()
            .addClientMixins("minecraft.render.MixinEntityRenderer_NightVisionFade")
            .setApplyIf(() -> TweaksConfig.fadeNightVision)
            .setPhase(Phase.EARLY)),
    OPTIMIZE_ASMDATATABLE_INDEX(new MixinBuilder("Optimize ASM DataTable Index")
            .addCommonMixins("fml.MixinASMDataTable")
            .setApplyIf(() -> SpeedupsConfig.optimizeASMDataTable)
            .setPhase(Phase.EARLY)),
    OPTIMIZE_JAR_DISCOVERER(new MixinBuilder("Reduce FML jar discovery regex overhead")
            .addCommonMixins("fml.MixinJarDiscoverer")
            .setApplyIf(() -> SpeedupsConfig.optimizeJarDiscovererRegexOverhead)
            .setPhase(Phase.EARLY)),
    SQUASH_BED_ERROR_MESSAGE(new MixinBuilder()
            .addClientMixins("minecraft.network.MixinNetHandlerPlayClient_SquashBedMessages")
            .setApplyIf(() -> FixesConfig.squashBedErrorMessage)
            .setPhase(Phase.EARLY)),
    CHUNK_SAVE_CME_DEBUG(new MixinBuilder("Add debugging code to Chunk Save CME")
            .addCommonMixins("debug.MixinNBTTagCompound_CheckCME")
            .setApplyIf(() -> DebugConfig.chunkSaveCMEDebug)
            .addExcludedMod(TargetedMod.DRAGONAPI)
            .setPhase(Phase.EARLY)),
    SPEEDUP_NBT_COPY(new MixinBuilder("Speed up NBT copy")
            .addCommonMixins("minecraft.nbt.MixinNBTTagList_FastCopy")
            .setApplyIf(() -> ASMConfig.speedupNBTTagCompoundCopy)
            .addExcludedMod(TargetedMod.BUKKIT)
            .setPhase(Phase.EARLY)),
    STRING_POOLER_NBT_TAG(new MixinBuilder("Pool NBT Strings")
            .addCommonMixins("minecraft.nbt.MixinNBTTagCompound_StringPooler")
            .setApplyIf(() -> TweaksConfig.enableTagCompoundStringPooling)
            .addExcludedMod(TargetedMod.DRAGONAPI)
            .setPhase(Phase.EARLY)),
    STRING_POOLER_NBT_STRING(new MixinBuilder("Pool NBT Strings")
            .addCommonMixins("minecraft.nbt.MixinNBTTagString_StringPooler")
            .setApplyIf(() -> TweaksConfig.enableNBTStringPooling)
            .setPhase(Phase.EARLY)),
    FIX_CHUNK_SAVE_QUEUE(new MixinBuilder("Prevent chunk saves from being stranded during IO task removal")
            .addCommonMixins("minecraft.storage.MixinAnvilChunkLoader_SaveQueue")
            .setApplyIf(() -> FixesConfig.fixChunkSaveQueueRace)
            .setPhase(Phase.EARLY)),
    FIX_CHUNK_LOAD_DURING_SAVE(new MixinBuilder("Prevent loading an outdated chunk from disk while its newer save is being written")
            .addCommonMixins(
                    "minecraft.storage.MixinAnvilChunkLoader_LoadDuringSave",
                    "minecraft.storage.AccessorAnvilChunkLoaderPendingChunk")
            .setApplyIf(() -> FixesConfig.fixChunkLoadDuringSave)
            .setPhase(Phase.EARLY)),
    TRACK_CHUNK_POPULATION_STATE(new MixinBuilder("Track which populations wrote into a chunk, to know when it has all its blocks")
            .addCommonMixins(
                    "minecraft.world.chunk.MixinChunk_PopulationState",
                    "minecraft.world.chunk.MixinChunkProviderServer_PopulationState")
            .setApplyIf(() -> FixesConfig.trackChunkPopulationState)
            .setPhase(Phase.EARLY)),
    SAVE_CHUNK_POPULATION_STATE(new MixinBuilder("Save the population state in the chunk NBT, with ChunkAPI a data manager saves it")
            .addExcludedMod(TargetedMod.CHUNKAPI)
            .addCommonMixins("minecraft.storage.MixinAnvilChunkLoader_PopulationState")
            .setApplyIf(() -> FixesConfig.trackChunkPopulationState)
            .setPhase(Phase.EARLY)),
    TRACK_CHUNK_POPULATION_WRITES(new MixinBuilder("Report writes of populations into chunks that already have all their blocks")
            .addCommonMixins("minecraft.world.chunk.MixinChunk_TrackPopulationWrites")
            .setApplyIf(() -> FixesConfig.trackChunkPopulationState && FixesConfig.trackChunkPopulationWrites)
            .setPhase(Phase.EARLY)),
    THREADED_WORLDDATA_SAVING(new MixinBuilder()
            .addCommonMixins(
                    "minecraft.storage.MixinMapStorage_threadedIO",
                    "minecraft.storage.MixinSaveHandler_threadedIO",
                    "minecraft.server.MixinMinecraftServer_WorldDataSave",
                    "minecraft.command.MixinCommandSaveAll_WorldDataSave",
                    "minecraft.storage.MixinScoreboardSaveData_threadedIO",
                    "minecraft.storage.MixinVillageCollection_threadedIO",
                    "minecraft.storage.MixinMapData_threadedIO",
                    "forge.MixinForgeChunkManager_threadedIO")
            .setApplyIf(() -> TweaksConfig.threadedWorldDataSaving)
            .setPhase(Phase.EARLY)),
    DONT_SLEEP_ON_THREADED_IO(new MixinBuilder("Don't sleep on threaded IO")
            .addCommonMixins("minecraft.storage.MixinThreadedFileIOBase_noSleep")
            .setApplyIf(() -> TweaksConfig.dontSleepOnThreadedIO)
            .addExcludedMod(TargetedMod.BUKKIT)
            .setPhase(Phase.EARLY)),
    OPTIMIZE_MOB_SPAWNING(new MixinBuilder()
            .addCommonMixins(
                    "minecraft.world.MixinSpawnerAnimals_optimizeSpawning",
                    "minecraft.world.MixinSpawnListEntry_optimizeSpawning")
            .setApplyIf(() -> SpeedupsConfig.optimizeMobSpawning)
            .setPhase(Phase.EARLY)),
    OPTIMIZE_MOB_SPAWNING_NULL_VANILLA_MAP(new MixinBuilder("Null out vanilla eligibleChunksForSpawning HashMap")
            .addCommonMixins("minecraft.world.MixinSpawnerAnimals_nullVanillaMap")
            .setApplyIf(() -> SpeedupsConfig.optimizeMobSpawning)
            .addExcludedMod(TargetedMod.BUKKIT)
            .setPhase(Phase.EARLY)),
    SPAWN_CONTEXT(new MixinBuilder("Adds spawn context field to World for spawn reason routing")
            .addCommonMixins("minecraft.world.MixinWorld_SpawnContext")
            .setApplyIf(() -> SpeedupsConfig.optimizeMobSpawning)
            .setPhase(Phase.EARLY)),
    BUKKIT_SPAWN_REASON(new MixinBuilder("Routes spawnEntityInWorld through Bukkit addEntity with spawn reason")
            .addCommonMixins("minecraft.world.MixinWorld_BukkitSpawnReason")
            .setApplyIf(() -> SpeedupsConfig.optimizeMobSpawning)
            .addRequiredMod(TargetedMod.BUKKIT)
            .setPhase(Phase.EARLY)),
    RENDER_DEBUG(new MixinBuilder()
            .addClientMixins("debug.MixinRenderGlobal")
            .setApplyIf(() -> DebugConfig.renderDebug)
            .addExcludedMod(TargetedMod.BUKKIT)
            .setPhase(Phase.EARLY)),
    STATIC_LAN_PORT(new MixinBuilder()
            .addClientMixins("minecraft.server.MixinHttpUtil")
            .setApplyIf(() -> TweaksConfig.enableDefaultLanPort)
            .setPhase(Phase.EARLY)),
    CROSSHAIR_THIRDPERSON(new MixinBuilder("Crosshairs thirdperson")
            .addClientMixins("forge.MixinGuiIngameForge_CrosshairThirdPerson")
            .setApplyIf(() -> TweaksConfig.hideCrosshairInThirdPerson)
            .setPhase(Phase.EARLY)),
    CROSSHAIR_GUI_OPEN(new MixinBuilder("Stops rendering the crosshair when a GUI screen is open")
            .addClientMixins("forge.MixinGuiIngameForge_CrosshairGuiOpen")
            .setApplyIf(() -> TweaksConfig.hideCrosshairInGui)
            .setPhase(Phase.EARLY)),
    DONT_INVERT_CROSSHAIR_COLORS(new MixinBuilder("Don't invert crosshair colors")
            .addClientMixins("forge.MixinGuiIngameForge_CrosshairInvertColors")
            .setApplyIf(() -> TweaksConfig.dontInvertCrosshairColor)
            .setPhase(Phase.EARLY)),
    FIX_HOTBAR_SELECTION_HEIGHT(new MixinBuilder("Draw the full hotbar selection frame")
            .addClientMixins("forge.MixinGuiIngameForge_HotbarSelectionHeight")
            .setApplyIf(() -> FixesConfig.fixHotbarSelectionHeight)
            .setPhase(Phase.EARLY)),
    FIX_MOUNTED_FOOD_BAR(new MixinBuilder()
            .addClientMixins("forge.MixinGuiIngameForge_MountedFood")
            .setApplyIf(() -> FixesConfig.fixMountedFoodBar)
            .setPhase(Phase.EARLY)),
    FIX_OPENGUIHANDLER_WINDOWID(new MixinBuilder("Fix OpenGuiHandler")
            .addCommonMixins("fml.MixinOpenGuiHandler")
            .setApplyIf(() -> FixesConfig.fixForgeOpenGuiHandlerWindowId)
            .setPhase(Phase.EARLY)),
    FIX_KEYBIND_CONFLICTS(new MixinBuilder("Trigger all conflicting keybinds")
            .addClientMixins(
                    "minecraft.client.MixinKeyBinding",
                    "minecraft.client.MixinMinecraft_UpdateKeys")
            .setApplyIf(() -> FixesConfig.triggerAllConflictingKeybindings)
            .addExcludedMod(TargetedMod.MODERNKEYBINDING)
            .setPhase(Phase.EARLY)),
    FIX_KEYBIND_CATEGORY_SORTING(new MixinBuilder("Fix controls menu crash on colliding localized category names")
            .addClientMixins("minecraft.client.MixinKeyBinding_FixComparison")
            .setApplyIf(() -> FixesConfig.fixKeybindCategorySorting)
            .addExcludedMod(TargetedMod.MODERNKEYBINDING)
            .setPhase(Phase.EARLY)),
    REMOVE_SPAWN_MINECART_SOUND(new MixinBuilder("Remove sound when spawning a minecart")
            .addClientMixins("minecraft.client.MixinWorldClient")
            .setApplyIf(() -> TweaksConfig.removeSpawningMinecartSound)
            .setPhase(Phase.EARLY)),
    TEXTFIELD_CTRL_SHORTCUTS(new MixinBuilder("Use CTRL (CMD on MacOS) to copy/select/delete text")
            .addClientMixins("minecraft.gui.MixinGuiTextField")
            .setApplyIf(() -> TweaksConfig.enableTextFieldCtrlShortcuts)
            .setPhase(Phase.EARLY)),
    FIX_FONT_RENDERER_LINEWRAP_RECURSION(new MixinBuilder("Replace recursion with iteration in FontRenderer line wrapping code")
            .addClientMixins("minecraft.render.MixinFontRenderer")
            .setApplyIf(() -> FixesConfig.fixFontRendererLinewrapRecursion)
            .setPhase(Phase.EARLY)),
    FONT_RENDERER_FALLBACK_PREPROCESS(new MixinBuilder("Preprocess text through GTNHLib fallback when Angelica is absent")
            .addClientMixins("minecraft.render.MixinFontRenderer_FallbackPreprocess")
            .setApplyIf(() -> true)
            .setPhase(Phase.EARLY)),
    FONT_RENDERER_FALLBACK_SHADOW(new MixinBuilder("Render drop shadow for text segments with shadow format code when Angelica is absent")
            .addClientMixins("minecraft.render.MixinFontRenderer_FallbackShadow")
            .setApplyIf(() -> true)
            .setPhase(Phase.EARLY)),
    BED_MESSAGE_ABOVE_HOTBAR(new MixinBuilder()
            .addCommonMixins("minecraft.block.MixinBlockBed")
            .setApplyIf(() -> TweaksConfig.bedMessageAboveHotbar)
            .setPhase(Phase.EARLY)),
    // BED_ALWAYS_SETS_SPAWN.addExcludedMod(TargetedMod.ETFURUMREQUIEM) // uncomment when EFR adds this feature
    BED_ALWAYS_SETS_SPAWN(new MixinBuilder("Clicking a bed in a valid dim will always set your spawn immediately")
            .setApplyIf(() -> TweaksConfig.bedAlwaysSetsSpawn)
            .addCommonMixins(
                    "minecraft.block.MixinBlockBed_AlwaysSetsSpawn")
            .setPhase(Phase.EARLY)),
    FIX_PLAYER_SKIN_FETCHING(new MixinBuilder()
            .addClientMixins(
                    "minecraft.render.MixinAbstractClientPlayer",
                    "minecraft.render.MixinThreadDownloadImageData")
            .setApplyIf(() -> FixesConfig.fixPlayerSkinFetching)
            .setPhase(Phase.EARLY)),
    CACHE_LOCAL_PLAYER_SKIN_PROFILE(
            new MixinBuilder("Cache the local player's skin profile properties to disk for offline use")
                    .addClientMixins("minecraft.client.MixinSkinManager_CacheLocalProfile")
                    .setApplyIf(() -> FixesConfig.cacheLocalPlayerSkinProfile)
                    .setPhase(Phase.EARLY)),
    VALIDATE_PACKET_ENCODING_BEFORE_SENDING(new MixinBuilder()
            .addCommonMixins(
                    "minecraft.packets.MixinDataWatcher",
                    "minecraft.packets.MixinS3FPacketCustomPayload_Validation",
                    "fml.MixinNetworkDispatcher_Validation")
            .setApplyIf(() -> FixesConfig.validatePacketEncodingBeforeSending)
            .setPhase(Phase.EARLY)),
    FIX_FLUID_CONTAINER_REGISTRY_KEY(new MixinBuilder("Fix Forge fluid container registry key")
            .addCommonMixins(
                    "forge.FluidContainerRegistryAccessor",
                    "forge.MixinFluidRegistry")
            .setApplyIf(() -> FixesConfig.fixFluidContainerRegistryKey)
            .setPhase(Phase.EARLY)),
    FIX_NBT_ARRAY_SIZE_TRACKING(new MixinBuilder("Count the size of NBT arrays correctly")
            .addCommonMixins("minecraft.nbt.MixinNBTTagArrays_SizeTracking")
            .setApplyIf(() -> FixesConfig.fixNbtArraySizeTracking || FixesConfig.changeMaxNetworkNbtSizeLimit)
            .setPhase(Phase.EARLY)),
    CHANGE_MAX_NETWORK_NBT_SIZE_LIMIT(new MixinBuilder("Modify the maximum NBT size limit as received from network packets")
            .addCommonMixins("minecraft.network.MixinPacketBuffer")
            .setApplyIf(() -> FixesConfig.changeMaxNetworkNbtSizeLimit)
            .setPhase(Phase.EARLY)),
    TRACK_NETWORK_NBT_COMPOUND_SIZE(new MixinBuilder("Count compound overhead in network NBT")
            .addCommonMixins("minecraft.nbt.MixinNBTTagCompound_SizeTracking")
            .setApplyIf(() -> FixesConfig.changeMaxNetworkNbtSizeLimit)
            .addExcludedMod(TargetedMod.DRAGONAPI)
            .setPhase(Phase.EARLY)),
    INCREASE_PACKET_SIZE_LIMIT(new MixinBuilder("Increase the packet size limit from 2MiB to a theoretical maximum of 4GiB")
            .addCommonMixins(
                    "minecraft.network.MixinMessageSerializer2",
                    "minecraft.network.MixinMessageDeserializer2",
                    "minecraft.packets.MixinS3FPacketCustomPayload_LengthLimit")
            .setApplyIf(() -> FixesConfig.increasePacketSizeLimit)
            .setPhase(Phase.EARLY)),
    FIX_XRAY_BLOCK_WITHOUT_COLLISION_AABB(new MixinBuilder("Fix Xray through block without collision boundingBox")
            .addCommonMixins(
                    "minecraft.block.MixinBlock_FixXray",
                    "minecraft.world.MixinWorld_FixXray")
            .setApplyIf(() -> FixesConfig.fixPerspectiveCamera)
            .setPhase(Phase.EARLY)),
    RETURN_CURSOR_STACK(new MixinBuilder("Return cursor stacks and synchronize inventory on container close")
            .addCommonMixins("minecraft.entity.player.MixinEntityPlayerMP_ReturnCursorStack")
            .addClientMixins("minecraft.client.MixinEntityClientPlayerMP_ReturnCursorStack")
            .setPhase(Phase.EARLY)),
    DISABLE_CREATIVE_TAB_ALL_SEARCH(new MixinBuilder("Disable the creative tab with search bar")
            .addClientMixins("minecraft.gui.MixinGuiContainerCreative")
            .setApplyIf(() -> FixesConfig.removeCreativeSearchTab)
            .addRequiredMod(TargetedMod.NOTENOUGHITEMS)
            .addExcludedMod(TargetedMod.ARCHAICFIX)
            .setPhase(Phase.EARLY)),
    CREATIVE_TAB_TITLE_COLOR(new MixinBuilder("Allow creative tab gui title color via localization key")
            .addClientMixins("minecraft.gui.MixinGuiContainerCreative_TabTitle")
            .setApplyIf(() -> TweaksConfig.creativeTabLocalizationOverrides)
            .setPhase(Phase.EARLY)),
    FIX_CHAT_COLOR_WRAPPING(new MixinBuilder("Fix wrapped chat lines missing colors")
            .addClientMixins(
                    "minecraft.chat.MixinGuiNewChat_FixColorWrapping",
                    "minecraft.gui.MixinGuiTextField_FixColorScroll")
            .setApplyIf(() -> FixesConfig.fixChatWrappedColors)
            .setPhase(Phase.EARLY)),
    FIX_TEXTFIELD_SELECTION_REPLACE_LENGTH(new MixinBuilder("Fix text fields cutting off text that replaces a backwards selection")
            .addClientMixins("minecraft.gui.MixinGuiTextField_FixWriteLength")
            .setApplyIf(() -> FixesConfig.fixTextFieldSelectionReplaceLength)
            .setPhase(Phase.EARLY)),
    FIX_COMMAND_FORMATTING_LOSS(new MixinBuilder("Fix /say, /tell, /me losing formatting after first word")
            .addCommonMixins("minecraft.command.MixinCommandBase_JoinArgs")
            .setApplyIf(() -> FixesConfig.fixCommandFormattingLoss)
            .setPhase(Phase.EARLY)),
    FIX_DISCONNECT_SCREEN_LAYOUT(new MixinBuilder("Fix disconnect screen button overlapping long kick messages")
            .addClientMixins("minecraft.gui.MixinGuiDisconnected_FixLayout")
            .setApplyIf(() -> FixesConfig.fixDisconnectScreenLayout)
            .setPhase(Phase.EARLY)),
    COMPACT_CHAT(new MixinBuilder()
            .addClientMixins("minecraft.chat.MixinGuiNewChat_CompactChat")
            .setApplyIf(() -> TweaksConfig.compactChat)
            .setPhase(Phase.EARLY)),
    PERSIST_COMMAND_HISTORY(new MixinBuilder("Sent messages and commands are persisted for each server/local sessions.")
            .addClientMixins("minecraft.chat.MixinMinecraft_PersistCommandHistory")
            .setApplyIf(() -> TweaksConfig.persistCommandHistory)
            .setPhase(Phase.EARLY)),
    NETTY_PATCH(new MixinBuilder("Fix NPE in Netty's Bootstrap class")
            .addClientMixins("netty.MixinBootstrap")
            .setApplyIf(() -> FixesConfig.fixNettyNPE)
            .setPhase(Phase.EARLY)),
    MODERN_PICK_BLOCK(new MixinBuilder("Allows pick block to pull items from your inventory")
            .addClientMixins("forge.MixinForgeHooks_ModernPickBlock")
            .setApplyIf(() -> TweaksConfig.modernPickBlock)
            .setPhase(Phase.EARLY)),
    TESSELATOR_PRESERVE_QUAD_ORDER(new MixinBuilder("Preserve the rendering order of layered quads on terrain pass 1")
            .addClientMixins("minecraft.render.MixinTessellator")
            .setApplyIf(() -> FixesConfig.fixPreserveQuadOrder)
            .setPhase(Phase.EARLY)),
    FIX_FNFE_SERVER_BOOT(new MixinBuilder("Fix printed errors about json files when running a server for the first time")
            .addServerMixins("minecraft.server.MixinUserList")
            .setApplyIf(() -> FixesConfig.fixFileNotFoundExceptionsServerFirstBoot)
            .setPhase(Phase.EARLY)),
    // Always apply, config handled in mixin
    FAST_BLOCK_PLACING(new MixinBuilder("Allows blocks to be placed faster")
            .addClientMixins("minecraft.client.MixinMinecraft_FastBlockPlacing")
            .setPhase(Phase.EARLY)),
    FIX_NEGATIVE_KELVIN(new MixinBuilder("Fix the local temperature can go below absolute zero")
            .addCommonMixins("minecraft.world.MixinBiomeGenBase")
            .setApplyIf(() -> FixesConfig.fixNegativeKelvin)
            .setPhase(Phase.EARLY)),
    SPIGOT_EXTENDED_CHUNKS(new MixinBuilder("Spigot-style extended chunk format to remove the 2MB chunk size limit")
            .addExcludedMod(TargetedMod.BUKKIT)
            .addCommonMixins("minecraft.storage.MixinRegionFile")
            .setApplyIf(() -> FixesConfig.remove2MBChunkLimit)
            .setPhase(Phase.EARLY)),
    SPEEDUP_CHUNK_COMPRESSION(new MixinBuilder("Pooled deflater and batched writes for chunk saving")
            .addCommonMixins(
                    "minecraft.storage.MixinRegionFile_FastChunkCompression",
                    "minecraft.storage.MixinAnvilChunkLoader_FastChunkWrite")
            .setApplyIf(() -> SpeedupsConfig.speedupChunkCompression)
            .setPhase(Phase.EARLY)),
    SPEEDUP_SESSION_LOCK_CHECK(new MixinBuilder("On world save, check session.lock once per tick instead of once per saved chunk")
            .addCommonMixins("minecraft.storage.MixinAnvilChunkLoader_SessionLockCheck")
            .setApplyIf(() -> SpeedupsConfig.speedupSessionLockCheck)
            .setPhase(Phase.EARLY)),
    AUTOSAVE_INTERVAL(new MixinBuilder("Sets the auto save interval in ticks")
            .addCommonMixins("minecraft.server.MixinMinecraftServer_AutoSaveInterval")
            .setApplyIf(() -> TweaksConfig.autoSaveInterval != 900)
            .setPhase(Phase.EARLY)),
    LIGHTER_WATER(new MixinBuilder("Decreases water opacity from 3 to 1, like in modern")
            .addCommonMixins("minecraft.block.MixinBlock_LighterWater")
            .setApplyIf(() -> TweaksConfig.useLighterWater)
            .setPhase(Phase.EARLY)),
    EARLY_CHUNK_TILE_COORDINATE_CHECK(new MixinBuilder("Checks saved TileEntity coordinates earlier to provide a more descriptive error message")
            .addCommonMixins("minecraft.world.chunk.MixinChunk")
            .setApplyIf(() -> FixesConfig.earlyChunkTileCoordinateCheck)
            .setPhase(Phase.EARLY)),
    FIX_DUPLICATE_SOUNDS(new MixinBuilder("Fix duplicate sounds being played when you close a gui while one is playing")
            .addClientMixins("minecraft.client.MixinMinecraft_FixDuplicateSounds")
            .setApplyIf(() -> FixesConfig.fixDuplicateSounds)
            .setPhase(Phase.EARLY)),
    ADD_MOD_ITEM_STATS(new MixinBuilder("Add stats for modded items")
            .addCommonMixins("fml.MixinGameRegistry")
            .addClientMixins("minecraft.stats.MixinStats")
            .setApplyIf(() -> TweaksConfig.addModItemStats)
            .setPhase(Phase.EARLY)),
    ADD_MOD_ENTITY_STATS(new MixinBuilder("Add stats for modded entities")
            .addCommonMixins("minecraft.stats.MixinStatList")
            .addClientMixins(
                    "minecraft.stats.MixinStatsMobsList",
                    "minecraft.stats.MixinStatsBlock",
                    "minecraft.stats.MixinStatsItem")
            .setApplyIf(() -> TweaksConfig.addModEntityStats)
            .setPhase(Phase.EARLY)),
    FIX_SLASH_COMMAND(new MixinBuilder("Fix forge command handler not checking for a / and also not running commands with any case")
            .addClientMixins("minecraft.command.MixinClientCommandHandler_CommandFix")
            .setApplyIf(() -> FixesConfig.fixSlashCommands)
            .setPhase(Phase.EARLY)),
    FIX_CASE_COMMAND(new MixinBuilder("Fix the command handler not allowing you to run commands typed in any case")
            .addCommonMixins("minecraft.command.MixinCommandHandler_CommandFix")
            .setApplyIf(() -> FixesConfig.fixCaseCommands)
            .setPhase(Phase.EARLY)),
    FIX_GAMESETTINGS_OUTOFBOUNDS(new MixinBuilder("Fix array out of bound error in GameSettings menu")
            .addClientMixins("minecraft.client.MixinGameSettings_FixArrayOutOfBounds")
            .setApplyIf(() -> FixesConfig.fixGameSettingsArrayOutOfBounds)
            .addExcludedMod(TargetedMod.LWJGL3IFY)
            .setPhase(Phase.EARLY)),
    LIMIT_RECURSIVE_BLOCK_UPDATE_DEPTH(new MixinBuilder("Limit the number of recursive cascading block updates during world generation to prevent stack overflow crashes")
            .addCommonMixins("minecraft.world.MixinWorldServer_LimitUpdateRecursion")
            .setApplyIf(() -> FixesConfig.limitRecursiveBlockUpdateDepth >= 0)
            .setPhase(Phase.EARLY)),
    FIX_WORLDGEN_LIQUIDS_RECURSION(new MixinBuilder("Prevent recursive spring generation updates")
            .addCommonMixins("minecraft.world.MixinWorldGenLiquids_NoImmediateUpdates")
            .setApplyIf(() -> FixesConfig.fixWorldGenLiquidsRecursion)
            .setPhase(Phase.EARLY)),
    ADD_MOD_CONFIG_SEARCHBAR(new MixinBuilder("Adds a search bar to the mod config GUI")
            .addClientMixins("fml.MixinGuiConfig")
            .setApplyIf(() -> TweaksConfig.addModConfigSearchBar)
            .setPhase(Phase.EARLY)),
    FIX_BUTTON_POS_GUIOPENLINK(new MixinBuilder("Fix the buttons not being centered in the GuiConfirmOpenLink")
            .addClientMixins("minecraft.chat.MixinGuiConfirmOpenLink")
            .setApplyIf(() -> FixesConfig.fixButtonsGuiConfirmOpenLink)
            .setPhase(Phase.EARLY)),
    FIX_CHAT_OPEN_LINK(new MixinBuilder("Fix the vanilla method to open chat links not working for every OS")
            .addClientMixins("minecraft.chat.MixinGuiChat_OpenLinks")
            .setApplyIf(() -> FixesConfig.fixChatOpenLink)
            .setPhase(Phase.EARLY)),
    FIX_NAMETAG_BRIGHTNESS(new MixinBuilder()
            .addClientMixins("minecraft.render.MixinRendererLivingEntity_NametagBrightness")
            .setApplyIf(() -> FixesConfig.fixNametagBrightness)
            .setPhase(Phase.EARLY)),
    FIX_HIT_EFFECT_BRIGHTNESS(new MixinBuilder()
            .addClientMixins("minecraft.render.MixinRendererLivingEntity_HitEffectBrightness")
            .setApplyIf(() -> FixesConfig.fixHitEffectBrightness)
            .setPhase(Phase.EARLY)),
    FIX_BUKKIT_PLAYER_CONTAINER(new MixinBuilder("Fix Bukkit BetterQuesting crash")
            .addRequiredMod(TargetedMod.BUKKIT)
            .addCommonMixins("minecraft.inventory.MixinContainerPlayer")
            .setApplyIf(() -> FixesConfig.fixBukkitBetterQuestingCrash)
            .setPhase(Phase.EARLY)),
    FIX_BUKKIT_FIRE_SPREAD_NPE(new MixinBuilder("Fix vanilla fire spread sometimes causing NPE on thermos")
            .addRequiredMod(TargetedMod.BUKKIT)
            .addCommonMixins("minecraft.block.MixinBlockFireSpread")
            .setApplyIf(() -> FixesConfig.fixFireSpread)
            .setPhase(Phase.EARLY)),
    MEMORY_FIXES_CLIENT(new MixinBuilder()
            .addClientMixins("memory.MixinFMLClientHandler")
            .setApplyIf(() -> MemoryConfig.allocs.clearFMLTextureErrors)
            .setPhase(Phase.EARLY)),
    ASYNC_FML_FILE_LOG(new MixinBuilder("Async FML file log: drain before hard exit")
            .addCommonMixins("fml.MixinFMLCommonHandler_DrainAsyncLog")
            .setApplyIf(() -> !EarlyConfig.noAsyncFmlFileLog)
            .setPhase(Phase.EARLY)),
    FAST_RANDOM(new MixinBuilder("Replaces uses of stdlib Random with a faster one")
            .addCommonMixins(
                    "minecraft.fastload.rand.MixinChunkProviderGenerate",
                    "minecraft.fastload.rand.MixinMapGenBase",
                    "minecraft.fastload.rand.MixinMapGenCaves")
            .setApplyIf(() -> SpeedupsConfig.fastRandom)
            .setPhase(Phase.EARLY)),
    FAST_INT_CACHE(new MixinBuilder("Rewrite internal caching methods to be safer and faster")
            .addCommonMixins(
                    "minecraft.fastload.intcache.MixinCollectOneCache",
                    "minecraft.fastload.intcache.MixinCollectTwoCaches",
                    "minecraft.fastload.intcache.MixinGenLayerEdge",
                    "minecraft.fastload.intcache.MixinIntCache",
                    "minecraft.fastload.intcache.MixinWorldChunkManager")
            .setApplyIf(() -> SpeedupsConfig.fastIntCache)
            .setPhase(Phase.EARLY)),
    NUKE_LONG_BOXING(new MixinBuilder("Remove Long boxing in MapGenStructure")
            .addCommonMixins("minecraft.fastload.MixinMapGenStructure")
            .setApplyIf(() -> SpeedupsConfig.unboxMapGen)
            .setPhase(Phase.EARLY)),
    FAST_BLOCK_LOOKUP(new MixinBuilder("Flat array for Block.getBlockById, bypassing registry dispatch chain")
            .addExcludedMod(TargetedMod.BUKKIT)
            .addCommonMixins("minecraft.fastload.MixinBlock_FastLookup")
            .setApplyIf(() -> SpeedupsConfig.fastBlockLookup)
            .setPhase(Phase.EARLY)),
    SPEEDUP_LEAF_DECAY(new MixinBuilder()
            .addCommonMixins("minecraft.block.MixinBlockLeaves_BFSDecay")
            .setApplyIf(() -> SpeedupsConfig.speedupLeafDecay)
            .setPhase(Phase.EARLY)),
    ASYNC_ICON_LOADING(new MixinBuilder()
            .addClientMixins("minecraft.fastload.MixinTextureMap_AsyncIcons")
            .setApplyIf(() -> SpeedupsConfig.asyncIconLoading)
            .addExcludedMod(TargetedMod.NOTFINE)
            .addExcludedMod(TargetedMod.ANGELICA_LT_2158)
            .setPhase(Phase.EARLY)),
    REMOVE_EXTRA_ICON_LOAD(new MixinBuilder()
            .addClientMixins("minecraft.fastload.MixinTextureMap_RemoveExtraIconLoad")
            .setApplyIf(() -> SpeedupsConfig.removeExtraIconLoad)
            .setPhase(Phase.EARLY)),
    SPEEDUP_BOP_LEAF_DECAY(new MixinBuilder()
            .addCommonMixins(
                    "bfsleafdecay.MixinBlockBOPAppleLeaves",
                    "bfsleafdecay.MixinBlockBOPColorizedLeaves",
                    "bfsleafdecay.MixinBlockBOPLeaves",
                    "bfsleafdecay.MixinBlockBOPPermsimmonLeaves")
            .setApplyIf(() -> SpeedupsConfig.speedupLeafDecay)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),
    SPEEDUP_PAM_NETHER_LEAF_DECAY(new MixinBuilder()
            .addCommonMixins("bfsleafdecay.MixinBlockNetherLeaves")
            .setApplyIf(() -> SpeedupsConfig.speedupLeafDecay)
            .addRequiredMod(TargetedMod.HARVESTTHENETHER)
            .setPhase(Phase.LATE)),
    SPEEDUP_THAUMCRAFT_LEAF_DECAY(new MixinBuilder()
            .addCommonMixins("bfsleafdecay.MixinBlockMagicalLeaves")
            .setApplyIf(() -> SpeedupsConfig.speedupLeafDecay)
            .addRequiredMod(TargetedMod.THAUMCRAFT)
            .setPhase(Phase.LATE)),
    SPEEDUP_WITCHERY_LEAF_DECAY(new MixinBuilder()
            .addCommonMixins("bfsleafdecay.MixinBlockWitchLeaves")
            .setApplyIf(() -> SpeedupsConfig.speedupLeafDecay)
            .addRequiredMod(TargetedMod.WITCHERY)
            .setPhase(Phase.LATE)),
    SPEEDUP_FALLING_BLOCK_TICK(new MixinBuilder("Skip useless falling block tick scheduling")
            .addCommonMixins("minecraft.block.MixinBlockFalling_SkipUselessTick")
            .setApplyIf(() -> SpeedupsConfig.skipUselessFallingBlockTicks)
            .setPhase(Phase.EARLY)),
    SPEEDUP_PENDING_TICK_LOOKUP(new MixinBuilder("Spatial index for pending block updates")
            .addCommonMixins("minecraft.world.MixinWorldServer_PendingTickIndex")
            .setApplyIf(() -> SpeedupsConfig.speedupPendingTickLookup)
            .addExcludedMod(TargetedMod.BUKKIT)
            .setPhase(Phase.EARLY)),
    SPEEDUP_CHUNK_UNLOAD(new MixinBuilder("Optimized chunk unloading with fastutil collections")
            .addCommonMixins("minecraft.fastload.MixinChunkProviderServer_FastUnload")
            .setApplyIf(() -> SpeedupsConfig.speedupChunkUnload)
            .addExcludedMod(TargetedMod.BUKKIT)
            .addExcludedMod(TargetedMod.ULTRAMINE)
            .setPhase(Phase.EARLY)),
    ENTITY_CHUNK_LOAD_GUARD(new MixinBuilder("Prevent entity ticks from triggering chunk generation")
            .addCommonMixins(
                    "minecraft.fastload.MixinChunkProviderServer_EntityGuard",
                    "minecraft.fastload.ServerConfigurationManager_FixTeleporter")
            .setApplyIf(() -> SpeedupsConfig.preventEntityChunkLoading)
            .addExcludedMod(TargetedMod.BUKKIT)
            .setPhase(Phase.EARLY)),
    ENTITY_CHUNK_LOAD_GUARD_BUKKIT(new MixinBuilder("Prevent entity ticks from triggering chunk generation (Bukkit)")
            .addCommonMixins(
                    "minecraft.fastload.MixinChunkProviderServer_EntityGuard_Bukkit",
                    "minecraft.fastload.ServerConfigurationManager_FixTeleporter")
            .setApplyIf(() -> SpeedupsConfig.preventEntityChunkLoading)
            .addRequiredMod(TargetedMod.BUKKIT)
            .setPhase(Phase.EARLY)),
    THROTTLE_CHUNK_GENERATION(new MixinBuilder("Spread chunk generation across ticks to prevent lag spikes")
            .addCommonMixins(
                    "minecraft.fastload.MixinMinecraftServer_TickStart",
                    "minecraft.fastload.MixinChunkProviderServer_DeferPopulation",
                    "minecraft.fastload.MixinPlayerManager_ThrottleChunkGen",
                    "minecraft.fastload.MixinChunk_SendWithoutPopulation",
                    "minecraft.fastload.MixinChunk_KeepPlayersOnUnload")
            .setApplyIf(() -> SpeedupsConfig.throttleChunkGeneration)
            .setPhase(Phase.EARLY)),
    PRIORITIZE_NEARBY_CHUNKS(new MixinBuilder("Send nearby chunks first")
            .addCommonMixins("minecraft.fastload.MixinEntityPlayerMP_ChunkSendOrder")
            .setApplyIf(() -> true)
            .setPhase(Phase.EARLY)),
    FAST_CHUNK_SENDING(new MixinBuilder("Removes hard caps on chunk sending speed")
            .addCommonMixins("minecraft.fastload.MixinEntityPlayerMP")
            .setApplyIf(() -> SpeedupsConfig.fastChunkHandling)
            .setPhase(Phase.EARLY)),
    CANCEL_NONE_SOUNDS(new MixinBuilder("Skips playing empty sounds.")
            .addCommonMixins("minecraft.shutup.MixinWorld")
            .setApplyIf(() -> TweaksConfig.skipEmptySounds)
            .setPhase(Phase.EARLY)),
    HIDE_TEXTURE_ERRORS(new MixinBuilder()
            .addClientMixins("minecraft.shutup.MixinFMLClientHandler")
            .setApplyIf(() -> TweaksConfig.hideTextureErrors)
            .setPhase(Phase.EARLY)),
    FIX_PLAYER_BLOCK_PLACEMENT_DISTANCE_CHECK(new MixinBuilder("Fix wrong block placement distance check")
            .addCommonMixins("minecraft.network.MixinNetHandlePlayServer_FixWrongBlockPlacementCheck")
            .setApplyIf(() -> FixesConfig.fixWrongBlockPlacementDistanceCheck)
            .setPhase(Phase.EARLY)),
    FIX_INSTANT_MINE_GHOST_BLOCKS(new MixinBuilder()
            .addCommonMixins("minecraft.network.MixinNetHandlerPlayServer_FixInstantMineGhostBlock")
            .setApplyIf(() -> FixesConfig.fixInstantMineGhostBlocks)
            .setPhase(Phase.EARLY)),
    VALIDATE_PLAYER_POSITION(new MixinBuilder("Validate player positions")
            .addCommonMixins(
                    "minecraft.network.MixinNetHandlerPlayServer_ValidatePosition",
                    "minecraft.server.MixinServerConfigurationManager_ValidatePosition")
            .setApplyIf(() -> FixesConfig.validatePlayerPosition)
            .setPhase(Phase.EARLY)),
    MOVED_TOO_QUICKLY_THRESHOLD(new MixinBuilder("Override the 'moved too quickly' server-side speed check threshold")
            .addCommonMixins("minecraft.network.MixinNetHandlerPlayServer_DisableMovedTooQuickly")
            .setApplyIf(() -> FixesConfig.movedTooQuicklyThreshold > 100.0D)
            .setPhase(Phase.EARLY)),
    FIX_ITEM_BOUNCING(new MixinBuilder("Fixes items bouncing on stairs and other blocks with odd hitboxes")
            .addCommonMixins("minecraft.entity.MixinEntityItem_BouncingFix")
            .setApplyIf(() -> FixesConfig.fixEntityBouncing)
            .setPhase(Phase.EARLY)),
    FIX_GLASS_BOTTLE_NON_WATER_BLOCKS(new MixinBuilder("Fix Glass Bottles filling with Water from some other Fluid blocks")
            .addCommonMixins("minecraft.item.MixinItemGlassBottle")
            .setApplyIf(() -> FixesConfig.fixGlassBottleWaterFilling)
            .setPhase(Phase.EARLY)),
    VALIDATE_WRITABLE_BOOKS(new MixinBuilder("Validate writable books with the same limits as the book screen")
            .addCommonMixins("minecraft.item.MixinItemWritableBook_Validation")
            .setApplyIf(() -> FixesConfig.validateWritableBooks)
            .setPhase(Phase.EARLY)),
    FIX_IOOBE_RENDER_DISTANCE(new MixinBuilder("Fix out of bounds render distance when Optifine/Angelica is uninstalled")
            .addExcludedMod(TargetedMod.OPTIFINE)
            .addExcludedMod(TargetedMod.ANGELICA)
            .addExcludedMod(TargetedMod.FALSETWEAKS)
            .addExcludedMod(TargetedMod.ARCHAICFIX)
            .addClientMixins(
                    "minecraft.client.MixinGameSettings_ReduceRenderDistance")
            .setApplyIf(() -> FixesConfig.fixVanillaIOOBERenderDistance)
            .setPhase(Phase.EARLY)),
    FIX_ITEM_PHYSICS_LAG(new MixinBuilder("Fix item physics lag when many items are dropped")
            .addCommonMixins("minecraft.world.MixinWorld_FastItemPhysics")
            .setApplyIf(() -> SpeedupsConfig.fastItemEntityPhysics)
            .addExcludedMod(TargetedMod.FALSETWEAKS)
            .setPhase(Phase.EARLY)),
    MERGE_MOB_DROPS(new MixinBuilder()
            .addCommonMixins(
                    "minecraft.entity.MixinEntity_MergeMobDrops",
                    "minecraft.entity.MixinEntityLivingBase_MergeMobDrops",
                    "minecraft.entity.AccessorEntity_ForgeData")
            .setApplyIf(() -> SpeedupsConfig.optimizeMobDrops)
            .setPhase(Phase.EARLY)),
    SPLIT_OVERSIZE_MOB_DROPS(new MixinBuilder()
            .addCommonMixins("minecraft.entity.MixinEntity_SplitOversizedDrops")
            .setApplyIf(() -> FixesConfig.splitOversizeMobDrops)
            .setPhase(Phase.EARLY)),
    CULL_DISTANT_ITEM_FRAME_CONTENTS(new MixinBuilder("Skip rendering distant item frames and their contents")
            .addClientMixins("minecraft.render.MixinRenderItemFrame_CullDistantContents")
            .setApplyIf(() -> SpeedupsConfig.cullDistantItemFrameContents)
            .setPhase(Phase.EARLY)),
    FIX_FENCE_RIGHT_CLICK(new MixinBuilder()
            .addCommonMixins("minecraft.block.MixinBlockFence_RightClick")
            .setApplyIf(() -> FixesConfig.fixFenceRightClick)
            .setPhase(Phase.EARLY)),
    FIX_ENTITY_GRAVITY(new MixinBuilder("Fixes entity having buggy gravity")
            .addClientMixins("minecraft.entity.MixinEntityLivingBase_GravityFix")
            .setApplyIf(() -> FixesConfig.fixEntityGravity)
            .setPhase(Phase.EARLY)),
    BETTER_MOD_LIST(new MixinBuilder()
            .addClientMixins(
                    "fml.MixinGuiModList",
                    "fml.MixinGuiScrollingList",
                    "fml.AccessorGuiScrollingList",
                    "fml.AccessorGuiSlotModList")
            .setApplyIf(() -> TweaksConfig.betterModList)
            .addExcludedMod(TargetedMod.ENDERCORE_WITH_MODLIST)
            .setPhase(Phase.EARLY)),
    SCROLL_LIST_API(new MixinBuilder("Expose GuiScrollingList scroll state through IScrollList")
            .addClientMixins("fml.MixinGuiScrollingList_ScrollList")
            .setApplyIf(() -> TweaksConfig.betterModList || TweaksConfig.fixScrollingLists)
            .setPhase(Phase.EARLY)),
    FIX_SCROLLING_LISTS(new MixinBuilder("Handle scrolling list input in mouse events and anchor scroll bar drag to the pressed point")
            .addClientMixins(
                    "minecraft.gui.MixinGuiScreen_ScrollInput",
                    "minecraft.gui.MixinGuiSlot_ScrollInput",
                    "fml.MixinGuiScrollingList_ScrollInput")
            .setApplyIf(() -> TweaksConfig.fixScrollingLists)
            .setPhase(Phase.EARLY)),
    FIX_ARROW_OWNER(new MixinBuilder("Fix arrow forgetting its owner upon owner reloading (MC-59626) to allow enchantments and HEE charms to work")
            .addCommonMixins("minecraft.entity.MixinEntityArrow")
            .setApplyIf(() -> FixesConfig.fixArrowOwner)
            .setPhase(Phase.EARLY)),
    FIX_EGG_PARTICLE(new MixinBuilder("Use correct egg particles instead of snowball ones (MC-7807)")
            .addClientMixins("minecraft.entity.MixinEntityEgg")
            .setApplyIf(() -> FixesConfig.fixEggParticles)
            .setPhase(Phase.EARLY)),
    FIX_EVENTBUS_MEMORY_LEAK(new MixinBuilder("Fix EventBus keeping object references after unregistering event handlers.")
            .addCommonMixins(
                    "memory.MixinListenerListInst",
                    "memory.MixinEventBus")
            .setApplyIf(() -> MemoryConfig.leaks.fixEventBusMemoryLeak)
            .setPhase(Phase.EARLY)),
    ADD_HUNGER_GAMERULE(new MixinBuilder()
            .addCommonMixins(
                    "minecraft.entity.player.MixinEntityPlayer_HungerRule",
                    "minecraft.entity.player.MixinFoodStats_HungerRule",
                    "minecraft.entity.player.MixinGameRules_HungerRule")
            .setApplyIf(() -> TweaksConfig.hungerGameRule)
            .setPhase(Phase.EARLY)),
    DEBUG_EVENT_REGISTRATION(new MixinBuilder()
            .addCommonMixins("debug.MixinEventBus_DebugRegistration")
            .setApplyIf(() -> HodgepodgeProperties.LOG_EVENT_TIMES)
            .setPhase(Phase.EARLY)),
    DEBUG_DUMP_TEXTURES_SIZES(new MixinBuilder()
            .addClientMixins("debug.MixinDynamicTexture", "debug.MixinTextureAtlasSprite")
            .setApplyIf(() -> HodgepodgeProperties.DEBUG_TEXTURES)
            .setPhase(Phase.EARLY)),
    FIX_HOUSE_CHAR_RENDERING(new MixinBuilder()
            .addClientMixins("minecraft.render.MixinFontRenderer_House")
            .setApplyIf(() -> FixesConfig.fixHouseCharRendering)
            .setPhase(Phase.EARLY)),
    FIX_CHUNK_LOADING_FROM_BLOCK_UPDATES(new MixinBuilder("Prevent block and entity updates from loading unloaded chunks")
            .setPhase(Phase.EARLY)
            .setApplyIf(() -> FixesConfig.preventChunkLoadingFromBlockUpdates)
            .addCommonMixins(
                    "minecraft.chunkloading.MixinWorldServer_PreventChunkLoading",
                    "minecraft.chunkloading.MixinWorld_PreventChunkLoading")),
    REMOVE_INVALID_ENTITES(new MixinBuilder()
            .addCommonMixins("minecraft.world.chunk.MixinChunk_FixInvalidEntity")
            .setApplyIf(() -> FixesConfig.removeInvalidChunkEntites)
            .setPhase(Phase.EARLY)),
    SPEEDUP_TILE_DESCRIPTION_PACKETS(new MixinBuilder("Batch S35PacketUpdateTileEntity Packets")
            .addCommonMixins(
                    "minecraft.tiledescriptions.MixinEntityPlayerMP",
                    "minecraft.tiledescriptions.MixinPlayerInstance",
                    "forge.tiledescriptions.MixinForgeHooks")
            .setApplyIf(() -> SpeedupsConfig.batchDescriptionPacketsMixins)
            .setPhase(Phase.EARLY)),
    SPEEDUP_TILE_DESCRIPTION_PACKETS_NBT(new MixinBuilder("Optimize S35PacketUpdateTileEntity Array Packets")
            .addCommonMixins("minecraft.packets.MixinS35PacketUpdateTileEntity_ByteArray")
            .setApplyIf(() -> SpeedupsConfig.directTileEntityArraySerialization)
            .setPhase(Phase.EARLY)),
    HIDE_DEPRECATED_ID_NOTICE(new MixinBuilder()
            .addClientMixins("minecraft.command.MixinHideDeprecatedIdNotice")
            .setApplyIf(() -> TweaksConfig.hideDeprecatedIdNotice)
            .setPhase(Phase.EARLY)),
    FIX_RAIL_DOUBLE_DROPS(new MixinBuilder()
            .addCommonMixins("minecraft.block.MixinBlockRailBase_FixDoubleDrops")
            .setApplyIf(() -> FixesConfig.fixRailDoubleDrops)
            .setPhase(Phase.EARLY)),
    FIX_DOOR_DOUBLE_DROPS(new MixinBuilder()
            .addCommonMixins("minecraft.block.MixinBlockDoor_FixDoubleDrops")
            .setApplyIf(() -> FixesConfig.fixDoorDoubleDrops)
            .setPhase(Phase.EARLY)),
    FIX_PISTON_OUT_OF_BOUNDS(new MixinBuilder()
            .addCommonMixins("minecraft.block.MixinTileEntityPiston", "minecraft.block.MixinBlockPistonBase", "minecraft.item.MixinItemPiston")
            .setApplyIf(() -> FixesConfig.fixInvalidPistonCrashes)
            .setPhase(Phase.EARLY)),
    IMPROVE_REDSTONE_HITBOX(new MixinBuilder("Add a accurate hitbox to the redstone wire")
            .addClientMixins("minecraft.block.MixinBlockRedstoneWire_Hitbox")
            .setApplyIf(() -> TweaksConfig.improvedRedstoneWireHitbox)
            .setPhase(Phase.EARLY)),
    SHAPED_BLOCK_OUTLINES(new MixinBuilder("Shaped selection outlines and hit areas for vanilla blocks, some collision")
            .addCommonMixins(
                    "minecraft.outlineshapes.MixinBlockAnvil_OutlineShape",
                    "minecraft.outlineshapes.MixinBlockCauldron_OutlineShape",
                    "minecraft.outlineshapes.MixinBlockDragonEgg_OutlineShape",
                    "minecraft.outlineshapes.MixinBlockEndPortalFrame_OutlineShape",
                    "minecraft.outlineshapes.MixinBlockFence_OutlineShape",
                    "minecraft.outlineshapes.MixinBlockHopper_OutlineShape",
                    "minecraft.outlineshapes.MixinBlockStairs_OutlineShape",
                    "minecraft.outlineshapes.MixinBlockWall_OutlineShape",
                    "minecraft.outlineshapes.MixinCollisionShapedBlocks_OutlineShape")
            .setApplyIf(() -> TweaksConfig.shapedBlockOutlines)
            .setPhase(Phase.EARLY)),
    FIX_INSTANT_HAND_ITEM_TEXTURE_SWITCH(new MixinBuilder()
            .addClientMixins("minecraft.render.MixinItemRenderer_FixInstantItemSwitch")
            .setApplyIf(() -> FixesConfig.fixInstantHandItemTextureSwitch)
            .setPhase(Phase.EARLY)),
    SEND_DIFFICULTY_CHANGE_TO_CLIENT(new MixinBuilder("When difficulty updates on the server, inform all clients")
            .addCommonMixins("minecraft.server.MixinMinecraftServer_UpdateClientDifficulty")
            .setApplyIf(() -> FixesConfig.updateClientDifficultyOnServer)
            .setPhase(Phase.EARLY)),
    MAINTAIN_SLIME_HEALTH(new MixinBuilder("Prevent slimes from resetting to max health when loaded from NBT")
            .setApplyIf(() -> FixesConfig.maintainSlimeHealth)
            .addCommonMixins("minecraft.entity.MixinEntitySlime_MaintainHealth")
            .setPhase(Phase.EARLY)),
    EAT_FOOD_IN_CREATIVE(new MixinBuilder("Allow players to eat food in Creative")
            .addCommonMixins("minecraft.entity.player.MixinEntityPlayer_EatInCreative", "minecraft.item.MixinItemFood_DontConsumeCreative")
            .setApplyIf(() -> TweaksConfig.allowEatingFoodInCreative)
            .setPhase(Phase.EARLY)),
    HIDE_VOID_FOG(new MixinBuilder()
            .addClientMixins("minecraft.world.MixinWorldType_VoidParticles")
            .setApplyIf(() -> TweaksConfig.disableVoidFog != 0)
            .setPhase(Phase.EARLY)),
    ANVIL_MAX_LEVEL(new MixinBuilder()
            .addCommonMixins("minecraft.inventory.MixinContainerRepair_MaxAnvilCost")
            .addClientMixins("minecraft.gui.MixinGuiRepair_MaxAnvilCost")
            .setApplyIf(() -> TweaksConfig.anvilMaxLevel != 40)
            .setPhase(Phase.EARLY)),
    PREVENT_MOUSE_CENTERING_ON_ESC_IN_GUIS(new MixinBuilder("Prevent moving mouse cursor to the center when pressing Esc in GUIs")
            .addClientMixins("minecraft.gui.MixinGuiScreen_PreventDoubleMouseGrabbing")
            .setApplyIf(() -> FixesConfig.preventMouseCenteringOnEscInGUIs)
            .setPhase(Phase.EARLY)),
    CLEAR_STALE_LOADING_SCREEN_INPUT(new MixinBuilder("Clear stale clicks made on the loading screen and prevent them from firing in the main menu")
            .addClientMixins("minecraft.client.MixinMinecraft_ClearStaleLoadingScreenInput")
            .setApplyIf(() -> FixesConfig.clearStaleLoadingScreenInput)
            .setPhase(Phase.EARLY)),
    FIX_BREAKING_SPECIAL_ARMOR_WITH_THORNS_ENCHANTMENT(new MixinBuilder("Fix breaking electric and other special armor when Thorns enchantment is applied")
            .addCommonMixins("minecraft.item.MixinEnchantmentThorns_FixBreakingSpecialArmor")
            .setApplyIf(() -> FixesConfig.fixBreakingSpecialArmorWithThornsEnchantment)
            .setPhase(Phase.EARLY)),
    FIX_BREAKING_SPECIAL_ARMOR_ON_BLOCK_FALL(new MixinBuilder("Fix breaking electric and other special armor helmet when a block falls on your head")
            .addCommonMixins("minecraft.entity.MixinEntityLivingBase_FixBreakingSpecialArmor")
            .setApplyIf(() -> FixesConfig.fixBreakingSpecialArmorHelmetOnBlockFall)
            .setPhase(Phase.EARLY)),
    FIX_SAVE_FILE_WRITTEN_TO_EXIST_DIRECTORY(new MixinBuilder()
            .addClientMixins("minecraft.gui.MixinGuiCreateWorld_NotWriteToExistDir")
            .setApplyIf(() -> FixesConfig.fixSaveFileWrittenToExistingDirectory)
            .setPhase(Phase.EARLY)),
    FIX_FLAT_WORLD_LAYER_MISSING_ITEM_BLOCK_CRASH(new MixinBuilder()
            .addClientMixins("minecraft.gui.MixinGuiCreateFlatWorld_FixItemCrash")
            .setApplyIf(() -> FixesConfig.fixFlatWorldLayerMissingItemBlockCrash)
            .setPhase(Phase.EARLY)),
    FIX_FAKE_PLAYER_CHAT_CRASH(new MixinBuilder()
            .addCommonMixins("forge.MixinFakePlayer")
            .setApplyIf(() -> FixesConfig.fixFakePlayerChatCrash)
            .setPhase(Phase.EARLY)),
    OPTIMIZE_WAVEFRONT_OBJECT_MODEL_LOADING(new MixinBuilder("Reduce regex overhead when loading object models")
            .addClientMixins("forge.MixinWavefrontObject_OptimizeModelLoading")
            .setApplyIf(() -> SpeedupsConfig.optimizeWavefrontObjectModelLoading)
            .setPhase(Phase.EARLY)),
    CACHE_ADVANCED_MODEL_LOADER(new MixinBuilder()
            .addClientMixins("forge.MixinAdvancedModelLoader_CacheModels")
            .setApplyIf(() -> MemoryConfig.allocs.cacheAdvancedModels)
            .setPhase(Phase.EARLY)),
    FIX_FORGE_PLAYER_LEAK(new MixinBuilder()
            .addCommonMixins("memory.MixinFakePlayerFactory_FixLeak")
            .setApplyIf(() -> MemoryConfig.leaks.fixForgePlayerFactoryLeak)
            .setPhase(Phase.EARLY)),
    INTERN_ASMDATATABLE_STRINGS(new MixinBuilder()
            .addCommonMixins(
                    "fml.MixinEnumHolder_Intern",
                    "fml.MixinModAnnotation_Intern",
                    "fml.MixinASMData_Intern")
            .setApplyIf(() -> MemoryConfig.allocs.deduplicateASMDataTableStrings)
            .setPhase(Phase.EARLY)),
    INTERN_RESOURCE_LOCATION_DOMAIN(new MixinBuilder()
            .addClientMixins("memory.MixinResourceLocation_Intern")
            .setApplyIf(() -> MemoryConfig.allocs.internResourceLocationDomain)
            .setPhase(Phase.EARLY)),
    INTERN_UNIQUE_IDENTIFIER_MODID(new MixinBuilder()
            .addClientMixins("fml.MixinUniqueIdentifier_Intern")
            .setApplyIf(() -> MemoryConfig.allocs.internUniqueIdentifierModid)
            .setPhase(Phase.EARLY)),
    FIX_MULTIPLE_ENCHANT_GLINT(new MixinBuilder()
            .addClientMixins("minecraft.render.MixinItem_EnchantGlint")
            .setApplyIf(() -> FixesConfig.fixMultipleEnchantGlint)
            .setPhase(Phase.EARLY)),
    CLIP_PLAYER_IN_INVENTORY(new MixinBuilder()
            .addClientMixins("minecraft.gui.MixinGuiInventory_ClipPlayer", "minecraft.gui.MixinGuiContainerCreative_ClipPlayer", "minecraft.gui.MixinGuiScreenHorseInventory_ClipPlayer")
            .setApplyIf(() -> FixesConfig.clipPlayerRenderInGuis)
            .setPhase(Phase.EARLY)),
    MOVE_INVENTORY_CRAFTING_GRID(new MixinBuilder("Moves the player inventory crafting grid and uses a new inventory texture")
            .addClientMixins("minecraft.gui.MixinGuiInventory_MoveCraftingGrid", "minecraft.inventory.MixinContainerPlayer_MoveCraftingGrid")
            .setApplyIf(() -> TweaksConfig.moveInventoryCraftingGrid)
            .setPhase(Phase.EARLY)),
    FIX_NEGATIVE_LOOTING_CRASH(new MixinBuilder()
            .addCommonMixins("minecraft.crashfixes.MixinEnchantmentHelper")
            .setApplyIf(() -> FixesConfig.minLootingIsZero)
            .setPhase(Phase.EARLY)),
    FIX_VILLAGER_TRADING_DESYNC(new MixinBuilder("Fix Villagers only updating out-of-stock state after reopening GUI")
            .addCommonMixins(
                    "minecraft.villager.AccessorMerchantRecipe",
                    "minecraft.villager.MixinMerchantRecipeList_WritePacketData")
            .addClientMixins(
                    "minecraft.villager.MixinMerchantRecipeList_ReadPacketData",
                    "minecraft.villager.MixinNpcMerchant")
            .setApplyIf(() -> FixesConfig.fixVillagerTradingDesync)
            .setPhase(Phase.EARLY)),
    FIX_UNDEAD_FIRE_FLICKER(new MixinBuilder("Fix undead entities flickering with fire when exposed to the sun while immune to fire")
            .addCommonMixins("minecraft.entity.MixinEntityUndead_SunFireImmunity")
            .setApplyIf(() -> FixesConfig.preventFireImmuneUndeadFlicker)
            .setPhase(Phase.EARLY)),
    FIX_ITEM_FRAME_DUPE(new MixinBuilder("Fix vanilla item frame duplication.")
            .addCommonMixins("minecraft.entity.MixinEntityItemFrame_FixDupe")
            .setApplyIf(() -> FixesConfig.fixItemFrameDupe)
            .setPhase(Phase.EARLY)),
    REMOVE_EMPTY_STACKS(new MixinBuilder("Remove stacks with a size of 0 or less from the player inventory")
            .addCommonMixins(
                    "minecraft.network.MixinNetHandlerPlayServer_RemoveEmptyStacks",
                    "minecraft.entity.MixinEntityItemFrame_RejectEmptyStacks")
            .setApplyIf(() -> FixesConfig.removeEmptyStacks)
            .setPhase(Phase.EARLY)),
    FIX_DEAD_ITEM_PICKUP(new MixinBuilder("Prevent players from picking up item entities that are already removed")
            .addCommonMixins("minecraft.entity.MixinEntityItem_SkipDeadPickup")
            .setApplyIf(() -> FixesConfig.fixDeadItemPickup)
            .setPhase(Phase.EARLY)),
    FIX_ENTITY_NAME_LOCALIZATION(new MixinBuilder()
            .addCommonMixins(
                    "minecraft.entity.MixinEntity_TranslateNameComponent",
                    "minecraft.entity.MixinEntityHorse_ChatComponentName",
                    "minecraft.entity.MixinEntityItem_ChatComponentName",
                    "minecraft.entity.MixinEntityLiving_ChatComponentName",
                    "minecraft.entity.MixinEntityMinecart_ChatComponentName",
                    "minecraft.entity.MixinEntityOcelot_ChatComponentName")
            .setApplyIf(() -> FixesConfig.entityNameLocalization)
            .setPhase(Phase.EARLY)),
    WITHER_SKELETON_CUSTOM_NAME(new MixinBuilder()
            .addCommonMixins("minecraft.entity.MixinEntitySkeleton_CustomWitherName")
            .setApplyIf(() -> FixesConfig.witherSkeletonSpecialName)
            .setPhase(Phase.EARLY)),
    FML_QUERY_SCREEN_FPS(new MixinBuilder()
            .addClientMixins("minecraft.client.MixinMinecraft_FMLQueryFPS")
            .setApplyIf(() -> FixesConfig.raiseMissingItemsFPS)
            .setPhase(Phase.EARLY)),
    FIX_BLOCK_HIT_DELAY(new MixinBuilder()
            .addClientMixins("minecraft.client.MixinPlayerControllerMP_BlockHitDelay")
            .setApplyIf(() -> FixesConfig.fixBlockHitDelay)
            .setPhase(Phase.EARLY)),
    OPTIMIZE_RESOURCE_PACK_PATH(new MixinBuilder("Avoid String.format overhead when resolving resource pack paths")
            .addClientMixins("minecraft.client.MixinAbstractResourcePack")
            .setApplyIf(() -> SpeedupsConfig.optimizeResourcePackPath)
            .setPhase(Phase.EARLY)),
    FURNACE_SAVE_ITEM_BURN_TIME_TO_NBT(new MixinBuilder()
            .addCommonMixins("minecraft.block.MixinFurnaceSaveItemBurnTimeToNBT")
            .setApplyIf(() -> FixesConfig.furnaceSaveItemBurnTimeToNBT)
            .setPhase(Phase.EARLY)),
    DISABLE_PARTICLE_COLLISIONS(new MixinBuilder("Disable collisions for all EntityFX particles for performance")
            .addClientMixins("minecraft.MixinEntityFX_DisableCollisions")
            .setApplyIf(() -> TweaksConfig.disableParticleCollisions)
            .setPhase(Phase.EARLY)),
    TRACK_INCOMING_PACKETS(new MixinBuilder("Track incoming packets for /packetstats")
            .addClientMixins("debug.MixinNetworkManager_TrackIncomingPackets")
            .setApplyIf(() -> DebugConfig.trackIncomingPackets)
            .setPhase(Phase.EARLY)),
    CHANGE_RECEIVED_PACKET_COUNT_LIMIT_TO_TIME_LIMIT(new MixinBuilder("Change received packet count limit to time limit")
            .addClientMixins("minecraft.packets.MixinNetworkManager_ReceivedProcessingLimit")
            .setApplyIf(() -> FixesConfig.changeReceivedPacketCountLimitToTimeLimit)
            .setPhase(Phase.EARLY)),
    DROP_SINGLE_XP_ORB(new MixinBuilder("Always drop a single xp orb instead of subdividing into multiple")
            .addCommonMixins("minecraft.entity.MixinEntityXPOrb_DropSingleOrb")
            .setApplyIf(() -> TweaksConfig.dropSingleXpOrb)
            .setPhase(Phase.EARLY)),
    // endregion

    // region Ic2 adjustments
    FIX_TESR_LEAK(new MixinBuilder()
            .addClientMixins("ic2.leaks.MixinOverlayTesr")
            .setApplyIf(() -> MemoryConfig.leaks.fixIC2TESRleak)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    IC2_UNPROTECTED_GET_BLOCK_FIX(new MixinBuilder("IC2 Kinetic Fix")
            .addCommonMixins("ic2.MixinIc2WaterKinetic")
            .setApplyIf(() -> FixesConfig.fixIc2UnprotectedGetBlock)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.EARLY)),
    IC2_DIRECT_INV_ACCESS(new MixinBuilder("IC2 Direct Inventory Access Fix")
            .addCommonMixins(
                    "ic2.MixinItemCropSeed",
                    "ic2.MixinTileEntityCrop")
            .setApplyIf(() -> FixesConfig.fixIc2DirectInventoryAccess)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.EARLY)),
    IC2_NIGHT_VISION_NANO(new MixinBuilder("IC2 Nightvision Fix")
            .addCommonMixins(
                    "ic2.MixinIc2NanoSuitNightVision",
                    "ic2.MixinIc2QuantumSuitNightVision",
                    "ic2.MixinIc2NightVisionGoggles")
            .setApplyIf(() -> FixesConfig.fixIc2Nightvision)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.EARLY)),
    IC2_REACTOR_DUPE(new MixinBuilder("IC2 Reactor Dupe Fix")
            .addCommonMixins(
                    "ic2.MixinTileEntityReactorChamberElectricNoDupe",
                    "ic2.MixinTileEntityNuclearReactorElectric_RefreshChambers")
            .setApplyIf(() -> FixesConfig.fixIc2ReactorDupe)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.EARLY)),
    IC2_REACTOR_INVENTORY_SPEEDUP(new MixinBuilder("IC2 Reactor Inventory Speedup Fix")
            .addCommonMixins("ic2.MixinTileEntityReactorChamberElectricInvSpeedup")
            .setApplyIf(() -> FixesConfig.optimizeIc2ReactorInventoryAccess)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.EARLY)),
    HIDE_IC2_REACTOR_COOLANT_SLOTS(new MixinBuilder("IC2 Reactory Fix")
            .addCommonMixins("ic2.MixinTileEntityNuclearReactorElectric")
            .setApplyIf(() -> TweaksConfig.hideIc2ReactorSlots)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.EARLY)),
    IC2_FLUID_CONTAINER_TOOLTIP(new MixinBuilder("IC2 Fluid Container Tooltip Fix")
            .addCommonMixins("ic2.MixinItemIC2FluidContainer")
            .setApplyIf(() -> TweaksConfig.displayIc2FluidLocalizedName)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.EARLY)),
    IC2_RESOURCE_PACK_TRANSLATION_FIX(new MixinBuilder()
            .addClientMixins(
                    "fml.MixinLanguageRegistry",
                    "fml.MixinFMLClientHandler",
                    "ic2.MixinLocalization")
            .setApplyIf(() -> FixesConfig.fixIc2ResourcePackTranslation)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.EARLY)),
    LOCALIZE_IC2_NEI_TITLES(new MixinBuilder("Localize IC2 NEI recipe handler titles")
            .addClientMixins("ic2.MixinIc2NeiHandlerTitles")
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    IC2_HOVER_MODE_FIX(new MixinBuilder()
            .addCommonMixins("ic2.MixinIc2QuantumSuitHoverMode")
            .setApplyIf(() -> FixesConfig.fixIc2HoverMode)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    IC2_ARMOR_LAG_FIX(new MixinBuilder()
            .addCommonMixins(
                    "ic2.MixinElectricItemManager",
                    "ic2.MixinIC2ArmorHazmat",
                    "ic2.MixinIC2ArmorJetpack",
                    "ic2.MixinIC2ArmorNanoSuit",
                    "ic2.MixinIC2ArmorNightvisionGoggles",
                    "ic2.MixinIC2ArmorQuantumSuit",
                    "ic2.MixinIC2ArmorSolarHelmet",
                    "ic2.MixinIC2ArmorStaticBoots")
            .setApplyIf(() -> FixesConfig.fixIc2ArmorLag)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    IC2_CROP_TRAMPLING_FIX(new MixinBuilder()
            .addCommonMixins("ic2.MixinIC2TileEntityCrop")
            .setApplyIf(() -> FixesConfig.fixIc2CropTrampling)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    IC2_SYNC_REACTORS(new MixinBuilder("Synchronize IC2 reactors for more consistent operation")
            .addCommonMixins(
                    "ic2.sync.MixinTEReactorChamber",
                    "ic2.sync.MixinTEReactor")
            .setApplyIf(() -> TweaksConfig.synchronizeIC2Reactors)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    IC2_CELL(new MixinBuilder("No IC2 Cell Consumption in tanks")
            .addCommonMixins("ic2.MixinIC2ItemCell")
            .setApplyIf(() -> TweaksConfig.ic2CellWithContainer)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    IC2_SPEEDUP_REACTOR_SIZE_COMPUTATION(new MixinBuilder()
            .addCommonMixins(
                    "ic2.MixinTEReactorCacheReactorSize",
                    "ic2.MixinDirection_Memory")
            .setApplyIf(() -> SpeedupsConfig.speedupIC2ReactorSize)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    IC2_KEYBINDS_ACTIVATE_IN_GUI_FIX(new MixinBuilder("Prevent Industrialcraft keybinds from activating in GUIs")
            .addClientMixins("ic2.MixinKeyboardClient_sendKeyUpdate")
            .setApplyIf(() -> FixesConfig.fixIc2KeybindsInGuis)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    IC2_FIX_REACTOR_BLOCK_WORLD_LEAK(new MixinBuilder()
            .addCommonMixins("ic2.MixinBlockReactorChamber_FixLeak")
            .setApplyIf(() -> MemoryConfig.leaks.fixIC2BlockReactorLeak)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    IC2_KEYBINDS_IGNORE_KEY_STATE(new MixinBuilder("Fix IC2 keybinds using hardware key state instead of KeyBinding state")
            .addClientMixins("ic2.MixinKeyboardClient_sendKeyUpdate_isKeyDown")
            .setApplyIf(() -> FixesConfig.fixIc2KeybindsIgnoreKeyState)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    IC2_TIN_CAN(new MixinBuilder("Fix IC2 filled tin cans not running logic on both client and server")
            .addCommonMixins("ic2.MixinIc2TinCan")
            .setApplyIf(() -> FixesConfig.fixIc2TinCan)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    IC2_RUBBER_SAPLING_BONEMEAL_FIX(new MixinBuilder("Prevent IC2 rubber saplings from consuming bone meal twice")
            .addCommonMixins("ic2.MixinBlockRubSapling")
            .setApplyIf(() -> FixesConfig.fixIc2RubberSaplingBonemeal)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    IC2_EID_COMPAT(new MixinBuilder("Fix EndlessIds incompatibility with IC2")
            .addCommonMixins("ic2.MixinIC2TileEntityTerra_EIDCompat")
            .setApplyIf(() -> FixesConfig.fixIc2Eid)
            .addRequiredMod(TargetedMod.IC2)
            .addRequiredMod(TargetedMod.ENDLESSIDS)
            .setPhase(Phase.LATE)),
    // endregion


    // Disable update checkers
    COFH_CORE_UPDATE_CHECK(new MixinBuilder("Yeet COFH Core Update Check")
            .addCommonMixins("cofhcore.MixinCoFHCoreUpdateCheck")
            .setApplyIf(() -> FixesConfig.removeUpdateChecks)
            .addRequiredMod(TargetedMod.COFH_CORE)
            .setPhase(Phase.EARLY)),
    BIBLIOCRAFT_UPDATE_CHECK(new MixinBuilder("Yeet Bibliocraft Update Check")
            .addClientMixins("bibliocraft.MixinVersionCheck")
            .setApplyIf(() -> FixesConfig.removeUpdateChecks)
            .addRequiredMod(TargetedMod.BIBLIOCRAFT)
            .setPhase(Phase.LATE)),
    DAMAGE_INDICATORS_UPDATE_CHECK(new MixinBuilder("Yeet Damage Indicators Update Check")
            .addClientMixins("damageindicators.MixinDIClientProxy")
            .setApplyIf(() -> FixesConfig.removeUpdateChecks)
            .addRequiredMod(TargetedMod.DAMAGE_INDICATORS)
            .setPhase(Phase.LATE)),

    // COFH
    COFH_REMOVE_TE_CACHE(new MixinBuilder("Remove CoFH tile entity cache")
            .addCommonMixins("minecraft.world.MixinWorld_CoFH_TE_Cache")
            .setApplyIf(() -> ASMConfig.cofhWorldTransformer)
            .addRequiredMod(TargetedMod.COFH_CORE)
            .setPhase(Phase.EARLY)),
    FIX_ORE_DICT_NPE(new MixinBuilder("Fix NPE in OreDictionaryArbiter")
            .addCommonMixins("cofhcore.MixinOreDictionaryArbiter")
            .addRequiredMod(TargetedMod.COFH_CORE)
            .setApplyIf(() -> FixesConfig.fixCofhOreDictNPE)
            .setPhase(Phase.EARLY)),
    FIX_ORE_DICT_CME(new MixinBuilder("Fix race condition in CoFH oredict")
            .addClientMixins("cofhcore.MixinFMLEventHandler")
            .addRequiredMod(TargetedMod.COFH_CORE)
            .setApplyIf(() -> FixesConfig.fixCofhOreDictCME)
            .setPhase(Phase.EARLY)),
    COFH_IMPROVE_BREAKBLOCK(new MixinBuilder("Improve CoFH breakBlock method to support mods")
            .addClientMixins("cofhcore.MixinBlockHelper")
            .addRequiredMod(TargetedMod.COFH_CORE)
            .setApplyIf(() -> TweaksConfig.improveCofhBreakBlock)
            .setPhase(Phase.EARLY)),
    MFR_FIX_COFH_VALIDATE(new MixinBuilder("Remove CoFH TE cache usage from MFR")
            .addCommonMixins(
                    "minefactoryreloaded.MixinTileEntityBase",
                    "minefactoryreloaded.MixinTileEntityRedNetCable")
            .addRequiredMod(TargetedMod.MINEFACTORY_RELOADED)
            .setApplyIf(() -> ASMConfig.cofhWorldTransformer)
            .setPhase(Phase.LATE)),
    TE_FIX_COFH_VALIDATE(new MixinBuilder("Remove CoFH TE cache usage from TE")
            .addCommonMixins("thermalexpansion.MixinTileInventoryTileLightFalse")
            .addRequiredMod(TargetedMod.THERMALEXPANSION)
            .setApplyIf(() -> ASMConfig.cofhWorldTransformer)
            .setPhase(Phase.LATE)),
    COFH_NULL_SMART_BYTE_ARRAY(new MixinBuilder("Fix NBTTagSmartByteArray sending null to NBTTagByteArray causing NPE when saving chunks")
            .addCommonMixins("cofhcore.MixinNBTTagSmartByteArray")
            .addRequiredMod(TargetedMod.COFH_CORE)
            .setApplyIf(() -> FixesConfig.fixCofhNullByteArray)
            .setPhase(Phase.EARLY)),
    COFH_COMMAND_TPX_FIX(new MixinBuilder("Fix logic of /cofh tpx")
            .addCommonMixins("cofhcore.MixinCoFHCommandTpxFix")
            .setApplyIf(() -> FixesConfig.fixCofhTpxCommand)
            .addRequiredMod(TargetedMod.COFH_CORE)
            .setPhase(Phase.EARLY)),
    COFH_FRIENDS_LIST_FIX(new MixinBuilder("Improve handling of CoFH's friends list")
            .addCommonMixins("cofhcore.MixinPacketSocial")
            .setApplyIf(() -> FixesConfig.fixCofhFriendsList)
            .addRequiredMod(TargetedMod.COFH_CORE)
            .setPhase(Phase.EARLY)),

    // Various Exploits/Fixes
    GC_TIME_COMMAND_FIX(new MixinBuilder("GC Time Fix")
            .addCommonMixins("minecraft.command.MixinTimeCommandGalacticraftFix")
            .setApplyIf(() -> FixesConfig.fixTimeCommandWithGC)
            .addRequiredMod(TargetedMod.GALACTICRAFT_CORE)
            .setPhase(Phase.EARLY)),

    // Unbind Keybinds by default
    UNBIND_KEYS_COFH(new MixinBuilder("Unbind COFH Core keybinds")
            .addClientMixins("cofhcore.MixinProxyClient")
            .setApplyIf(() -> TweaksConfig.unbindKeybindsByDefault)
            .addRequiredMod(TargetedMod.COFH_CORE)
            .setPhase(Phase.EARLY)),

    // Chunk generation/population
    DISABLE_CHUNK_TERRAIN_GENERATION(new MixinBuilder()
            .addCommonMixins("minecraft.world.chunk.MixinChunkProviderServer_DisableTerrain")
            .setApplyIf(() -> TweaksConfig.disableChunkTerrainGeneration)
            .addExcludedMod(TargetedMod.ENDLESSIDS)
            .setPhase(Phase.EARLY)),
    DISABLE_CHUNK_TERRAIN_GENERATION_ENDLESS_IDS(new MixinBuilder()
            .addCommonMixins("minecraft.world.chunk.MixinChunkProviderServer_DisableTerrain_EndlessIDs")
            .setApplyIf(() -> TweaksConfig.disableChunkTerrainGeneration)
            .addRequiredMod(TargetedMod.ENDLESSIDS)
            .setPhase(Phase.EARLY)),
    DISABLE_WORLD_TYPE_CHUNK_POPULATION(new MixinBuilder("Disable chunk population tied to chunk generation (ores/structure)")
            .addCommonMixins("minecraft.world.chunk.MixinChunkProviderServer_DisablePopulation")
            .setApplyIf(() -> TweaksConfig.disableWorldTypeChunkPopulation)
            .setPhase(Phase.EARLY)),
    DISABLE_MODDED_CHUNK_POPULATION(new MixinBuilder("Disable all other mod chunk population (e.g. Natura clouds")
            .addCommonMixins("minecraft.world.chunk.MixinChunkProviderServer_DisableModGeneration")
            .setApplyIf(() -> TweaksConfig.disableModdedChunkPopulation)
            .setPhase(Phase.EARLY)),
    DISABLE_EXTREME_HILLS_EMERALD_ORE(new MixinBuilder("Disable emerald ore generation in Extreme Hills")
            .addCommonMixins("minecraft.world.MixinBiomeGenHills_DisableEmeraldOre")
            .setApplyIf(() -> TweaksConfig.disableExtremeHillsEmeraldOre)
            .setPhase(Phase.EARLY)),

    // Railcraft Anchors
    WAKE_ANCHORS_ON_LOGIN(new MixinBuilder("Wake passive anchors on login")
            .addCommonMixins(
                    "railcraft.MixinTileAnchorPassive",
                    "railcraft.MixinTileAnchorPersonal")
            .setApplyIf(() -> TweaksConfig.installAnchorAlarm)
            .addRequiredMod(TargetedMod.RAILCRAFT)
            .setPhase(Phase.LATE)),

    // Hunger overhaul
    HUNGER_OVERHAUL_LOW_STAT_EFFECT(new MixinBuilder("Patch unintended low stat effects")
            .addCommonMixins("hungeroverhaul.MixinHungerOverhaulLowStatEffect")
            .setApplyIf(() -> FixesConfig.fixHungerOverhaul)
            .addRequiredMod(TargetedMod.HUNGER_OVERHAUL)
            .setPhase(Phase.LATE)),
    HUNGER_OVERHAUL_REGEN(new MixinBuilder("Patch Regen")
            .addCommonMixins("hungeroverhaul.MixinHungerOverhaulHealthRegen")
            .setApplyIf(() -> FixesConfig.fixHungerOverhaul)
            .addRequiredMod(TargetedMod.HUNGER_OVERHAUL)
            .setPhase(Phase.LATE)),
    HUNGER_OVERHAUL_0_HUNGER(new MixinBuilder("Fix some items restore 0 hunger")
            .addCommonMixins("hungeroverhaul.MixinHungerOverhaulModuleHarvestCraft")
            .setApplyIf(() -> FixesConfig.fixHungerOverhaulRestore0Hunger)
            .addRequiredMod(TargetedMod.HUNGER_OVERHAUL)
            .addRequiredMod(TargetedMod.HARVESTCRAFT)
            .setPhase(Phase.LATE)),

    // Thaumcraft
    SPEEDUP_GET_INFUSION_RECIPES(new MixinBuilder()
            .addCommonMixins("thaumcraft.MixinThaumcraftApi_SpeedupGetInfusionRecipe")
            .setApplyIf(() -> SpeedupsConfig.speedupThaumGetInfusionRecipes)
            .addRequiredMod(TargetedMod.THAUMCRAFT)
            .setPhase(Phase.LATE)),
    THREADED_THAUMCRAFT_MAZE_SAVING(new MixinBuilder()
            .addCommonMixins("thaumcraft.MixinMazeHandler_threadedIO")
            .setApplyIf(() -> TweaksConfig.threadedWorldDataSaving)
            .addRequiredMod(TargetedMod.THAUMCRAFT)
            .setPhase(Phase.LATE)),
    ADD_CV_SUPPORT_TO_WAND_PEDESTAL(new MixinBuilder("CV Support for Wand Pedestal")
            .addCommonMixins("thaumcraft.MixinTileWandPedestal")
            .setApplyIf(() -> TweaksConfig.addCVSupportToWandPedestal)
            .addRequiredMod(TargetedMod.THAUMCRAFT)
            .setPhase(Phase.LATE)),
    FIX_ASPECT_SORTING(new MixinBuilder("Fix Thaumcraft Aspects not being sorted by name")
            .addClientMixins(
                    "thaumcraft.MixinGuiResearchRecipe",
                    "thaumcraft.MixinGuiResearchTable",
                    "thaumcraft.MixinGuiThaumatorium",
                    "thaumcraft.MixinItem_SortAspectsByName")
            .setApplyIf(() -> FixesConfig.fixThaumcraftAspectSorting)
            .addRequiredMod(TargetedMod.THAUMCRAFT)
            .setPhase(Phase.LATE)),
    FIX_GOLEM_MARKER_LOADING(new MixinBuilder("Fix golem marker loading failure when dimensionId larger than MAX_BYTE")
            .addCommonMixins(
                    "thaumcraft.MixinEntityGolemBase",
                    "thaumcraft.MixinItemGolemBell")
            .setApplyIf(() -> FixesConfig.fixThaumcraftGolemMarkerLoading)
            .addRequiredMod(TargetedMod.THAUMCRAFT)
            .setPhase(Phase.LATE)),
    FIX_WORLD_COORDINATE_HASHING_METHOD(new MixinBuilder("Implement a proper hashing method for WorldCoordinates")
            .addCommonMixins("thaumcraft.MixinWorldCoordinates")
            .setApplyIf(() -> FixesConfig.fixThaumcraftWorldCoordinatesHashingMethod)
            .addRequiredMod(TargetedMod.THAUMCRAFT)
            .setPhase(Phase.LATE)),
    FIX_MAGICAL_LEAVES_LAG(new MixinBuilder("Fix Thaumcraft leaves frequent ticking")
            .addCommonMixins(
                    "thaumcraft.MixinBlockMagicalLeaves",
                    "thaumcraft.MixinBlockMagicalLog")
            .setApplyIf(() -> FixesConfig.fixThaumcraftLeavesLag)
            .addRequiredMod(TargetedMod.THAUMCRAFT)
            .setPhase(Phase.LATE)),
    FIX_THAUMCRAFT_VIS_DUPLICATION(new MixinBuilder()
            .addCommonMixins("thaumcraft.MixinTileWandPedestal_VisDuplication")
            .setApplyIf(() -> FixesConfig.fixWandPedestalVisDuplication)
            .addRequiredMod(TargetedMod.THAUMCRAFT)
            .setPhase(Phase.LATE)),
    FIX_NULL_HANDLING_ITEMWISPESSENCE(new MixinBuilder("Fix handling of null stacks in ItemWispEssence")
            .addCommonMixins("thaumcraft.MixinItemWispEssence_Both")
            .addClientMixins("thaumcraft.MixinItemWispEssence_Client")
            .setApplyIf(() -> FixesConfig.fixNullHandlingItemWispEssence)
            .addRequiredMod(TargetedMod.THAUMCRAFT)
            .setPhase(Phase.LATE)),
    FIX_THAUMCRAFT_CHECK_FOR_EE3_ITEM(new MixinBuilder()
            .addCommonMixins("thaumcraft.MixinUtils")
            .setApplyIf(() -> FixesConfig.fixThaumcraftEE3Check)
            .addRequiredMod(TargetedMod.THAUMCRAFT)
            .setPhase(Phase.LATE)),

    // BOP
    FIX_QUICKSAND_XRAY(new MixinBuilder()
            .addCommonMixins("biomesoplenty.MixinBlockMud_FixXray")
            .setApplyIf(() -> FixesConfig.fixPerspectiveCamera)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),
    FIX_BOP_EMERALD_GENERATION(new MixinBuilder()
            .addCommonMixins("biomesoplenty.MixinBiomeEmeraldGeneration")
            .setApplyIf(() -> FixesConfig.fixBOPEmeraldGeneration)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),
    DEDUPLICATE_FORESTRY_COMPAT_IN_BOP(new MixinBuilder()
            .addCommonMixins("biomesoplenty.MixinForestryIntegration")
            .setApplyIf(() -> FixesConfig.deduplicateForestryCompatInBOP)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),
    SPEEDUP_BOP_BIOME_FOG(new MixinBuilder()
            .addClientMixins(
                    "biomesoplenty.MixinFogHandler",
                    "biomesoplenty.AccessorFogHandler")
            .setApplyIf(() -> SpeedupsConfig.speedupBOPFogHandling)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),
    BIG_FIR_TREES(new MixinBuilder()
            .addCommonMixins("biomesoplenty.MixinBlockBOPSapling")
            .setApplyIf(() -> TweaksConfig.makeBigFirsPlantable)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),
    JAVA12_BOP(new MixinBuilder("BOP Java12-safe reflection")
            .addCommonMixins("biomesoplenty.MixinBOPBiomes")
            .addCommonMixins("biomesoplenty.MixinBOPReflectionHelper")
            .setApplyIf(() -> FixesConfig.java12BopCompat)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),
    DISABLE_QUICKSAND_GENERATION(new MixinBuilder()
            .addCommonMixins("biomesoplenty.MixinDisableQuicksandGeneration")
            .setApplyIf(() -> TweaksConfig.removeBOPQuicksandGeneration)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),
    DISABLE_DONATOR_EFFECTS(new MixinBuilder()
            .addCommonMixins(
                    "biomesoplenty.MixinBOPEventHandler",
                    "biomesoplenty.MixinTrailManager")
            .setApplyIf(() -> TweaksConfig.removeBOPDonatorEffect)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),
    SPEEDUP_BOP_ENTITY_PIXIE(new MixinBuilder("Use fast atan2 for Pixie yaw calculation")
            .addCommonMixins("biomesoplenty.MixinEntityPixie_FastAtan2")
            .setApplyIf(() -> SpeedupsConfig.speedupBOPEntityPixie)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),
    SPEEDUP_BOP_BIOME_DECORATION(new MixinBuilder("Cache allocations in BOP biome decoration")
            .addCommonMixins(
                    "biomesoplenty.MixinRandomForcedPositiveOwned_Reusable",
                    "biomesoplenty.MixinBOPBiomeDecorator_CacheRandom",
                    "biomesoplenty.MixinWorldGenBOPFlora_CacheItemStack",
                    "biomesoplenty.MixinWorldGenBOPTallGrass_CacheItemStack",
                    "biomesoplenty.MixinBiomeFeatures_CacheFields")
            .setApplyIf(() -> SpeedupsConfig.speedupBOPBiomeDecoration)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),
    FIX_BOP_CASCADING_KELP(new MixinBuilder("Fixes cascading worldgen caused by BOP Kelp.")
            .addCommonMixins("biomesoplenty.MixinWorldGenKelp")
            .setApplyIf(() -> FixesConfig.fixBOPCascadingKelp)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),
    BOP_EID_COMPAT(new MixinBuilder("Fix EndlessIds incompatibility with BoP")
            .addCommonMixins("biomesoplenty.MixinBOPBiomeUtils_EIDCompat")
            .setApplyIf(() -> FixesConfig.fixBoPEid)
            .addRequiredMod(TargetedMod.BOP)
            .addRequiredMod(TargetedMod.ENDLESSIDS)
            .setPhase(Phase.LATE)),
    FIX_BOP_SAPLING_ICON(new MixinBuilder("Fix BOP sapling icon when growth stage bit is set in meta")
            .addCommonMixins("biomesoplenty.MixinBlockBOPColorizedSapling_FixIcon")
            .setApplyIf(() -> FixesConfig.fixBOPSaplingIcon)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),
    ADD_LAVENDER_TO_BONE_MEAL(new MixinBuilder()
            .addCommonMixins("biomesoplenty.MixinBiomeGenLavenderFields")
            .setApplyIf(() -> TweaksConfig.addBOPLavenderToBoneMealPool)
            .addRequiredMod(TargetedMod.BOP)
            .setPhase(Phase.LATE)),

    // Bibliowood Recipe Fix
    BIBLIOWOODS_RECIPE_FIX(new MixinBuilder("Fixes Bibliowoods Forestry recipes")
            .addCommonMixins("bibliowood.forestry.MixinTabRegistry")
            .setApplyIf(() -> FixesConfig.fixBibliowoodsForestryRecipes)
            .addRequiredMod(TargetedMod.BIBLIOWOODSFORESTRY)
            .addExcludedMod(TargetedMod.DREAMCRAFT)
            .setPhase(Phase.LATE)),

    // Minefactory Reloaded
    DISARM_SACRED_TREE(new MixinBuilder("Prevents Sacred Rubber Tree Generation")
            .addCommonMixins("minefactoryreloaded.MixinBlockRubberSapling")
            .addRequiredMod(TargetedMod.MINEFACTORY_RELOADED)
            .setApplyIf(() -> FixesConfig.disableMassiveSacredTreeGeneration)
            .setPhase(Phase.LATE)),
    MFR_IMPROVE_BLOCKSMASHER(new MixinBuilder("Improve MFR block smasher")
            .addCommonMixins("minefactoryreloaded.MixinTileEntityBlockSmasher")
            .addRequiredMod(TargetedMod.MINEFACTORY_RELOADED)
            .setApplyIf(() -> TweaksConfig.improveMfrBlockSmasher)
            .setPhase(Phase.LATE)),
    MFR_IMPROVE_BLOCKBREAKER(new MixinBuilder("Improve MFR block breaker")
            .addCommonMixins("minefactoryreloaded.MixinTileEntityBlockBreaker")
            .addRequiredMod(TargetedMod.MINEFACTORY_RELOADED)
            .setApplyIf(() -> TweaksConfig.improveMfrBlockBreaker)
            .setPhase(Phase.LATE)),

    // Immersive engineering
    JAVA12_IMMERSIVE_ENGINERRING(new MixinBuilder("Immersive Engineering Java-12 safe potion array resizing")
            .addCommonMixins("immersiveengineering.MixinIEPotions")
            .setApplyIf(() -> FixesConfig.java12ImmersiveEngineeringCompat)
            .addRequiredMod(TargetedMod.IMMERSIVE_ENGINENEERING)
            .setPhase(Phase.LATE)),
    JAVA12_MINE_CHEM(new MixinBuilder("Minechem Java-12 safe potion array resizing")
            .addCommonMixins("minechem.MixinPotionInjector")
            .setApplyIf(() -> FixesConfig.java12MineChemCompat)
            .addRequiredMod(TargetedMod.MINECHEM)
            .setPhase(Phase.LATE)),

    // Modular Powersuits
    MPS_PREVENT_RF_ENERGY_SYPHON(new MixinBuilder("Prevent MPS from charging and draining RF from Inventory")
            .addCommonMixins("mps.MixinElectricAdapterRF")
            .setApplyIf(() -> TweaksConfig.preventMPSEnergyTransferRF)
            .addRequiredMod(TargetedMod.MODULARPOWERSUITS)
            .setPhase(Phase.LATE)),
    MPS_PREVENT_EU_ENERGY_SYPHON(new MixinBuilder("Prevent MPS from charging and draining EU from Inventory")
            .addCommonMixins("mps.MixinElectricAdapterEU")
            .setApplyIf(() -> TweaksConfig.preventMPSEnergyTransferEU)
            .addRequiredMod(TargetedMod.MODULARPOWERSUITS)
            .setPhase(Phase.LATE)),
    MPS_PREVENT_ME_ENERGY_SYPHON(new MixinBuilder("Prevent MPS from charging and draining ME from Inventory")
            .addCommonMixins("mps.MixinElectricAdapterME")
            .setApplyIf(() -> TweaksConfig.preventMPSEnergyTransferME)
            .addRequiredMod(TargetedMod.MODULARPOWERSUITS)
            .setPhase(Phase.LATE)),

    // MrTJPCore (Project Red)
    FIX_HUD_LIGHTING_GLITCH(new MixinBuilder("HUD Lighting glitch")
            .addCommonMixins("mrtjpcore.MixinFXEngine")
            .setApplyIf(() -> TweaksConfig.fixHudLightingGlitch)
            .addRequiredMod(TargetedMod.MRTJPCORE_V_BEFORE_113)
            .setPhase(Phase.LATE)),
    FIX_POPPING_OFF(new MixinBuilder()
            .addCommonMixins("mrtjpcore.MixinPlacementLib")
            .setApplyIf(() -> TweaksConfig.fixComponentsPoppingOff)
            .addRequiredMod(TargetedMod.MRTJPCORE_V_BEFORE_113)
            .setPhase(Phase.LATE)),

    // Automagy
    IMPLEMENTS_CONTAINER_FOR_THIRSTY_TANK(new MixinBuilder("Thirsty Tank Container")
            .addCommonMixins("automagy.MixinItemBlockThirstyTank")
            .setApplyIf(() -> TweaksConfig.thirstyTankContainer)
            .addRequiredMod(TargetedMod.AUTOMAGY)
            .setPhase(Phase.LATE)),

    // Better HUD
    FIX_BETTERHUD_ARMOR_BAR(new MixinBuilder("Fix better HUD armor display breaking with skulls")
            .addCommonMixins("betterhud.MixinSkullDurabilityDisplay")
            .setApplyIf(() -> FixesConfig.fixBetterHUDArmorDisplay)
            .addRequiredMod(TargetedMod.BETTERHUD)
            .setPhase(Phase.LATE)),
    FIX_BETTERHUD_HEARTS_FREEZE(new MixinBuilder("Fix better HUD freezing the game when trying to render high amounts of hp")
            .addCommonMixins("betterhud.MixinHealthRender")
            .setApplyIf(() -> FixesConfig.fixBetterHUDHPDisplay)
            .addRequiredMod(TargetedMod.BETTERHUD)
            .setPhase(Phase.LATE)),

    // ProjectE
    FIX_FURNACE_ITERATION(new MixinBuilder("Speedup Furnaces")
            .addCommonMixins("projecte.MixinObjHandler")
            .setApplyIf(() -> SpeedupsConfig.speedupVanillaFurnace)
            .addRequiredMod(TargetedMod.PROJECTE)
            .setPhase(Phase.LATE)),

    // LOTR
    FIX_LOTR_FURNACE_ERROR(new MixinBuilder("Patches lotr to work with the vanilla furnace speedup")
            .addCommonMixins("lotr.MixinLOTRRecipes")
            .setApplyIf(() -> SpeedupsConfig.speedupVanillaFurnace)
            .addRequiredMod(TargetedMod.GTNHLIB)
            .addRequiredMod(TargetedMod.LOTR)
            .setPhase(Phase.LATE)),
    FIX_LOTR_JAVA12(new MixinBuilder("Fix lotr java 12+ compat")
            .addCommonMixins(
                    "lotr.MixinLOTRLogReflection",
                    "lotr.MixinRedirectHuornAI",
                    "lotr.MixinRemoveUnlockFinalField")
            .setApplyIf(() -> FixesConfig.java12LotrCompat)
            .addRequiredMod(TargetedMod.LOTR)
            .setPhase(Phase.LATE)),
    DISABLE_LOTR_LANG_HELPER_BY_DEFAULT(new MixinBuilder("Set lotr language helper to false by default")
            .addCommonMixins("lotr.MixinLOTRConfig")
            .setApplyIf(() -> FixesConfig.lotrLanguageHelperDefault)
            .addRequiredMod(TargetedMod.LOTR)
            .setPhase(Phase.LATE)
    ),

    // Journeymap
    FIX_JOURNEYMAP_KEYBINDS(new MixinBuilder()
            .addClientMixins("journeymap.MixinConstants")
            .setApplyIf(() -> FixesConfig.fixJourneymapKeybinds)
            .addRequiredMod(TargetedMod.JOURNEYMAP)
            .setPhase(Phase.LATE)),
    FIX_JOURNEYMAP_ILLEGAL_FILE_PATH_CHARACTER(new MixinBuilder()
            .addClientMixins("journeymap.MixinWorldData")
            .setApplyIf(() -> FixesConfig.fixJourneymapFilePath)
            .addRequiredMod(TargetedMod.JOURNEYMAP)
            .setPhase(Phase.LATE)),
    FIX_JOURNEYMAP_JUMPY_SCROLLING(new MixinBuilder("Fix Journeymap jumpy scrolling in the waypoint manager")
            .addClientMixins("journeymap.MixinWaypointManager")
            .setApplyIf(() -> FixesConfig.fixJourneymapJumpyScrolling)
            .addRequiredMod(TargetedMod.JOURNEYMAP)
            .setPhase(Phase.LATE)),

    // Xaero's World Map
    FIX_XAEROS_WORLDMAP_SCROLL(new MixinBuilder("Fix Xaero's World Map map screen scrolling")
            .addClientMixins("xaeroworldmap.MixinGuiMap")
            .setApplyIf(() -> FixesConfig.fixXaerosWorldMapScroll)
            .addRequiredMod(TargetedMod.XAEROWORLDMAP)
            .addRequiredMod(TargetedMod.LWJGL3IFY)
            .setPhase(Phase.LATE)),

    // Xaero's Minimap
    FIX_XAEROS_MINIMAP_ENTITYDOT(new MixinBuilder("Fix Xaero's Minimap player entity dot rendering when arrow is chosen")
            .addClientMixins("xaerominimap.MixinMinimapRenderer")
            .setApplyIf(() -> FixesConfig.fixXaerosMinimapEntityDot)
            .addRequiredMod(TargetedMod.XAEROMINIMAP)
            .setPhase(Phase.LATE)),

    // Pam's Harvest the Nether
    FIX_IGNIS_FRUIT_AABB(new MixinBuilder("Ignis Fruit")
            .addCommonMixins("harvestthenether.MixinBlockPamFruit")
            .setApplyIf(() -> FixesConfig.fixIgnisFruitAABB)
            .addRequiredMod(TargetedMod.HARVESTTHENETHER)
            .setPhase(Phase.LATE)),
    FIX_NETHER_LEAVES_FACE_RENDERING(new MixinBuilder("Nether Leaves")
            .addClientMixins("harvestthenether.MixinBlockNetherLeaves")
            .setApplyIf(() -> FixesConfig.fixNetherLeavesFaceRendering)
            .addRequiredMod(TargetedMod.HARVESTTHENETHER)
            .setPhase(Phase.LATE)),
    FIX_NETHER_SEED_PLANT_BLOCK_NULL(
            new MixinBuilder("Nether Seeds")
                    .addCommonMixins("harvestthenether.MixinItemNetherSeed")
                    .setApplyIf(() -> FixesConfig.fixNetherSeedPlantBlockNull)
                    .addRequiredMod(TargetedMod.HARVESTTHENETHER)
                    .setPhase(Phase.LATE)),

    // Potion Render Offset Fixes - Various Mods
    FIX_BAUBLES_INVENTORY_OFFSET_WITH_POTIONS(new MixinBuilder("Baubles Inventory with Potions")
            .addClientMixins("baubles.MixinGuiEvents")
            .setApplyIf(() -> TweaksConfig.fixPotionRenderOffset)
            .addRequiredMod(TargetedMod.BAUBLES)
            .setPhase(Phase.LATE)),
    FIX_GALACTICRAFT_INVENTORY_OFFSET_WITH_POTIONS(new MixinBuilder("Galacticraft Inventory with Potions")
            .addClientMixins("galacticraftcore.MixinGuiExtendedInventory")
            .setApplyIf(() -> TweaksConfig.fixPotionRenderOffset)
            .addRequiredMod(TargetedMod.GALACTICRAFT_CORE)
            .setPhase(Phase.LATE)),
    FIX_TRAVELLERSGEAR_INVENTORY_OFFSET_WITH_POTIONS(new MixinBuilder("Travelers Gear with Potions")
            .addClientMixins("travellersgear.MixinClientProxy")
            .setApplyIf(() -> TweaksConfig.fixPotionRenderOffset)
            .addRequiredMod(TargetedMod.TRAVELLERSGEAR)
            .setPhase(Phase.LATE)),
    FIX_TINKER_POTION_EFFECT_OFFSET(new MixinBuilder("Prevents the inventory from shifting when the player has active potion effects")
            .addRequiredMod(TargetedMod.TINKERSCONSTRUCT)
            .setApplyIf(() -> TweaksConfig.fixPotionRenderOffset)
            .addClientMixins("tconstruct.MixinTabRegistry")
            .setPhase(Phase.LATE)),

    // Extra Tinkers
    Fix_EXTRATIC_TECONFLICT(new MixinBuilder("Disable ExtraTic's Integration with Metallurgy 3 Precious Materials Module: [Brass, Silver, Electrum & Platinum]")
            .addCommonMixins(
                    "extratic.MixinPartsHandler",
                    "extratic.MixinRecipeHandler")
            .setApplyIf(() -> FixesConfig.fixExtraTiCTEConflict)
            .addRequiredMod(TargetedMod.EXTRATIC)
            .setPhase(Phase.LATE)),
    // Extra Utilities
    FIX_EXTRA_UTILITIES_RENDERBLOCK_LEAK(new MixinBuilder()
            .addClientMixins(
                    "extrautilities.leaks.MixinRenderBlockConnectedTextures",
                    "extrautilities.leaks.MixinConnectedTextureMicroMaterial")
            .setApplyIf(() -> MemoryConfig.leaks.fixExtraUtilitiesConnectedTexturesLeak)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_EXTRA_UTILITIES_UNENCHANTING(new MixinBuilder("Fix Exu Unenchanting")
            .addCommonMixins("extrautilities.MixinRecipeUnEnchanting")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesUnEnchanting)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_EXTRA_UTILITIES_REPAIR_COST(new MixinBuilder("Fix Exu spikes losing NBT tags (other than enchantments) when being placed on the ground")
            .addCommonMixins(
                    "extrautilities.MixinBlockSpike_PreserveNBT",
                    "extrautilities.MixinTileEntityEnchantedSpike_PreserveNBT")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesPreserveSpikeNBT)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    DISABLE_AID_SPAWN_XU_SPIKES(new MixinBuilder("Fixes the vanilla zombie aid spawn triggering when killed by Extra Utilities Spikes")
            .addCommonMixins("extrautilities.MixinBlockSpike")
            .setApplyIf(() -> TweaksConfig.disableAidSpawnByXUSpikes)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_EXTRA_UTILITIES_TRANSPARENT_ITEM_RENDER(new MixinBuilder("Fix extra utilities item rendering for transparent items")
            .addClientMixins("extrautilities.MixinTransparentItemRender")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesItemRendering)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_DRUM_EATING_CELLS(new MixinBuilder("Fix extra utilities drums eating ic2 cells and forestry capsules")
            .addCommonMixins("extrautilities.MixinBlockDrum")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesDrumEatingCells)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_EXTRA_UTILITIES_DRUM_FLUID_COLOR(
            new MixinBuilder("Fix Extra Utilities drums caching tinted fluid colors per icon")
                    .addClientMixins("extrautilities.MixinLiquidColorRegistry")
                    .setApplyIf(() -> FixesConfig.fixExtraUtilitiesDrumFluidColor)
                    .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
                    .setPhase(Phase.LATE)),
    LOCALIZE_EXTRA_UTILITIES_NEI_TITLES(new MixinBuilder("Localize Extra Utilities NEI recipe handler titles")
            .addClientMixins("extrautilities.MixinExuNeiHandlerTitles")
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_GREENSCREEN_MICROBLOCKS(new MixinBuilder("Fix extra utilities Lapis Caelestis microblocks")
            .addClientMixins("extrautilities.MixinFullBrightMicroMaterial")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesGreenscreenMicroblocks)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_LAST_MILLENIUM_RAIN(new MixinBuilder("Remove rain from the Last Millenium (Extra Utilities)")
            .addCommonMixins("extrautilities.MixinWorldProviderEndOfTime")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesLastMilleniumRain)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_LAST_MILLENIUM_CREATURES(new MixinBuilder("Remove creatures from the Last Millenium (Extra Utilities)")
            .addCommonMixins("extrautilities.MixinChunkProviderEndOfTime")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesLastMilleniumCreatures)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_FLUID_RETRIEVAL_NODE(new MixinBuilder("Prevent fluid retrieval node from voiding (Extra Utilities)")
            .addCommonMixins("extrautilities.MixinFluidBufferRetrieval")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesFluidRetrievalNode)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_FILING_CABINET_RENDERING(new MixinBuilder("Fix Filing Cabinet rendering of enchanted items")
            .addClientMixins("extrautilities.MixinGuiFilingCabinet")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesFilingCabinetEnchantedRendering)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_FILING_CABINET_DUPE(new MixinBuilder("Caps hotkey'd stacks to their maximum stack size in filing cabinets")
            .addCommonMixins("extrautilities.MixinContainerFilingCabinetDupe")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesFilingCabinetDupe)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_FILING_CABINET_VOIDING(new MixinBuilder("Fixes shift clicking items from filing cabinets voiding what was left down to a stack")
            .addCommonMixins("extrautilities.MixinContainerFilingCabinetShiftClick")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesFilingCabinetShiftClick)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_FILTER_DUPE(new MixinBuilder("Prevent hotkeying other items onto item filters while they are open")
            .addCommonMixins("extrautilities.MixinContainerFilter")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesFilterDupe)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    CONFIGURABLE_ENDERQUARRY_ENERGY(new MixinBuilder("Ender Quarry energy storage override")
            .addCommonMixins("extrautilities.MixinTileEntityEnderQuarry")
            .setApplyIf(() -> TweaksConfig.extraUtilitiesEnderQuarryOverride > 0)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_ENDERQUARRY_FREEZE(new MixinBuilder("Fix Ender Quarry freezes randomly")
            .addCommonMixins("extrautilities.MixinTileEntityEnderQuarry_FixFreeze")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesEnderQuarryFreeze)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_HEALING_AXE_HEAL(new MixinBuilder("Fix the healing axe not healing entities when attacking them")
            .addCommonMixins("extrautilities.MixinItemHealingAxe")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesHealingAxeHeal)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_HEALING_AXE_UNBREAKABLE(new MixinBuilder("Fix the healing axe to be truely unbreakable for damage calls.")
            .addCommonMixins("extrautilities.MixinItemHealingAxeUnbreakable")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesHealingAxeUnbreakable)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)
    ),
    FIX_EROSION_SHOVEL_UNBREAKABLE(new MixinBuilder("Fix thet erosion shovel to be truely unbreakable for damage calls.")
            .addCommonMixins("extrautilities.MixinItemErosionShovelUnbreakable")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesErosionShovelUnbreakable)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)
    ),
    FIX_CHEST_COMPARATOR_UPDATE(new MixinBuilder("Fix Extra Utilities chests not updating comparator redstone signals when their inventories change")
            .addCommonMixins("extrautilities.MixinExtraUtilsChest")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesChestComparatorUpdate)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_ETHERIC_SWORD_UNBREAKABLE(new MixinBuilder("Make Etheric Sword truly unbreakable")
            .addCommonMixins("extrautilities.MixinItemEthericSword")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesEthericSwordUnbreakable)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_ENDER_COLLECTOR_CRASH(new MixinBuilder("Prevent Extra Utilities Ender Collector from inserting into auto-dropping Blocks that create a crash-loop")
            .addCommonMixins("extrautilities.MixinTileEnderCollector")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesEnderCollectorCrash)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_DIVISION_SIGIL_ACTIVATION(new MixinBuilder("Fix Division Sigil not activating with enchantment tables and beacons from other mods")
            .addCommonMixins(
                    "extrautilities.MixinEventHandlerServer",
                    "extrautilities.MixinEventHandlerSiege",
                    "extrautilities.MixinItemDivisionSigil")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesDivisionSigilActivation)
            .addExcludedMod(TargetedMod.ARCHAICFIX)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),
    FIX_EXTRA_UTILITIES_NETWORK_LIMITS(new MixinBuilder("Read Extra Utilities network data with the same limits as vanilla")
            .addCommonMixins("extrautilities.MixinXUPacketBase")
            .setApplyIf(() -> FixesConfig.fixExtraUtilitiesNetworkLimits)
            .addRequiredMod(TargetedMod.EXTRA_UTILITIES)
            .setPhase(Phase.LATE)),

    // Gliby's Voice Chat
    FIX_GLIBYS_VC_THREAD_SHUTDOWN(new MixinBuilder("Fix Gliby's voice chat not shutting down its threads cleanly")
            .addCommonMixins("glibysvoicechat.MixinVoiceChatServer")
            .addClientMixins("glibysvoicechat.MixinClientNetwork")
            .setApplyIf(() -> FixesConfig.fixGlibysVoiceChatThreadStop)
            .addRequiredMod(TargetedMod.GLIBYS_VOICE_CHAT)
            .setPhase(Phase.LATE)),

    // PortalGun
    PORTALGUN_FIX_URLS(new MixinBuilder("Fix URLs used to download the sound pack")
            .addClientMixins("portalgun.MixinThreadDownloadResources")
            .addRequiredMod(TargetedMod.PORTAL_GUN)
            .setApplyIf(() -> FixesConfig.fixPortalGunURLs)
            .setPhase(Phase.LATE)),

    // VoxelMap
    REPLACE_VOXELMAP_REFLECTION(new MixinBuilder()
            .addClientMixins(
                    "voxelmap.reflection.MixinAddonResourcePack",
                    "voxelmap.reflection.MixinColorManager",
                    "voxelmap.reflection.MixinMap",
                    "voxelmap.reflection.MixinRadar",
                    "voxelmap.reflection.MixinVoxelMap",
                    "voxelmap.reflection.MixinWaypointManager$1")
            .addRequiredMod(TargetedMod.VOXELMAP)
            .setApplyIf(() -> SpeedupsConfig.replaceVoxelMapReflection)
            .setPhase(Phase.LATE)),
    VOXELMAP_Y_FIX(new MixinBuilder("Fix off by one Y coord")
            .addClientMixins("voxelmap.MixinMap")
            .addRequiredMod(TargetedMod.VOXELMAP)
            .setApplyIf(() -> FixesConfig.fixVoxelMapYCoord)
            .setPhase(Phase.LATE)),
    VOXELMAP_NPE_FIX(new MixinBuilder("Fix VoxelMap NPEs with Chunks")
            .addClientMixins(
                    "voxelmap.chunk.MixinCachedRegion",
                    "voxelmap.chunk.MixinComparisonCachedRegion")
            .addRequiredMod(TargetedMod.VOXELMAP)
            .setApplyIf(() -> FixesConfig.fixVoxelMapChunkNPE)
            .setPhase(Phase.LATE)),
    VOXELMAP_FILE_EXT(new MixinBuilder("Change VoxelMap cache file extension")
            .addClientMixins(
                    "voxelmap.cache.MixinCachedRegion",
                    "voxelmap.cache.MixinCachedRegion$1",
                    "voxelmap.cache.MixinComparisonCachedRegion")
            .addRequiredMod(TargetedMod.VOXELMAP)
            .setApplyIf(() -> TweaksConfig.changeCacheFileExtension)
            .setPhase(Phase.LATE)),

    // Witchery
    DISABLE_POTION_ARRAY_EXTENDER(new MixinBuilder("Disable Witchery potion array extender")
            .addCommonMixins("witchery.MixinPotionArrayExtender")
            .setApplyIf(() -> FixesConfig.disableWitcheryPotionExtender)
            .addRequiredMod(TargetedMod.WITCHERY)
            .setPhase(Phase.LATE)),
    FIX_WITCHERY_REFLECTION_SKIN(new MixinBuilder("Fixes Witchery player skins reflections")
            .addClientMixins(
                    "witchery.MixinExtendedPlayer",
                    "witchery.MixinEntityReflection")
            .setApplyIf(() -> FixesConfig.fixWitcheryReflections)
            .addRequiredMod(TargetedMod.WITCHERY)
            .setPhase(Phase.LATE)),
    FIX_WITCHERY_THUNDERING_DETECTION(new MixinBuilder("Fixes Witchery Thunder Detection for rituals and Witch Hunters breaking with mods modifying thunder frequency")
            .addCommonMixins(
                    "witchery.MixinBlockCircle",
                    "witchery.MixinEntityWitchHunter",
                    "witchery.MixinRiteClimateChange")
            .setApplyIf(() -> FixesConfig.fixWitcheryThunderDetection)
            .addRequiredMod(TargetedMod.WITCHERY)
            .setPhase(Phase.LATE)),
    FIX_WITCHERY_RENDERING(new MixinBuilder("Fixes Witchery Rendering errors")
            .addClientMixins("witchery.MixinBlockCircleGlyph")
            .setApplyIf(() -> FixesConfig.fixWitcheryRendering)
            .addRequiredMod(TargetedMod.WITCHERY)
            .setPhase(Phase.LATE)),
    FIX_WITCHERY_DEMON_SHIFT_CLICK(new MixinBuilder("Prevent the Witchery Demon's trading menu from opening when shift-clicking")
            .addCommonMixins("witchery.MixinEntityDemon")
            .setApplyIf(() -> FixesConfig.fixWitcheryDemonShiftClick)
            .addRequiredMod(TargetedMod.WITCHERY)
            .setPhase(Phase.LATE)),
    FIX_WITCHERY_ENUM_VALUES_SPAM(new MixinBuilder()
            .addCommonMixins("witchery.MixinExtendedPlayer_EnumValuesSpam")
            .setApplyIf(() -> MemoryConfig.allocs.fixWitcheryEnumValuesSpam)
            .addRequiredMod(TargetedMod.WITCHERY)
            .setPhase(Phase.LATE)),
    WITCHERY_EID_COMPAT(new MixinBuilder()
            .addCommonMixins("witchery.MixinRiteClimateChange_EIDCompat")
            .setApplyIf(() -> FixesConfig.fixWitcheryEid)
            .addRequiredMod(TargetedMod.WITCHERY)
            .addRequiredMod(TargetedMod.ENDLESSIDS)
            .setPhase(Phase.LATE)),
    FIX_WITCHERY_HOTBAR_SELECTION_HEIGHT(new MixinBuilder("Draw the full selection frame on Witchery's vampire hotbar")
            .addClientMixins("witchery.MixinClientEvents_HotbarSelectionHeight")
            .setApplyIf(() -> FixesConfig.fixHotbarSelectionHeight)
            .addRequiredMod(TargetedMod.WITCHERY)
            .setPhase(Phase.LATE)),

    // Various Exploits/Fixes
    BIBLIOCRAFT_PACKET_FIX(new MixinBuilder("Packet Fix")
            .addCommonMixins(
                    "bibliocraft.MixinBibliocraftPatchPacketExploits",
                    "bibliocraft.MixinContainerFancySign",
                    "bibliocraft.MixinTileEntityClock")
            .setApplyIf(() -> FixesConfig.fixBibliocraftPackets)
            .addRequiredMod(TargetedMod.BIBLIOCRAFT)
            .setPhase(Phase.LATE)),
    BIBLIOCRAFT_ARMOR_STAND_BREAK_FIX(new MixinBuilder("Bibliocraft Armor Stand on-break-block fix")
            .addCommonMixins("bibliocraft.MixinBlockArmorStand_CheckedBreak")
            .setApplyIf(() -> FixesConfig.fixBibliocraftArmorStandBreak)
            .addRequiredMod(TargetedMod.BIBLIOCRAFT)
            .setPhase(Phase.LATE)),
    BIBLIOCRAFT_INVENTORIES_MARK_DIRTY(new MixinBuilder("Mark Bibliocraft inventories to save when they are modified")
            .addCommonMixins("bibliocraft.MixinBibliocraftInventories_MarkDirty")
            .setApplyIf(() -> FixesConfig.bibliocraftInventoriesMarkDirty)
            .addRequiredMod(TargetedMod.BIBLIOCRAFT)
            .setPhase(Phase.LATE)),
    BIBLIOCRAFT_PATH_SANITIZATION_FIX(new MixinBuilder("Path sanitization fix")
            .addCommonMixins("bibliocraft.MixinPathSanitization")
            .setApplyIf(() -> FixesConfig.fixBibliocraftPathSanitization)
            .addRequiredMod(TargetedMod.BIBLIOCRAFT)
            .setPhase(Phase.LATE)),
    BIBLIOCRAFT_NO_PAUSE_GUI_CLIPBOARD(new MixinBuilder()
            .addCommonMixins("bibliocraft.MixinGuiClipboard_NoPause")
            .setApplyIf(() -> FixesConfig.noPauseGuiClipboard)
            .addRequiredMod(TargetedMod.BIBLIOCRAFT)
            .setPhase(Phase.LATE)),
    BIBLIOCRAFT_PAINTING_UTIL_FIX(new MixinBuilder("PaintingUtil jar Path Fix")
            .addCommonMixins("bibliocraft.MixinPaintingUtil")
            .setApplyIf(() -> FixesConfig.fixBibliocraftPaintingUtilPath)
            .addRequiredMod(TargetedMod.BIBLIOCRAFT)
            .setPhase(Phase.LATE)),
    BIBLIOCRAFT_FIX_TESR_WORLD_LEAK(new MixinBuilder()
            .addClientMixins(
                    "bibliocraft.leaks.MixinTileEntityArmorStandRenderer",
                    "bibliocraft.leaks.MixinTileEntityClipboardRenderer",
                    "bibliocraft.leaks.MixinTileEntityClockRenderer",
                    "bibliocraft.leaks.MixinTileEntityFancySignRenderer",
                    "bibliocraft.leaks.MixinTileEntityFancyWorkbenchRenderer",
                    "bibliocraft.leaks.MixinTileEntityFurniturePanelerRenderer",
                    "bibliocraft.leaks.MixinTileEntityLampRenderer",
                    "bibliocraft.leaks.MixinTileEntityLanternRenderer",
                    "bibliocraft.leaks.MixinTileEntityPaintingRenderer",
                    "bibliocraft.leaks.MixinTileEntityPaintPressRenderer",
                    "bibliocraft.leaks.MixinTileEntityPotionShelfRenderer",
                    "bibliocraft.leaks.MixinTileEntityPrintPressRenderer",
                    "bibliocraft.leaks.MixinTileEntitySwordPedestalRenderer",
                    "bibliocraft.leaks.MixinTileEntityTableRenderer",
                    "bibliocraft.leaks.MixinTileEntityTypeSetRenderer",
                    "bibliocraft.leaks.MixinTileEntityTypewriterRenderer")
            .setApplyIf(() -> MemoryConfig.leaks.fixBibliocraftTESRWorldLeak)
            .addRequiredMod(TargetedMod.BIBLIOCRAFT)
            .setPhase(Phase.LATE)),
    BIBLIOCRAFT_ITEM_META_FIX(new MixinBuilder()
            .addCommonMixins("bibliocraft.MixinBibliocraftItem_NameMetaSafety")
            .addClientMixins("bibliocraft.MixinBibliocraftItem_TooltipMetaSafety")
            .setApplyIf(() -> FixesConfig.bibliocraftNoCrashOnInvalidMeta)
            .addRequiredMod(TargetedMod.BIBLIOCRAFT)
            .setPhase(Phase.LATE)),
    BIBLIOWOODS_ITEM_META_FIX(new MixinBuilder()
            .addCommonMixins("bibliowood.forestry.MixinBiblioWoodItem_MetaSafety")
            .setApplyIf(() -> FixesConfig.bibliowoodsNoCrashOnInvalidMeta)
            .addRequiredMod(TargetedMod.BIBLIOWOODSFORESTRY)
            .setPhase(Phase.LATE)),
    ZTONES_PACKET_FIX(new MixinBuilder("Packet Fix")
            .addCommonMixins("ztones.MixinZtonesPatchPacketExploits")
            .setApplyIf(() -> FixesConfig.fixZTonesPackets)
            .addRequiredMod(TargetedMod.ZTONES)
            .setPhase(Phase.LATE)),
    ZTONES_DISABLE_SCROLL_SWAP(new MixinBuilder("Disable Z-Tones scroll swapping")
            .addClientMixins("ztones.MixinCommonProxy_DisableScrollSwap")
            .setApplyIf(() -> TweaksConfig.ztonesDisableScrollSwap)
            .addRequiredMod(TargetedMod.ZTONES)
            .setPhase(Phase.LATE)),
    ZTONES_CYCLE_KEY(new MixinBuilder("Z-Tones scroll swapping uses a rebindable key instead of Alt/Ctrl")
            .addClientMixins("ztones.MixinEventHandler_CycleKey")
            .setApplyIf(() -> !TweaksConfig.ztonesDisableScrollSwap && TweaksConfig.ztonesCycleKeybind)
            .addRequiredMod(TargetedMod.ZTONES)
            .setPhase(Phase.LATE)),
    ZTONES_REMOVE_SCROLL_TOOLTIP(new MixinBuilder("Remove the outdated Alt/Ctrl+Scroll tooltip from Z-Tones blocks")
            .addClientMixins("ztones.MixinItemDecoBlocks2_RemoveTooltip")
            .setApplyIf(() -> TweaksConfig.ztonesDisableScrollSwap || TweaksConfig.ztonesCycleKeybind)
            .addRequiredMod(TargetedMod.ZTONES)
            .setPhase(Phase.LATE)),
    ASP_RECIPE_FIX(new MixinBuilder("MT Core recipe fix")
            .addCommonMixins("advancedsolarpanels.MixinAdvancedSolarPanel")
            .addRequiredMod(TargetedMod.ADVANCED_SOLAR_PANELS)
            .addExcludedMod(TargetedMod.DREAMCRAFT)
            .setApplyIf(() -> FixesConfig.fixMTCoreRecipe)
            .setPhase(Phase.LATE)),
    TD_NASE_PREVENTION(new MixinBuilder("Prevent NegativeArraySizeException on itemduct transfers")
            .addCommonMixins("thermaldynamics.MixinSimulatedInv")
            .setApplyIf(() -> FixesConfig.preventThermalDynamicsNASE)
            .addRequiredMod(TargetedMod.THERMALDYNAMICS)
            .setPhase(Phase.LATE)),
    TD_FLUID_GRID_CCE(new MixinBuilder("Prevent ClassCastException on forming invalid Thermal Dynamic fluid grid")
            .addCommonMixins("thermaldynamics.MixinTileFluidDuctSuper")
            .setApplyIf(() -> FixesConfig.preventFluidGridCrash)
            .addRequiredMod(TargetedMod.THERMALDYNAMICS)
            .setPhase(Phase.LATE)),

    // Unbind Keybinds by default
    UNBIND_KEYS_TRAVELLERSGEAR(new MixinBuilder("Unbind Traveller's Gear keybinds")
            .addClientMixins("travellersgear.MixinKeyHandler")
            .setApplyIf(() -> TweaksConfig.unbindKeybindsByDefault)
            .addRequiredMod(TargetedMod.TRAVELLERSGEAR)
            .setPhase(Phase.LATE)),
    UNBIND_KEYS_INDUSTRIALCRAFT(new MixinBuilder("Unbind Industrial craft keybinds")
            .addClientMixins("ic2.MixinKeyboardClient")
            .setApplyIf(() -> TweaksConfig.unbindKeybindsByDefault)
            .addRequiredMod(TargetedMod.IC2)
            .setPhase(Phase.LATE)),
    UNBIND_KEYS_THAUMCRAFT(new MixinBuilder("Unbind Thaumcraft keybinds")
            .addClientMixins("thaumcraft.MixinKeyHandlerThaumcraft")
            .setApplyIf(() -> TweaksConfig.unbindKeybindsByDefault)
            .addRequiredMod(TargetedMod.THAUMCRAFT)
            .setPhase(Phase.LATE)),
    CHANGE_KEYBIND_CATEGORY_AUTOMAGY(new MixinBuilder("Change keybind category of Automagy")
            .addClientMixins("automagy.MixinAutomagyKeyHandler")
            .setApplyIf(() -> TweaksConfig.unbindKeybindsByDefault)
            .addRequiredMod(TargetedMod.AUTOMAGY)
            .setPhase(Phase.LATE)),

    // Candycraft
    FIX_SUGARBLOCK_NPE(new MixinBuilder("Fix NPE when interacting with sugar block")
            .addCommonMixins("candycraft.MixinBlockSugar")
            .setApplyIf(() -> FixesConfig.fixCandycraftBlockSugarNPE)
            .addRequiredMod(TargetedMod.CANDYCRAFT)
            .setPhase(Phase.LATE)),

    // Morpheus
    FIX_NOT_WAKING_PLAYERS(new MixinBuilder("Fix players not being woken properly when not everyone is sleeping")
            .addServerMixins("morpheus.MixinMorpheusWakePlayers")
            .setApplyIf(() -> FixesConfig.fixMorpheusWaking)
            .addRequiredMod(TargetedMod.MORPHEUS)
            .setPhase(Phase.LATE));

    // spotless:on
    private final MixinBuilder builder;

    Mixins(MixinBuilder builder) {
        this.builder = builder;
    }

    @Nonnull
    @Override
    public MixinBuilder getBuilder() {
        return builder;
    }
}
