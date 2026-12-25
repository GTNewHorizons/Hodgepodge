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
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.common.collect.Iterables;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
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
    private static final Type PROFILES_TYPE = new TypeToken<Map<String, CachedProperty>>() {}.getType();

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
        Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> textures = delegate
                .getTextures(profile, requireSecure);
        if (requireSecure && !textures.isEmpty() && isLocalPlayer(profile)) {
            Property property = getTexturesProperty(profile);
            if (property != null) save(profile.getId(), property);
        }
        return textures;
    }

    @Override
    public GameProfile fillProfileProperties(GameProfile profile, boolean requireSecure) {
        if (requireSecure || !isLocalPlayer(profile)) {
            return delegate.fillProfileProperties(profile, requireSecure);
        }

        UUID playerId = profile.getId();
        // Pass a clean profile so authlib cannot echo back properties rejected by a secure lookup on failure.
        GameProfile filled = delegate.fillProfileProperties(new GameProfile(playerId, profile.getName()), false);
        Property property = getTexturesProperty(filled);
        if (property != null && playerId.equals(filled.getId()) && hasValidTextures(filled)) {
            save(playerId, property);
            return filled;
        }

        Property cached = load(playerId);
        GameProfile restored = new GameProfile(playerId, profile.getName());
        if (cached != null) restored.getProperties().put(TEXTURES_PROPERTY, cached);
        return restored;
    }

    private boolean hasValidTextures(GameProfile profile) {
        try {
            return !delegate.getTextures(profile, false).isEmpty();
        } catch (IllegalArgumentException | NullPointerException e) {
            return false;
        }
    }

    private boolean isLocalPlayer(GameProfile profile) {
        return profile != null && profile.getId() != null && profile.getId().equals(localPlayerIdSupplier.get());
    }

    private static Property getTexturesProperty(GameProfile profile) {
        if (profile == null) return null;
        Property property = Iterables.getFirst(profile.getProperties().get(TEXTURES_PROPERTY), null);
        return property == null || property.getValue() == null || property.getValue().isEmpty() ? null : property;
    }

    private Property load(UUID playerId) {
        synchronized (lock) {
            CachedProperty entry = readLocked().get(playerId.toString());
            if (entry == null || entry.value == null || entry.value.isEmpty()) return null;
            return new Property(TEXTURES_PROPERTY, entry.value, entry.signature);
        }
    }

    private void save(UUID playerId, Property property) {
        String key = playerId.toString();
        String value = property.getValue();
        String signature = property.getSignature();
        synchronized (lock) {
            Map<String, CachedProperty> profiles = readLocked();
            CachedProperty previous = profiles.get(key);
            if (previous != null && value.equals(previous.value)
                    && (signature == null || Objects.equals(previous.signature, signature))) {
                return;
            }
            profiles.put(key, new CachedProperty(value, signature));
            writeLocked(profiles);
        }
    }

    private Map<String, CachedProperty> readLocked() {
        if (!Files.isRegularFile(cacheFile)) return new HashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(cacheFile, StandardCharsets.UTF_8)) {
            Map<String, CachedProperty> loaded = GSON.fromJson(reader, PROFILES_TYPE);
            if (loaded != null) return loaded;
        } catch (IOException | JsonParseException e) {
            LOGGER.warn("Failed to read cached skin profiles from {}", cacheFile, e);
        }
        return new HashMap<>();
    }

    private void writeLocked(Map<String, CachedProperty> profiles) {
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

    private static final class CachedProperty {

        final String value;
        final String signature;

        CachedProperty(String value, String signature) {
            this.value = value;
            this.signature = signature;
        }
    }
}
