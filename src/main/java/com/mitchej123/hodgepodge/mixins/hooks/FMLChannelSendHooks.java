package com.mitchej123.hodgepodge.mixins.hooks;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

import cpw.mods.fml.common.network.FMLEmbeddedChannel;
import cpw.mods.fml.common.network.FMLOutboundHandler;
import cpw.mods.fml.common.network.FMLOutboundHandler.OutboundTarget;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.relauncher.Side;
import io.netty.channel.ChannelFutureListener;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;

/**
 * Called from the FML shared channel mixins ({@code FIX_FML_SHARED_CHANNEL_SEND_FAILURES}): applies
 * {@link FMLSendFailures} to FML's shared channels.
 */
public final class FMLChannelSendHooks {

    /**
     * Logs a failed send (throttled) against its channel and target. FML's {@code FIRE_EXCEPTION_ON_FAILURE} instead
     * fires it through the channel's pipeline, where the codec and every {@code SimpleChannelHandlerWrapper} log a full
     * stack trace before it gets stored for the next packet. An {@code EmbeddedChannel} runs this right away, inside
     * the send, so the target attributes are still those of this send.
     */
    private static final ChannelFutureListener REPORT_SEND_FAILURE = future -> {
        if (future.isSuccess()) {
            return;
        }
        if (future.channel() instanceof FMLEmbeddedChannel channel) {
            FMLSendFailures.reportSendFailure(name(channel), target(channel), future.cause());
        } else {
            future.channel().pipeline().fireExceptionCaught(future.cause());
        }
    };

    private FMLChannelSendHooks() {}

    /** The listener for a {@code SimpleNetworkWrapper} or {@code FMLEventChannel} send, in place of FML's. */
    public static GenericFutureListener<? extends Future<? super Void>> sendListener(
            GenericFutureListener<? extends Future<? super Void>> listener) {
        return listener == ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE ? REPORT_SEND_FAILURE : listener;
    }

    /** Before a send through {@code SimpleNetworkWrapper} or {@code FMLEventChannel}. */
    public static void beforeSend(FMLEmbeddedChannel channel) {
        dropStale(channel, "a new send");
    }

    /**
     * After a send through {@code SimpleNetworkWrapper} or {@code FMLEventChannel}: catches a failure that still
     * reached the channel some other way than {@link #sendListener}.
     */
    public static void afterSend(FMLEmbeddedChannel channel) {
        Throwable t = FMLSendFailures.drain(channel);
        if (t != null) {
            FMLSendFailures.reportSendFailure(name(channel), target(channel), t);
        }
    }

    /** At the start of {@code FMLProxyPacket.processPacket}, before its {@code writeInbound}. */
    public static void beforeInbound(String channelName, Side target) {
        if (channelName != null && target != null) {
            Throwable t = FMLSendFailures.drain(NetworkRegistry.INSTANCE.getChannel(channelName, target));
            if (t != null) {
                FMLSendFailures.reportStale(channelName, "the next packet", t);
            }
        }
    }

    /** At the start of {@code FMLEmbeddedChannel.generatePacketFrom}, before its {@code writeOutbound}. */
    public static void beforeGenerate(FMLEmbeddedChannel channel) {
        dropStale(channel, "generatePacketFrom");
    }

    /** Descriptions are only built once a failure is found, not on every clean send. */
    private static void dropStale(FMLEmbeddedChannel channel, String before) {
        Throwable t = FMLSendFailures.drain(channel);
        if (t != null) {
            FMLSendFailures.reportStale(name(channel), before, t);
        }
    }

    private static String name(FMLEmbeddedChannel channel) {
        return channel.attr(NetworkRegistry.FML_CHANNEL).get();
    }

    /**
     * Where the send that just ran was going, from the target attributes FML set for it. Never throws: the target may
     * be half built (a FakePlayer without a connection or profile), and this runs inside the mod's send call.
     */
    static String target(FMLEmbeddedChannel channel) {
        OutboundTarget target = channel.attr(FMLOutboundHandler.FML_MESSAGETARGET).get();
        if (target == null) {
            return "no target";
        }
        try {
            return describe(target, channel.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).get());
        } catch (RuntimeException e) {
            return target.name();
        }
    }

    private static String player(Object args) {
        if (!(args instanceof EntityPlayer player)) {
            return "player " + args;
        }
        String name;
        try {
            name = player.getCommandSenderName();
        } catch (RuntimeException e) {
            name = "?";
        }
        String text = "player " + name + " (" + args.getClass().getName() + ")";
        if (args instanceof EntityPlayerMP playerMP && playerMP.playerNetServerHandler == null) {
            text += ", which has no connection (a FakePlayer?)";
        }
        return text;
    }

    private static String describe(OutboundTarget target, Object args) {
        return switch (target) {
            case PLAYER -> player(args);
            case DIMENSION -> "dimension " + args;
            case ALLAROUNDPOINT -> {
                if (args instanceof NetworkRegistry.TargetPoint p) {
                    yield String.format(
                            "players within %.0f of (%.0f, %.0f, %.0f) in dimension %d",
                            p.range,
                            p.x,
                            p.y,
                            p.z,
                            p.dimension);
                }
                yield "ALLAROUNDPOINT " + args;
            }
            default -> target.name();
        };
    }
}
