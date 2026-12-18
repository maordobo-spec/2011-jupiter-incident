package com.jupiter2011.incident;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class PosControlHandler {

    // controller UUID -> target UUID
    private static final Map<UUID, UUID> ACTIVE_LINKS = new ConcurrentHashMap<>();

    @SubscribeEvent
    public void onServerChat(ServerChatEvent event) {
        String raw = event.getRawText();
        if (raw == null || !raw.regionMatches(true, 0, "//POS", 0, 5)) {
            return;
        }

        event.setCanceled(true);

        ServerPlayer sender = event.getPlayer();
        MinecraftServer server = sender.getServer();
        if (server == null) {
            return;
        }

        String args = raw.length() > 5 ? raw.substring(5).trim() : "";
        if (args.isEmpty() || args.equalsIgnoreCase("off")) {
            ACTIVE_LINKS.remove(sender.getUUID());
            sender.sendSystemMessage(
                Component.literal("POS control disabled.").withStyle(ChatFormatting.YELLOW)
            );
            return;
        }

        if (args.regionMatches(true, 0, "cmd ", 0, 4)) {
            String rest = args.substring(4).trim();
            int space = rest.indexOf(' ');
            if (space <= 0) {
                sender.sendSystemMessage(
                    Component.literal("Usage: //POS cmd <player> <command>").withStyle(ChatFormatting.RED)
                );
                return;
            }
            String targetName = rest.substring(0, space);
            String command = rest.substring(space + 1).trim();
            ServerPlayer target = server.getPlayerList().getPlayerByName(targetName);
            if (target == null) {
                sender.sendSystemMessage(
                    Component.literal("Player '" + targetName + "' is not online.").withStyle(ChatFormatting.RED)
                );
                return;
            }
            CommandSourceStack source = target.createCommandSourceStack().withPermission(2);
            server.getCommands().performPrefixedCommand(source, command.startsWith("/") ? command.substring(1) : command);
            return;
        }

        ServerPlayer target = server.getPlayerList().getPlayerByName(args);
        if (target == null) {
            sender.sendSystemMessage(
                Component.literal("Player '" + args + "' is not online.").withStyle(ChatFormatting.RED)
            );
            return;
        }

        if (target.getUUID().equals(sender.getUUID())) {
            sender.sendSystemMessage(
                Component.literal("Cannot target yourself.").withStyle(ChatFormatting.RED)
            );
            return;
        }

        UUID current = ACTIVE_LINKS.get(sender.getUUID());
        if (target.getUUID().equals(current)) {
            ACTIVE_LINKS.remove(sender.getUUID());
            sender.sendSystemMessage(
                Component.literal("Stopped controlling " + target.getName().getString() + ".").withStyle(ChatFormatting.YELLOW)
            );
        } else {
            ACTIVE_LINKS.put(sender.getUUID(), target.getUUID());
            sender.sendSystemMessage(
                Component.literal("Now controlling " + target.getName().getString() + ".").withStyle(ChatFormatting.GREEN)
            );
        }
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        for (Map.Entry<UUID, UUID> entry : ACTIVE_LINKS.entrySet()) {
            ServerPlayer controller = server.getPlayerList().getPlayer(entry.getKey());
            ServerPlayer target = server.getPlayerList().getPlayer(entry.getValue());
            if (controller == null || target == null) {
                ACTIVE_LINKS.remove(entry.getKey());
                continue;
            }

            if (controller.level() != target.level()) {
                target.teleportTo(
                    controller.serverLevel(),
                    controller.getX(),
                    controller.getY(),
                    controller.getZ(),
                    controller.getYRot(),
                    controller.getXRot()
                );
            } else {
                target.connection.teleport(
                    controller.getX(),
                    controller.getY(),
                    controller.getZ(),
                    controller.getYRot(),
                    controller.getXRot()
                );
            }

            target.setShiftKeyDown(controller.isShiftKeyDown());
            target.setSprinting(controller.isSprinting());
            if (controller.getDeltaMovement().y > 0.25 && target.onGround()) {
                target.jumpFromGround();
            }
        }
    }
}
