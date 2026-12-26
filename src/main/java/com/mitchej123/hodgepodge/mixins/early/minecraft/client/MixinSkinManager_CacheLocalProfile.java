package com.mitchej123.hodgepodge.mixins.early.minecraft.client;

import java.io.File;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.util.Session;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.client.textures.CachingSkinSessionService;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;

@Mixin(SkinManager.class)
public class MixinSkinManager_CacheLocalProfile {

    @Shadow
    @Final
    @Mutable
    private MinecraftSessionService field_152797_e;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void hodgepodge$wrapSessionService(TextureManager textureManagerInstance, File skinCacheDirectory,
            MinecraftSessionService sessionService, CallbackInfo ci) {
        if (skinCacheDirectory != null && this.field_152797_e != null
                && !(this.field_152797_e instanceof CachingSkinSessionService)) {
            this.field_152797_e = new CachingSkinSessionService(
                    this.field_152797_e,
                    skinCacheDirectory,
                    MixinSkinManager_CacheLocalProfile::hodgepodge$getLocalPlayerId);
        }
    }

    private static UUID hodgepodge$getLocalPlayerId() {
        Minecraft mc = Minecraft.getMinecraft();
        Session session = mc != null ? mc.getSession() : null;
        GameProfile profile = session != null ? session.func_148256_e() : null;
        return profile != null ? profile.getId() : null;
    }
}
