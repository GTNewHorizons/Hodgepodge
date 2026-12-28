package com.mitchej123.hodgepodge.net;

import com.mitchej123.hodgepodge.Hodgepodge;
import com.mitchej123.hodgepodge.hax.TileEntityDescriptionBatcher.BatchedDescriptionHandler;
import com.mitchej123.hodgepodge.hax.TileEntityDescriptionBatcher.BatchedDescriptionPacket;

import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public class NetworkHandler {

    public static final SimpleNetworkWrapper instance = new SimpleNetworkWrapper(Hodgepodge.MODID);

    public static void init() {
        instance.registerMessage(MessageConfigSync.class, MessageConfigSync.class, 0, Side.CLIENT);
        instance.registerMessage(BatchedDescriptionHandler.class, BatchedDescriptionPacket.class, 1, Side.CLIENT);
        instance.registerMessage(MessageChangeDifficulty.class, MessageChangeDifficulty.class, 2, Side.CLIENT);
        instance.registerMessage(MessagePotionDuration.class, MessagePotionDuration.class, 3, Side.CLIENT);
        instance.registerMessage(MessageChunkBiomeSync.class, MessageChunkBiomeSync.class, 4, Side.CLIENT);
    }
}
