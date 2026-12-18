package com.maordobo.jupiterincident;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Husk;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@Mod(JupiterIncidentMod.MOD_ID)
public final class JupiterIncidentMod {
    public static final String MOD_ID = "jupiter_incident";
    public static final ResourceKey<Level> SPACE_DIMENSION = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "space")
    );

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<KeyHusk>> KEY_HUSK = ENTITY_TYPES.register(
            "key_husk",
            () -> EntityType.Builder.of(KeyHusk::new, MobCategory.MONSTER)
                    .sized(0.7F, 1.8F)
                    .clientTrackingRange(8)
                    .build("key_husk")
    );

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

    public static final DeferredItem<BlockItem> SPACE_SHIP_HULL_ITEM =
            ITEMS.registerSimpleBlockItem("space_ship_hull", SPACE_SHIP_HULL);

    public static final DeferredItem<BlockItem> SPACE_SHIP_ITEM =
            ITEMS.registerSimpleBlockItem("space_ship", SPACE_SHIP);

    public static final DeferredBlock<Block> SPB = BLOCKS.registerSimpleBlock(
            "spb",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.GLASS)
    );

    public static final DeferredItem<BlockItem> SPB_ITEM =
            ITEMS.registerSimpleBlockItem("spb", SPB);

    public JupiterIncidentMod(IEventBus modEventBus, ModContainer modContainer) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        ENTITY_TYPES.register(modEventBus);
        modEventBus.register(this);
        NeoForge.EVENT_BUS.addListener(SpaceShipTravelManager::onServerTick);
        NeoForge.EVENT_BUS.addListener(KeyHuskSpawner::onServerTick);
        modEventBus.addListener(this::addCreative);
    }

    @SubscribeEvent
    public void registerEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(KEY_HUSK.get(), Husk.createAttributes().build());
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.BUILDING_BLOCKS)) {
            event.accept(SPACE_SHIP_ITEM.get());
            event.accept(SPACE_SHIP_HULL_ITEM.get());
            event.accept(SPB_ITEM.get());
        }
    }
}

