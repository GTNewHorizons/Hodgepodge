package com.mitchej123.hodgepodge.mixins.early.fml;

import java.lang.ref.WeakReference;

import net.minecraft.server.MinecraftServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mitchej123.hodgepodge.Common;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.ZipperUtil;

@Mixin(value = ZipperUtil.class, remap = false)
public class MixinZipperUtil_BackupOncePerLoad {

    @Unique
    private static WeakReference<MinecraftServer> hodgepodge$backedUpServer = new WeakReference<>(null);

    @WrapMethod(method = "backupWorld()V")
    private static void hodgepodge$backupOncePerLoad(Operation<Void> original) {
        final MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (hodgepodge$backedUpServer.get() == server) {
            Common.log.info("Skipped a world backup, this world load already has one");
            return;
        }
        original.call();
        hodgepodge$backedUpServer = new WeakReference<>(server);
    }
}
