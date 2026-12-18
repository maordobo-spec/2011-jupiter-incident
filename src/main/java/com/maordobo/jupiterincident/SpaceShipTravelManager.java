package com.maordobo.jupiterincident;

import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class SpaceShipTravelManager {
    public static final int MAX_PASSENGERS = 20;
    private static final int COUNTDOWN_TICKS = 20 * 20;
    private static final BlockPos SPACE_SHIP_CORE = new BlockPos(0, 65, 0);

    private static ServerLevel sourceLevel;
    private static BlockPos sourceShip;
    private static int remainingTicks;

    private SpaceShipTravelManager() {}

    public static boolean canBoard(ServerLevel level, BlockPos shipPos, ServerPlayer player) {
        if (sourceLevel != null && (sourceLevel != level || !sourceShip.equals(shipPos))) {
            player.sendSystemMessage(Component.translatable("message.jupiter_incident.space_ship.busy"));
            return false;
        }
        if (getDestination(level) == null) {
            player.sendSystemMessage(Component.translatable("message.jupiter_incident.space_ship.dimension_missing"));
            return false;
        }
        return true;
    }

    public static void begin(ServerLevel level, BlockPos shipPos, ServerPlayer player) {
        if (sourceLevel != null) {
            if (sourceLevel == level && sourceShip.equals(shipPos)) {
                showCountdown(player, remainingTicks);
            } else {
                player.sendSystemMessage(Component.translatable("message.jupiter_incident.space_ship.busy"));
            }
            return;
        }

        if (getDestination(level) == null) {
            player.sendSystemMessage(Component.translatable("message.jupiter_incident.space_ship.dimension_missing"));
            return;
        }

        sourceLevel = level;
        sourceShip = shipPos.immutable();
        remainingTicks = COUNTDOWN_TICKS;
        broadcast(Component.translatable("message.jupiter_incident.space_ship.launch_started"));
        broadcastCountdown();
    }

    public static int getPassengers(ServerLevel level, BlockPos shipPos) {
        SpaceShipBlock core = JupiterIncidentMod.SPACE_SHIP.get();
        return (int) level.players().stream()
                .filter(player -> player.isAlive() && !player.isSpectator())
                .filter(player -> core.isInside(player, shipPos))
                .count();
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        if (sourceLevel == null) {
            return;
        }
        if (sourceLevel.getServer() != event.getServer()) {
            clearSession();
            return;
        }

        if (getPassengers(sourceLevel, sourceShip) == 0) {
            clearSession();
            return;
        }

        remainingTicks--;
        if (remainingTicks <= 0) {
            complete();
        } else if (remainingTicks % 20 == 0) {
            broadcastCountdown();
        }
    }

    private static void complete() {
        List<ServerPlayer> passengers = passengers();
        ServerLevel destination = getDestination(sourceLevel);
        if (destination == null) {
            broadcast(Component.translatable("message.jupiter_incident.space_ship.dimension_missing"));
            clearSession();
            return;
        }

        boolean goingToSpace = destination.dimension().equals(JupiterIncidentMod.SPACE_DIMENSION);
        if (goingToSpace && !prepareSpaceShip(destination)) {
            broadcast(Component.translatable("message.jupiter_incident.space_ship.destination_blocked"));
            clearSession();
            return;
        }

        BlockPos arrival = goingToSpace ? SPACE_SHIP_CORE : destination.getSharedSpawnPos();
        for (int i = 0; i < passengers.size(); i++) {
            ServerPlayer passenger = passengers.get(i);
            int column = i % 5;
            int row = i / 5;
            double x = arrival.getX() + 0.5 + column - 2;
            double z = arrival.getZ() + 0.5 + row - 2;
            double y = arrival.getY() + 1.0;
            passenger.teleportTo(destination, x, y, z, Set.of(), passenger.getYRot(), passenger.getXRot());
            passenger.sendSystemMessage(Component.translatable(
                    goingToSpace
                            ? "message.jupiter_incident.space_ship.arrived_space"
                            : "message.jupiter_incident.space_ship.arrived_overworld"
            ));
        }
        clearSession();
    }

    private static boolean prepareSpaceShip(ServerLevel level) {
        for (int x = -1; x <= 0; x++) {
            for (int z = -1; z <= 0; z++) {
                level.getChunk(x, z);
            }
        }

        SpaceShipBlock core = JupiterIncidentMod.SPACE_SHIP.get();
        return core.ensureStructure(level, SPACE_SHIP_CORE);
    }

    private static ServerLevel getDestination(ServerLevel source) {
        if (source.dimension().equals(JupiterIncidentMod.SPACE_DIMENSION)) {
            return source.getServer().overworld();
        }
        return source.getServer().getLevel(JupiterIncidentMod.SPACE_DIMENSION);
    }

    private static List<ServerPlayer> passengers() {
        if (sourceLevel == null || sourceShip == null) {
            return List.of();
        }
        SpaceShipBlock core = JupiterIncidentMod.SPACE_SHIP.get();
        return sourceLevel.players().stream()
                .filter(player -> player.isAlive() && !player.isSpectator())
                .filter(player -> core.isInside(player, sourceShip))
                .toList();
    }

    private static void broadcastCountdown() {
        for (ServerPlayer passenger : passengers()) {
            showCountdown(passenger, remainingTicks);
        }
    }

    private static void showCountdown(ServerPlayer player, int ticks) {
        int seconds = (ticks + 19) / 20;
        player.displayClientMessage(
                Component.translatable("message.jupiter_incident.space_ship.countdown", seconds),
                true
        );
    }

    private static void broadcast(Component message) {
        for (ServerPlayer passenger : passengers()) {
            passenger.sendSystemMessage(message);
        }
    }

    private static void clearSession() {
        sourceLevel = null;
        sourceShip = null;
        remainingTicks = 0;
    }
}
