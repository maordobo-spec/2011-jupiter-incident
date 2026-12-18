package com.maordobo.jupiterincident;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class SpaceShipBlock extends Block {
    private static final int MIN_OFFSET = -5;
    private static final int MAX_OFFSET = 6;
    private static final int INTERIOR_HEIGHT = 3;
    private final Supplier<? extends Block> hull;

    public SpaceShipBlock(BlockBehaviour.Properties properties, Supplier<? extends Block> hull) {
        super(properties);
        this.hull = hull;
    }

    @Override
    public InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hit
    ) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (!isBuilt(level, pos)) {
            if (!hasRoom(level, pos)) {
                player.sendSystemMessage(Component.translatable("message.jupiter_incident.space_ship.obstructed"));
                return InteractionResult.FAIL;
            }
            build(level, pos);
            player.teleportTo(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
            player.sendSystemMessage(Component.translatable("message.jupiter_incident.space_ship.enter"));
            return InteractionResult.SUCCESS;
        }

        toggleEntry(level, pos, player);
        return InteractionResult.SUCCESS;
    }

    void toggleEntry(Level level, BlockPos pos, Player player) {
        if (isInside(player, pos)) {
            player.teleportTo(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + MAX_OFFSET + 0.5);
            player.sendSystemMessage(Component.translatable("message.jupiter_incident.space_ship.exit"));
            return;
        }

        player.teleportTo(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
        player.sendSystemMessage(Component.translatable("message.jupiter_incident.space_ship.enter"));
    }

    boolean isBuilt(Level level, BlockPos pos) {
        return level.getBlockState(pos.offset(0, INTERIOR_HEIGHT + 1, 0)).is(hull.get());
    }

    private boolean hasRoom(Level level, BlockPos pos) {
        for (int x = MIN_OFFSET; x <= MAX_OFFSET; x++) {
            for (int z = MIN_OFFSET; z <= MAX_OFFSET; z++) {
                for (int y = 1; y <= INTERIOR_HEIGHT + 1; y++) {
                    BlockPos checkPos = pos.offset(x, y, z);
                    if (!level.getBlockState(checkPos).canBeReplaced()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private void build(Level level, BlockPos corePos) {
        BlockState hullState = hull.get().defaultBlockState();
        BlockState windowState = Blocks.CYAN_STAINED_GLASS.defaultBlockState();

        for (int x = MIN_OFFSET; x <= MAX_OFFSET; x++) {
            for (int z = MIN_OFFSET; z <= MAX_OFFSET; z++) {
                BlockPos floorPos = corePos.offset(x, 0, z);
                if (x != 0 || z != 0) {
                    level.setBlock(floorPos, hullState, 3);
                }

                level.setBlock(corePos.offset(x, INTERIOR_HEIGHT + 1, z), hullState, 3);
                boolean wall = x == MIN_OFFSET || x == MAX_OFFSET || z == MIN_OFFSET || z == MAX_OFFSET;
                if (!wall) {
                    continue;
                }

                for (int y = 1; y <= INTERIOR_HEIGHT; y++) {
                    boolean entrance = z == MAX_OFFSET && (x == 0 || x == 1);
                    if (entrance) {
                        continue;
                    }

                    BlockState wallState = y == 2 && !isCorner(x, z) ? windowState : hullState;
                    level.setBlock(corePos.offset(x, y, z), wallState, 3);
                }
            }
        }
    }

    private boolean isInside(Player player, BlockPos corePos) {
        double x = player.getX() - (corePos.getX() + 0.5);
        double z = player.getZ() - (corePos.getZ() + 0.5);
        double y = player.getY() - corePos.getY();
        return Math.abs(x) < 5.5 && Math.abs(z) < 5.5 && y > 0.5 && y < INTERIOR_HEIGHT + 1.0;
    }

    private boolean isCorner(int x, int z) {
        return (x == MIN_OFFSET || x == MAX_OFFSET) && (z == MIN_OFFSET || z == MAX_OFFSET);
    }
}
