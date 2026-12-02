package com.mitchej123.hodgepodge.mixins.hooks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.entity.player.EntityPlayerMP;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import cpw.mods.fml.common.network.FMLEmbeddedChannel;
import cpw.mods.fml.common.network.FMLNetworkException;
import cpw.mods.fml.common.network.FMLOutboundHandler;
import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import io.netty.handler.codec.MessageToMessageCodec;

/**
 * Reproduces FML's stale exception on a real {@link EmbeddedChannel} (Netty 4.0.10, as shipped with 1.7.10) and checks
 * that {@link FMLSendFailures} keeps it away from the next inbound packet.
 */
class FMLSendFailuresTest {

    /** A mod codec whose encoder fails on "bad" and whose decoder fails on "bad-in". */
    private static final class ModCodec extends MessageToMessageCodec<String, String> {

        @Override
        protected void encode(ChannelHandlerContext ctx, String msg, List<Object> out) {
            if (msg.equals("bad")) {
                throw new IllegalStateException("toBytes failed");
            }
            out.add(msg);
        }

        @Override
        protected void decode(ChannelHandlerContext ctx, String msg, List<Object> out) {
            if (msg.equals("bad-in")) {
                throw new IllegalArgumentException("fromBytes failed");
            }
            out.add(msg);
        }
    }

    private EmbeddedChannel channel;

    @BeforeEach
    void setUp() {
        channel = new EmbeddedChannel(new ModCodec());
        FMLSendFailures.resetThrottles();
    }

    /** What SimpleNetworkWrapper.sendTo and friends do. */
    private void failedSend() {
        channel.writeAndFlush("bad").addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }

    @Test
    void withoutTheFixTheNextInboundPacketGetsTheSendFailure() {
        failedSend();
        // the next player's packet, perfectly valid, throws the send's exception: FML would kick that player
        EncoderException thrown = assertThrows(EncoderException.class, () -> channel.writeInbound("hello"));
        assertEquals("toBytes failed", thrown.getCause().getMessage());
    }

    @Test
    void afterSendTakesTheFailureOutAndReturnsIt() {
        failedSend();
        Throwable t = FMLSendFailures.afterSend(channel, "testmod", "player Alice");
        assertInstanceOf(EncoderException.class, t);
        assertInstanceOf(IllegalStateException.class, t.getCause());

        assertTrue(channel.writeInbound("hello"));
        assertEquals("hello", channel.readInbound());
    }

    @Test
    void dropStaleBeforeInboundKeepsTheNextPacket() {
        failedSend();
        assertNotNull(FMLSendFailures.dropStale(channel, "testmod", "the next packet"));
        assertTrue(channel.writeInbound("hello"));
    }

    @Test
    void theInboundPacketsOwnFailureStillPropagates() {
        failedSend();
        FMLSendFailures.dropStale(channel, "testmod", "the next packet");
        DecoderException thrown = assertThrows(DecoderException.class, () -> channel.writeInbound("bad-in"));
        assertEquals("fromBytes failed", thrown.getCause().getMessage());
    }

    @Test
    void everyFailedSendIsTakenOutOnItsOwn() {
        for (int i = 0; i < 1000; i++) {
            failedSend();
            assertNotNull(FMLSendFailures.afterSend(channel, "testmod", "ALL"));
        }
        assertNull(FMLSendFailures.drain(channel));
    }

    @Test
    void drainOnACleanOrMissingChannelIsNull() {
        assertNull(FMLSendFailures.drain(channel));
        assertNull(FMLSendFailures.drain(null));
        channel.writeAndFlush("fine").addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        assertNull(FMLSendFailures.afterSend(channel, "testmod", "ALL"));
        assertEquals("fine", channel.readOutbound());
    }

    @Test
    void sameExceptionInstanceIsReturned() {
        IllegalStateException cause = new IllegalStateException("x");
        channel.pipeline().fireExceptionCaught(cause);
        assertSame(cause, FMLSendFailures.drain(channel));
    }

    /** FML's own failure: a server-side send with no target set, the way a mod's bad send ends up. */
    @Test
    void fmlEmbeddedChannelMissingTargetIsCaughtAfterTheSend() {
        FMLEmbeddedChannel fml = new FMLEmbeddedChannel(null, "testmod", Side.SERVER, new ModCodec());
        FMLProxyPacket packet = new FMLProxyPacket(Unpooled.buffer(), "testmod");

        fml.writeAndFlush(packet).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        assertInstanceOf(FMLNetworkException.class, FMLSendFailures.drain(fml), "the failure waits in the channel");

        fml.writeAndFlush(packet).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        FMLChannelSendHooks.afterSend(fml);
        assertNull(FMLSendFailures.drain(fml));

        fml.writeAndFlush(packet).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        FMLChannelSendHooks.beforeGenerate(fml);
        assertNull(FMLSendFailures.drain(fml));
    }

    /**
     * The common trigger in GTNH issue reports (GT-New-Horizons-Modpack #12654, #20882): server-side code calling
     * {@code SimpleNetworkWrapper.sendToServer}. That writes to the CLIENT-side shared channel with target TOSERVER,
     * and {@code selectNetworks} throws (on a dedicated server {@code FMLServerHandler} throws "Missing").
     * FMLCommonHandler cannot initialize in a unit test, so here it fails differently, but it reaches the shared
     * channel the same way: a failed send promise.
     */
    @Test
    void sendToServerFromTheServerSideDoesNotFailTheNextPacket() {
        FMLEmbeddedChannel client = new FMLEmbeddedChannel(null, "testmod", Side.CLIENT, new ModCodec());
        Runnable sendToServer = () -> {
            client.attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.TOSERVER);
            client.writeAndFlush(new FMLProxyPacket(Unpooled.buffer(), "testmod"))
                    .addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        };
        FMLProxyPacket unrelated = new FMLProxyPacket(Unpooled.buffer(), "testmod");

        // without the fix: the next packet on that channel gets the failure
        sendToServer.run();
        assertThrows(Throwable.class, () -> client.writeInbound(unrelated));
        client.inboundMessages().clear();

        // with the fix, after the send (the sendToServer hook)
        sendToServer.run();
        assertNotNull(FMLSendFailures.afterSend(client, "testmod", "TOSERVER"));
        assertTrue(client.writeInbound(unrelated));
        client.inboundMessages().clear();

        // or, for a send made without the wrapper, before the next packet (the processPacket hook)
        sendToServer.run();
        sendToServer.run(); // a second failure: Netty only logs "More than one exception was raised"
        assertNotNull(FMLSendFailures.dropStale(client, "testmod", "the next packet"));
        assertTrue(client.writeInbound(unrelated));
    }

    /** The listener the send mixin puts in place of FML's: no pass through the pipeline, nothing left behind. */
    @Test
    void sendListenerReportsWithoutFiringThroughThePipeline() {
        AtomicInteger caught = new AtomicInteger();
        FMLEmbeddedChannel server = new FMLEmbeddedChannel(null, "testmod", Side.SERVER, new ModCodec());
        server.pipeline().addFirst(new ChannelInboundHandlerAdapter() {

            @Override
            public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
                caught.incrementAndGet();
                super.exceptionCaught(ctx, cause);
            }
        });
        FMLProxyPacket packet = new FMLProxyPacket(Unpooled.buffer(), "testmod");

        server.writeAndFlush(packet).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        assertEquals(1, caught.get(), "FML's listener runs the failure through every handler");
        FMLSendFailures.drain(server);

        for (int i = 0; i < 3; i++) {
            server.writeAndFlush(packet)
                    .addListener(FMLChannelSendHooks.sendListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE));
        }
        assertEquals(1, caught.get());
        assertNull(FMLSendFailures.drain(server));
    }

    @Test
    void sendListenerLeavesOtherListenersAlone() {
        assertSame(ChannelFutureListener.CLOSE, FMLChannelSendHooks.sendListener(ChannelFutureListener.CLOSE));
    }

    /** A clean send must not pay for describing its target. */
    @Test
    void afterSendOnACleanChannelDoesNotDescribeTheTarget() {
        FMLEmbeddedChannel server = new FMLEmbeddedChannel(null, "testmod", Side.SERVER, new ModCodec());
        EntityPlayerMP player = mock(EntityPlayerMP.class);
        server.attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.PLAYER);
        server.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(player);

        FMLChannelSendHooks.afterSend(server);
        verify(player, never()).getCommandSenderName();
    }

    /**
     * GT-New-Horizons-Modpack #23193: Witchery syncs blood to the FakePlayer of an Extra Utilities spike with
     * {@code SimpleNetworkWrapper.sendTo}. PLAYER.selectNetworks throws an NPE on its null
     * {@code playerNetServerHandler}, and the next real player's Witchery packet got them kicked.
     */
    @Test
    void sendToAPlayerWithoutConnectionDoesNotFailTheNextPacket() {
        FMLEmbeddedChannel server = new FMLEmbeddedChannel(null, "testmod", Side.SERVER, new ModCodec());
        // no constructor run: no world, no connection and no profile, like a bare FakePlayer
        EntityPlayerMP fakePlayer = mock(EntityPlayerMP.class);
        assertNull(fakePlayer.playerNetServerHandler);
        Runnable sendTo = () -> {
            server.attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.PLAYER);
            server.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(fakePlayer);
            server.writeAndFlush(new FMLProxyPacket(Unpooled.buffer(), "testmod"))
                    .addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        };
        FMLProxyPacket fromRealPlayer = new FMLProxyPacket(Unpooled.buffer(), "testmod");

        sendTo.run();
        assertThrows(NullPointerException.class, () -> server.writeInbound(fromRealPlayer));
        server.inboundMessages().clear();

        // the sendTo hook: must not throw while describing the half-built target
        sendTo.run();
        String target = FMLChannelSendHooks.target(server);
        assertTrue(target.contains("no connection"), target);
        FMLChannelSendHooks.afterSend(server);
        assertNull(FMLSendFailures.drain(server));
        assertTrue(server.writeInbound(fromRealPlayer));
    }
}
