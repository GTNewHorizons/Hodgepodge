package com.mitchej123.hodgepodge.mixins.early.minecraft.packets;

import net.minecraft.network.play.client.C01PacketChatMessage;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.mitchej123.hodgepodge.util.ChatLimits;

@Mixin(C01PacketChatMessage.class)
public class MixinC01PacketChatMessage_LongerMessages {

    @ModifyConstant(
            method = { "<init>(Ljava/lang/String;)V", "readPacketData" },
            constant = @Constant(intValue = ChatLimits.VANILLA_SENT_MESSAGE))
    public int hodgepodge$longerMessages(int constant) {
        return ChatLimits.sentMessageLength(constant);
    }
}
