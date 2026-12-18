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

        BlockPos corePos = SpaceShipBlock.findCore(level, pos);
        if (corePos != null) {
            SpaceShipBlock core = (SpaceShipBlock) level.getBlockState(corePos).getBlock();
            core.interactWithShip(level, corePos, player);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
