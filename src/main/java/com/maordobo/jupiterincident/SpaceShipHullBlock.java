package com.maordobo.jupiterincident;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class SpaceShipHullBlock extends Block {
    public SpaceShipHullBlock(BlockBehaviour.Properties properties) {
        super(properties);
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

        Block coreBlock = JupiterIncidentMod.SPACE_SHIP.get();
        for (BlockPos candidate : BlockPos.betweenClosed(pos.offset(-6, -5, -6), pos.offset(6, 5, 6))) {
            BlockState candidateState = level.getBlockState(candidate);
            if (candidateState.getBlock() instanceof SpaceShipBlock core
                    && candidateState.is(coreBlock)
                    && core.isBuilt(level, candidate)) {
                core.interactWithShip(level, candidate, player);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}
