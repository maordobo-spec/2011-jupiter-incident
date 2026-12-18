package com.jupiter2011.incident;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ServerChatEvent;

public class WhisperChatHandler {

    @SubscribeEvent
    public void onServerChat(ServerChatEvent event) {
        String raw = event.getRawText();
        if (raw == null || !raw.regionMatches(true, 0, "//S ", 0, 4)) {
            return;
        }

        event.setCanceled(true);

        ServerPlayer sender = event.getPlayer();
        MinecraftServer server = sender.getServer();
        if (server == null) {
            return;
        }

        String rest = raw.substring(4).trim();
        int spaceIdx = rest.indexOf(' ');
        if (spaceIdx <= 0 || spaceIdx == rest.length() - 1) {
            sender.sendSystemMessage(
                Component.literal("Usage: //S <player> <message>").withStyle(ChatFormatting.RED)
            );
            return;
        }

        String targetName = rest.substring(0, spaceIdx);
        String message = rest.substring(spaceIdx + 1).trim();

        ServerPlayer target = server.getPlayerList().getPlayerByName(targetName);
        if (target == null) {
            sender.sendSystemMessage(
                Component.literal("Player '" + targetName + "' is not online.").withStyle(ChatFormatting.RED)
            );
            return;
        }

        target.sendSystemMessage(
            Component.literal("[Whisper from " + sender.getName().getString() + "] " + message)
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.ITALIC)
        );
        sender.sendSystemMessage(
            Component.literal("[Whisper to " + target.getName().getString() + "] " + message)
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
        );
    }
}
