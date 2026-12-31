package com.mitchej123.hodgepodge.client.textures;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

import com.google.common.collect.Iterables;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.Property;

/**
 * Wraps {@link net.minecraft.client.resources.SkinManager}'s {@link MinecraftSessionService} to persist the local
 * player's {@code textures} property to disk keyed by UUID so cached skin PNGs in {@code assets/skins} still load
 * offline.
 */
public final class CachingSkinSessionService implements MinecraftSessionService {

    private static final String FILE_NAME = "hodgepodge-skin-profiles.json";
    private static final String TEXTURES_PROPERTY = "textures";
    private static final Logger LOGGER = LogManager.getLogger("Hodgepodge");
    private static final Gson GSON = new Gson();
    private static final Type PROFILES_TYPE = new TypeToken<Map<String, String>>() {}.getType();

    private final MinecraftSessionService delegate;
    private final Path cacheFile;
    private final Supplier<UUID> localPlayerIdSupplier;
    private final Object lock = new Object();

    public CachingSkinSessionService(MinecraftSessionService delegate, File skinCacheDirectory,
            Supplier<UUID> localPlayerIdSupplier) {
        this.delegate = delegate;
        this.cacheFile = skinCacheDirectory.toPath().toAbsolutePath().normalize().resolve(FILE_NAME);
        this.localPlayerIdSupplier = localPlayerIdSupplier;
    }

    @Override
    public void joinServer(GameProfile profile, String authenticationToken, String serverId)
            throws AuthenticationException {
        delegate.joinServer(profile, authenticationToken, serverId);
    }

    @Override
    public GameProfile hasJoinedServer(GameProfile user, String serverId) throws AuthenticationUnavailableException {
        return delegate.hasJoinedServer(user, serverId);
    }

    @Override
    public Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> getTextures(GameProfile profile,
            boolean requireSecure) {
        return delegate.getTextures(profile, requireSecure);
    }

    @Override
    public GameProfile fillProfileProperties(GameProfile profile, boolean requireSecure) {
        if (requireSecure || !isLocalPlayer(profile)) {
            return delegate.fillProfileProperties(profile, requireSecure);
        }

        UUID playerId = profile.getId();
        GameProfile filled = null;
        try {
            // Pass a clean profile so authlib cannot echo back properties rejected by a secure lookup on failure.
            filled = delegate.fillProfileProperties(new GameProfile(playerId, profile.getName()), false);
        } catch (RuntimeException e) {
            LOGGER.debug("Failed to look up skin profile for {}", playerId, e);
        }

        Property property = getTexturesProperty(filled);
        if (property != null && playerId.equals(filled.getId())) {
            PayloadState state = inspectPayload(filled, property.getValue());
            if (state == PayloadState.VALID) {
                save(playerId, property.getValue());
                return filled;
            }
            if (state == PayloadState.EMPTY) {
                remove(playerId);
                return filled;
            }
        }

        String cached = load(playerId);
        if (cached != null) {
            GameProfile restored = new GameProfile(playerId, profile.getName());
            restored.getProperties().put(TEXTURES_PROPERTY, new Property(TEXTURES_PROPERTY, cached));
            if (inspectPayload(restored, cached) == PayloadState.VALID) {
                return restored;
            }
        }
        return new GameProfile(playerId, profile.getName());
    }

    private PayloadState inspectPayload(GameProfile profile, String value) {
        try {
            if (!delegate.getTextures(profile, false).isEmpty()) {
                return PayloadState.VALID;
            }
            String json = new String(Base64.getMimeDecoder().decode(value), StandardCharsets.UTF_8);
            JsonElement root = new JsonParser().parse(json);
            if (root != null && root.isJsonObject()) {
                JsonElement textures = root.getAsJsonObject().get(TEXTURES_PROPERTY);
                if (textures != null && textures.isJsonObject() && textures.getAsJsonObject().entrySet().isEmpty()) {
                    return PayloadState.EMPTY;
                }
            }
        } catch (RuntimeException ignored) {}
        return PayloadState.INVALID;
    }

    private boolean isLocalPlayer(GameProfile profile) {
        return profile != null && profile.getId() != null && profile.getId().equals(localPlayerIdSupplier.get());
    }

    private static Property getTexturesProperty(GameProfile profile) {
        if (profile == null) return null;
        Property property = Iterables.getFirst(profile.getProperties().get(TEXTURES_PROPERTY), null);
        return property == null || property.getValue() == null || property.getValue().isEmpty() ? null : property;
    }

    private String load(UUID playerId) {
        synchronized (lock) {
            Map<String, String> profiles = readLocked();
            if (profiles == null) return null;
            String value = profiles.get(playerId.toString());
            return value == null || value.isEmpty() ? null : value;
        }
    }

    private void save(UUID playerId, String value) {
        String key = playerId.toString();
        synchronized (lock) {
            Map<String, String> profiles = readLocked();
            if (profiles == null || value.equals(profiles.get(key))) {
                return;
            }
            profiles.put(key, value);
            writeLocked(profiles);
        }
    }

    private void remove(UUID playerId) {
        String key = playerId.toString();
        synchronized (lock) {
            Map<String, String> profiles = readLocked();
            if (profiles != null && profiles.remove(key) != null) {
                writeLocked(profiles);
            }
        }
    }

    private @Nullable Map<String, String> readLocked() {
        if (!Files.isRegularFile(cacheFile)) return Files.notExists(cacheFile) ? new HashMap<>() : null;

        // Read first so Gson cannot turn an I/O failure into a parse error and trigger a cache rebuild
        String json;
        try (BufferedReader reader = Files.newBufferedReader(cacheFile, StandardCharsets.UTF_8)) {
            json = IOUtils.toString(reader);
        } catch (IOException e) {
            LOGGER.warn("Failed to read cached skin profiles from {}", cacheFile, e);
            return null;
        }

        try {
            Map<String, String> loaded = GSON.fromJson(json, PROFILES_TYPE);
            if (loaded != null) return loaded;
        } catch (JsonParseException e) {
            LOGGER.warn("Failed to parse cached skin profiles from {}", cacheFile, e);
        }
        return new HashMap<>();
    }

    private void writeLocked(Map<String, String> profiles) {
        Path temp = null;
        try {
            Path parent = cacheFile.getParent();
            Files.createDirectories(parent);
            temp = Files.createTempFile(parent, FILE_NAME, ".tmp");
            Files.write(temp, GSON.toJson(profiles, PROFILES_TYPE).getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(temp, cacheFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, cacheFile, StandardCopyOption.REPLACE_EXISTING);
            }
            temp = null;
        } catch (IOException e) {
            LOGGER.warn("Failed to write cached skin profiles to {}", cacheFile, e);
        } finally {
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException ignored) {}
            }
        }
    }

    private enum PayloadState {
        VALID,
        EMPTY,
        INVALID
    }
}
