package com.mitchej123.hodgepodge.mixins.early.minecraft.command;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.server.CommandOp;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.rcon.RConConsoleSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.server.management.UserListOpsEntry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.authlib.GameProfile;

@Mixin(CommandOp.class)
public abstract class MixinCommandOp_SetLevel extends CommandBase {

    @Inject(method = "processCommand", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$setOpLevel(ICommandSender sender, String[] args, CallbackInfo ci) {
        if ((args.length != 2 && args.length != 3) || args[0].isEmpty() || !"set".equalsIgnoreCase(args[1])) {
            return;
        }
        if (!canCommandSenderUseCommand(sender)) {
            throw new CommandException("commands.generic.permission");
        }

        MinecraftServer server = MinecraftServer.getServer();
        int maxLevel = hodgepodge$getMaxOpLevel(server, sender);
        if (maxLevel < 1) {
            throw new CommandException("commands.hodgepodge.op.set.disabled");
        }

        int level = maxLevel;
        if (args.length == 3) {
            level = parseIntBounded(sender, args[2], 1, maxLevel);
        }
        ServerConfigurationManager players = server.getConfigurationManager();
        EntityPlayerMP onlinePlayer = players.func_152612_a(args[0]);
        GameProfile profile = onlinePlayer != null ? onlinePlayer.getGameProfile()
                : server.func_152358_ax().func_152655_a(args[0]);
        if (profile == null) {
            throw new CommandException("commands.op.failed", args[0]);
        }

        players.func_152603_m().func_152687_a(new UserListOpsEntry(profile, level));
        func_152373_a(sender, this, "commands.hodgepodge.op.set.success", profile.getName(), level);
        ci.cancel();
    }

    @ModifyConstant(
            method = { "getCommandUsage", "processCommand" },
            constant = @Constant(stringValue = "commands.op.usage"))
    private String hodgepodge$showSetUsage(String original) {
        return "commands.hodgepodge.op.usage";
    }

    @Inject(method = "addTabCompletionOptions", at = @At("HEAD"), cancellable = true)
    private void hodgepodge$completeSet(ICommandSender sender, String[] args,
            CallbackInfoReturnable<List<String>> cir) {
        if (!canCommandSenderUseCommand(sender)) {
            cir.setReturnValue(null);
            return;
        }

        MinecraftServer server = MinecraftServer.getServer();
        int maxLevel = hodgepodge$getMaxOpLevel(server, sender);
        if (maxLevel < 1) {
            return;
        }

        if (args.length == 1) {
            cir.setReturnValue(getListOfStringsMatchingLastWord(args, server.getAllUsernames()));
        } else if (args.length == 2 && !args[0].isEmpty()) {
            cir.setReturnValue(getListOfStringsMatchingLastWord(args, "set"));
        } else if (args.length == 3 && !args[0].isEmpty() && "set".equalsIgnoreCase(args[1])) {
            List<String> levels = new ArrayList<>();
            for (int level = 1; level <= maxLevel; level++) {
                String suggestion = Integer.toString(level);
                if (doesStringStartWith(args[2], suggestion)) {
                    levels.add(suggestion);
                }
            }
            cir.setReturnValue(levels);
        }
    }

    @Unique
    private static int hodgepodge$getMaxOpLevel(MinecraftServer server, ICommandSender sender) {
        if (sender == server || sender == RConConsoleSource.instance) {
            return 4;
        }
        return Math.min(4, server.getOpPermissionLevel());
    }
}
