package com.maordobo.jupiterincident;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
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
            if (!ensureStructure(level, pos)) {
                player.sendSystemMessage(Component.translatable("message.jupiter_incident.space_ship.obstructed"));
                return InteractionResult.FAIL;
            }
        }

        interactWithShip(level, pos, player);
        return InteractionResult.SUCCESS;
    }

    void interactWithShip(Level level, BlockPos pos, Player player) {
        ensureInterior(level, pos);
        if (isInside(player, pos)) {
            if (player.isShiftKeyDown()) {
                player.teleportTo(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + MAX_OFFSET + 0.5);
                player.sendSystemMessage(Component.translatable("message.jupiter_incident.space_ship.exit"));
            } else if (player instanceof ServerPlayer serverPlayer) {
                SpaceShipTravelManager.begin((ServerLevel) level, pos, serverPlayer);
            }
            return;
        }

        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        if (!SpaceShipTravelManager.canBoard(serverLevel, pos, serverPlayer)) {
            return;
        }
        if (SpaceShipTravelManager.getPassengers(serverLevel, pos) >= SpaceShipTravelManager.MAX_PASSENGERS) {
            player.sendSystemMessage(Component.translatable("message.jupiter_incident.space_ship.full"));
            return;
        }

        player.teleportTo(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
        player.sendSystemMessage(Component.translatable("message.jupiter_incident.space_ship.enter"));
        SpaceShipTravelManager.begin(serverLevel, pos, serverPlayer);
    }

    boolean isBuilt(Level level, BlockPos pos) {
        return level.getBlockState(pos.offset(0, INTERIOR_HEIGHT + 1, 0)).is(hull.get());
    }

    boolean isInside(Entity entity, BlockPos corePos) {
        double x = entity.getX() - (corePos.getX() + 0.5);
        double z = entity.getZ() - (corePos.getZ() + 0.5);
        double y = entity.getY() - corePos.getY();
        return Math.abs(x) < 5.5 && Math.abs(z) < 5.5 && y > 0.5 && y < INTERIOR_HEIGHT + 1.0;
    }

    static BlockPos findCore(Level level, BlockPos around) {
        Block coreBlock = JupiterIncidentMod.SPACE_SHIP.get();
        for (BlockPos candidate : BlockPos.betweenClosed(
                around.offset(-6, -5, -6),
                around.offset(6, 5, 6)
        )) {
            BlockState candidateState = level.getBlockState(candidate);
            if (candidateState.getBlock() instanceof SpaceShipBlock core
                    && candidateState.is(coreBlock)
                    && core.isBuilt(level, candidate)) {
                return candidate.immutable();
            }
        }
        return null;
    }

    public boolean ensureStructure(Level level, BlockPos corePos) {
        if (isBuilt(level, corePos)) {
            ensureInterior(level, corePos);
            return true;
        }
        if (!hasRoom(level, corePos)) {
            return false;
        }
        if (!level.getBlockState(corePos).is(this)) {
            level.setBlock(corePos, defaultBlockState(), 3);
        }
        build(level, corePos);
        return true;
    }

    private void ensureInterior(Level level, BlockPos corePos) {
        if (!level.getBlockState(corePos.offset(-3, INTERIOR_HEIGHT + 1, -3)).is(Blocks.SEA_LANTERN)) {
            decorateInterior(level, corePos);
        }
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

        decorateInterior(level, corePos);
    }

    private void decorateInterior(Level level, BlockPos corePos) {
        BlockState seatState = Blocks.POLISHED_BLACKSTONE_STAIRS.defaultBlockState();
        BlockState consoleState = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState screenState = Blocks.CYAN_STAINED_GLASS.defaultBlockState();
        BlockState carpetState = Blocks.LIGHT_BLUE_CARPET.defaultBlockState();
        BlockState lightState = Blocks.SEA_LANTERN.defaultBlockState();

        for (int x : new int[]{-4, 4}) {
            for (int z : new int[]{-3, -1, 1, 3}) {
                level.setBlock(corePos.offset(x, 1, z), seatState, 3);
            }
        }

        for (int x : new int[]{-2, 2}) {
            for (int z : new int[]{-3, 3}) {
                level.setBlock(corePos.offset(x, 1, z), consoleState, 3);
                level.setBlock(corePos.offset(x, 2, z), screenState, 3);
            }
        }

        for (int z = -4; z <= 4; z++) {
            if (z != 0) {
                level.setBlock(corePos.offset(0, 1, z), carpetState, 3);
            }
        }

        for (int x : new int[]{-3, 3}) {
            for (int z : new int[]{-3, 3}) {
                level.setBlock(corePos.offset(x, INTERIOR_HEIGHT + 1, z), lightState, 3);
            }
        }
    }

    private boolean isCorner(int x, int z) {
        return (x == MIN_OFFSET || x == MAX_OFFSET) && (z == MIN_OFFSET || z == MAX_OFFSET);
    }
}
