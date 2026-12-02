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

/** Hooks for the {@code FIX_FML_SHARED_CHANNEL_SEND_FAILURES} mixins. */
public final class FMLChannelSendHooks {

    /**
     * Replaces FML's {@code FIRE_EXCEPTION_ON_FAILURE}, which passes the failure through the pipeline (every handler
     * logs it) into the channel. Runs inside the send, so the target attributes are still this send's.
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

    public static GenericFutureListener<? extends Future<? super Void>> sendListener(
            GenericFutureListener<? extends Future<? super Void>> listener) {
        return listener == ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE ? REPORT_SEND_FAILURE : listener;
    }

    public static void beforeSend(FMLEmbeddedChannel channel) {
        dropStale(channel, "a new send");
    }

    /** Fallback for a failure that reached the channel despite {@link #sendListener}. */
    public static void afterSend(FMLEmbeddedChannel channel) {
        Throwable t = FMLSendFailures.drain(channel);
        if (t != null) {
            FMLSendFailures.reportSendFailure(name(channel), target(channel), t);
        }
    }

    public static void beforeInbound(String channelName, Side target) {
        if (channelName != null && target != null) {
            Throwable t = FMLSendFailures.drain(NetworkRegistry.INSTANCE.getChannel(channelName, target));
            if (t != null) {
                FMLSendFailures.reportStale(channelName, "the next packet", t);
            }
        }
    }

    public static void beforeGenerate(FMLEmbeddedChannel channel) {
        dropStale(channel, "generatePacketFrom");
    }

    private static void dropStale(FMLEmbeddedChannel channel, String before) {
        Throwable t = FMLSendFailures.drain(channel);
        if (t != null) {
            FMLSendFailures.reportStale(name(channel), before, t);
        }
    }

    private static String name(FMLEmbeddedChannel channel) {
        return channel.attr(NetworkRegistry.FML_CHANNEL).get();
    }

    /** Describes the current send's target. Never throws, even for a half-built FakePlayer. */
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
