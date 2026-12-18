package com.maordobo.jupiterincident;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class KeyHuskSpawner {
    private static final int TICKS_PER_SCAN = 20;
    private static final int SPAWN_INTERVAL_TICKS = 20 * 60 * 2;
    private static final int MAX_KEY_HUSKS_PER_SHIP = 2;
    private static int scanTicks;
    private static int spawnTicks = SPAWN_INTERVAL_TICKS;
    private static MinecraftServer trackedServer;

    private KeyHuskSpawner() {}

    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (trackedServer != server) {
            trackedServer = server;
            scanTicks = 0;
            spawnTicks = SPAWN_INTERVAL_TICKS;
        }
        if (++scanTicks < TICKS_PER_SCAN) {
            return;
        }
        scanTicks = 0;
        spawnTicks -= TICKS_PER_SCAN;

        for (ServerLevel level : event.getServer().getAllLevels()) {
            Set<BlockPos> occupiedShips = findOccupiedShips(level);
            for (BlockPos corePos : occupiedShips) {
                convertHusks(level, corePos);
                if (spawnTicks <= 0) {
                    spawnKeyHusk(level, corePos);
                }
            }
        }

        if (spawnTicks <= 0) {
            spawnTicks = SPAWN_INTERVAL_TICKS;
        }
    }

    private static Set<BlockPos> findOccupiedShips(ServerLevel level) {
        Set<BlockPos> ships = new HashSet<>();
        SpaceShipBlock shipBlock = JupiterIncidentMod.SPACE_SHIP.get();
        for (ServerPlayer player : level.players()) {
            BlockPos corePos = SpaceShipBlock.findCore(level, player.blockPosition());
            if (corePos != null && shipBlock.isInside(player, corePos)) {
                ships.add(corePos);
            }
        }
        return ships;
    }

    private static void convertHusks(ServerLevel level, BlockPos corePos) {
        SpaceShipBlock shipBlock = JupiterIncidentMod.SPACE_SHIP.get();
        for (Husk husk : level.getEntitiesOfClass(Husk.class, shipBounds(corePos))) {
            if (husk.getType() == JupiterIncidentMod.KEY_HUSK.get()
                    || !shipBlock.isInside(husk, corePos)) {
                continue;
            }

            KeyHusk replacement = JupiterIncidentMod.KEY_HUSK.get().create(level);
            if (replacement == null) {
                continue;
            }

            replacement.moveTo(husk.getX(), husk.getY(), husk.getZ(), husk.getYRot(), husk.getXRot());
            replacement.setHealth(Math.min(husk.getHealth(), replacement.getMaxHealth()));
            replacement.setCustomName(husk.getCustomName());
            replacement.setCustomNameVisible(husk.isCustomNameVisible());
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                replacement.setItemSlot(slot, husk.getItemBySlot(slot).copy());
            }

            if (level.addFreshEntity(replacement)) {
                husk.discard();
            } else {
                replacement.discard();
            }
        }
    }

    private static void spawnKeyHusk(ServerLevel level, BlockPos corePos) {
        if (level.getRandom().nextInt(3) != 0
                || level.getEntitiesOfClass(KeyHusk.class, shipBounds(corePos)).size() >= MAX_KEY_HUSKS_PER_SHIP) {
            return;
        }

        for (int attempt = 0; attempt < 8; attempt++) {
            BlockPos spawnPos = corePos.offset(
                    level.getRandom().nextInt(7) - 3,
                    1,
                    level.getRandom().nextInt(7) - 3
            );
            if (!level.getBlockState(spawnPos).isAir()
                    || !level.getBlockState(spawnPos.above()).isAir()
                    || level.getBlockState(spawnPos.below()).isAir()) {
                continue;
            }

            KeyHusk keyHusk = JupiterIncidentMod.KEY_HUSK.get().spawn(level, spawnPos, MobSpawnType.EVENT);
            if (keyHusk == null) {
                continue;
            }
            announceSpawn(level, corePos);
            return;
        }
    }

    private static void announceSpawn(ServerLevel level, BlockPos corePos) {
        Component message = Component.translatable("message.jupiter_incident.key_husk.spawned");
        SpaceShipBlock shipBlock = JupiterIncidentMod.SPACE_SHIP.get();
        for (ServerPlayer player : level.players()) {
            if (shipBlock.isInside(player, corePos)) {
                player.sendSystemMessage(message);
            }
        }
    }

    private static AABB shipBounds(BlockPos corePos) {
        return new AABB(
                corePos.getX() - 5.5,
                corePos.getY() + 0.5,
                corePos.getZ() - 5.5,
                corePos.getX() + 6.5,
                corePos.getY() + 4.0,
                corePos.getZ() + 6.5
        );
    }
}
