package com.mitchej123.hodgepodge.net;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.PlayerManager;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

import com.falsepattern.endlessids.mixin.helpers.ChunkBiomeHook;
import com.mitchej123.hodgepodge.Compat;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Syncs a chunk's biome array to watching clients without replacing the client chunk or wiping client-only tile
 * entities (such as ForgeMultipart).
 */
public class MessageChunkBiomeSync implements IMessage, IMessageHandler<MessageChunkBiomeSync, IMessage> {

    private static final int BIOME_ARRAY_LENGTH = 256;

    public int chunkX;
    public int chunkZ;
    public boolean isShort;
    public short[] shortBiomes;
    public byte[] byteBiomes;

    public MessageChunkBiomeSync() {}

    public MessageChunkBiomeSync(int chunkX, int chunkZ, short[] shortBiomes) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.isShort = true;
        this.shortBiomes = shortBiomes;
    }

    public MessageChunkBiomeSync(int chunkX, int chunkZ, byte[] byteBiomes) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.isShort = false;
        this.byteBiomes = byteBiomes;
    }

    public static void sendToWatchingPlayers(World world, List<Chunk> chunks) {
        if (!(world instanceof WorldServer worldServer) || chunks.isEmpty()) {
            return;
        }
        final PlayerManager playerManager = worldServer.getPlayerManager();
        final boolean useShort = Compat.isEndlessIDsPresent();

        for (Chunk chunk : chunks) {
            chunk.setChunkModified();

            final MessageChunkBiomeSync packet = useShort
                    ? new MessageChunkBiomeSync(chunk.xPosition, chunk.zPosition, EndlessIDsHelper.getBiomes(chunk))
                    : new MessageChunkBiomeSync(chunk.xPosition, chunk.zPosition, chunk.getBiomeArray());

            for (Object playerObj : worldServer.playerEntities) {
                if (playerObj instanceof EntityPlayerMP player
                        && playerManager.isPlayerWatchingChunk(player, chunk.xPosition, chunk.zPosition)) {
                    NetworkHandler.instance.sendTo(packet, player);
                }
            }
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.chunkX = buf.readInt();
        this.chunkZ = buf.readInt();
        this.isShort = buf.readBoolean();
        if (this.isShort) {
            this.shortBiomes = new short[BIOME_ARRAY_LENGTH];
            for (int i = 0; i < BIOME_ARRAY_LENGTH; i++) {
                this.shortBiomes[i] = buf.readShort();
            }
        } else {
            this.byteBiomes = new byte[BIOME_ARRAY_LENGTH];
            buf.readBytes(this.byteBiomes);
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.chunkX);
        buf.writeInt(this.chunkZ);
        buf.writeBoolean(this.isShort);
        if (this.isShort) {
            for (short biome : this.shortBiomes) {
                buf.writeShort(biome);
            }
        } else {
            buf.writeBytes(this.byteBiomes);
        }
    }

    @Override
    public IMessage onMessage(MessageChunkBiomeSync message, MessageContext ctx) {
        final WorldClient world = Minecraft.getMinecraft().theWorld;
        if (world == null) return null;

        final Chunk chunk = world.getChunkProvider().provideChunk(message.chunkX, message.chunkZ);
        if (chunk.isEmpty()) return null;

        if (message.isShort) {
            if (!Compat.isEndlessIDsPresent()) return null;
            EndlessIDsHelper.setBiomes(chunk, message.shortBiomes);
        } else {
            chunk.setBiomeArray(message.byteBiomes);
        }

        final int baseX = message.chunkX << 4;
        final int baseZ = message.chunkZ << 4;
        world.markBlockRangeForRenderUpdate(baseX - 1, 0, baseZ - 1, baseX + 16, 255, baseZ + 16);
        return null;
    }

    private static final class EndlessIDsHelper {

        private static short[] getBiomes(Chunk chunk) {
            return ((ChunkBiomeHook) chunk).getBiomeShortArray();
        }

        private static void setBiomes(Chunk chunk, short[] biomes) {
            ((ChunkBiomeHook) chunk).setBiomeShortArray(biomes);
        }
    }
}
