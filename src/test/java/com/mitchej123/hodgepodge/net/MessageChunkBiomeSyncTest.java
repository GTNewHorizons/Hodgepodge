package com.mitchej123.hodgepodge.net;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

class MessageChunkBiomeSyncTest {

    @Test
    void roundTripsShortBiomes() {
        short[] biomes = new short[256];
        for (int i = 0; i < biomes.length; i++) {
            biomes[i] = (short) (300 + i);
        }

        ByteBuf buf = Unpooled.buffer();
        new MessageChunkBiomeSync(-7, 14, biomes).toBytes(buf);

        MessageChunkBiomeSync decoded = new MessageChunkBiomeSync();
        decoded.fromBytes(buf);

        assertEquals(-7, decoded.chunkX);
        assertEquals(14, decoded.chunkZ);
        assertTrue(decoded.isShort);
        assertArrayEquals(biomes, decoded.shortBiomes);
        assertEquals(0, buf.readableBytes());
    }

    @Test
    void roundTripsByteBiomes() {
        byte[] biomes = new byte[256];
        for (int i = 0; i < biomes.length; i++) {
            biomes[i] = (byte) i;
        }

        ByteBuf buf = Unpooled.buffer();
        new MessageChunkBiomeSync(12, -3, biomes).toBytes(buf);

        MessageChunkBiomeSync decoded = new MessageChunkBiomeSync();
        decoded.fromBytes(buf);

        assertEquals(12, decoded.chunkX);
        assertEquals(-3, decoded.chunkZ);
        assertFalse(decoded.isShort);
        assertArrayEquals(biomes, decoded.byteBiomes);
        assertEquals(0, buf.readableBytes());
    }
}
