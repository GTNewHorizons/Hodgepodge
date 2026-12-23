package com.mitchej123.hodgepodge.mixins.early.minecraft.chat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.client.chat.CommandHistory;

@Mixin(Minecraft.class)
public class MixinMinecraft_PersistCommandHistory {

    @Shadow
    public WorldClient theWorld;

    /**
     * Intercepts the client just before it leaves a local world or a server, while the history and the server
     * information still exist. Unlike {@link net.minecraftforge.event.world.WorldEvent.Unload}, a dimension change is
     * not a leave.
     */
    @Inject(method = "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V", at = @At("HEAD"))
    private void onWorldLeave(WorldClient worldClientIn, String loadingMessage, CallbackInfo ci) {
        if (worldClientIn == null && theWorld != null) {
            CommandHistory.onWorldLeave();
        }
    }
}
