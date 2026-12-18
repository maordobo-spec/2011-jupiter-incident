package com.maordobo.jupiterincident;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

@Mod(JupiterIncidentMod.MOD_ID)
public final class JupiterIncidentMod {
    public static final String MOD_ID = "jupiter_incident";

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(MOD_ID);

    public static final DeferredBlock<Block> SPACE_SHIP_HULL = BLOCKS.register(
            "space_ship_hull",
            () -> new SpaceShipHullBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(8.0F, 12.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.METAL)
            )
    );

    public static final DeferredBlock<SpaceShipBlock> SPACE_SHIP = BLOCKS.register(
            "space_ship",
            () -> new SpaceShipBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(8.0F, 12.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.METAL),
                    SPACE_SHIP_HULL
            )
    );

    public static final DeferredItem<BlockItem> SPACE_SHIP_ITEM =
            ITEMS.registerSimpleBlockItem("space_ship", SPACE_SHIP);

    public JupiterIncidentMod(IEventBus modEventBus, ModContainer modContainer) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }
}

