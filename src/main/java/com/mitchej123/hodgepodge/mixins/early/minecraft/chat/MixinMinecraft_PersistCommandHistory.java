package com.mitchej123.hodgepodge.mixins.early.minecraft.chat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.client.chat.CommandHistory;

@Mixin(Minecraft.class)
public class MixinMinecraft_PersistCommandHistory {

    @Inject(method = "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V", at = @At("HEAD"))
    private void hodgepodge$persistCommandHistory(WorldClient worldClientIn, String loadingMessage, CallbackInfo ci) {
        final Minecraft minecraft = (Minecraft) (Object) this;
        if (worldClientIn == null && minecraft.theWorld != null) {
            CommandHistory.onWorldLeave(minecraft);
        } else if (worldClientIn != null && minecraft.theWorld == null) {
            CommandHistory.onWorldJoin(minecraft);
        }
    }
}
