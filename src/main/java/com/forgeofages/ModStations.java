package com.forgeofages;

import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModStations {
    static final DeferredRegister<BlockEntityType<?>> BE = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ForgeOfAges.ID);
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ForgeOfAges.ID);

    public static final RegistryObject<Block> BLAST = station("blast_furnace_2", StationType.BLAST);
    public static final RegistryObject<Block> STAR = station("star_forge", StationType.STAR);
    public static final RegistryObject<Block> AETHER = station("aether_forge", StationType.AETHER);

    public static final RegistryObject<BlockEntityType<StationBlockEntity>> STATION_BE = BE.register("station",
            () -> BlockEntityType.Builder.of(StationBlockEntity::new, BLAST.get(), STAR.get(), AETHER.get()).build(null));
    public static final RegistryObject<MenuType<StationMenu>> MENU = MENUS.register("station",
            () -> IForgeMenuType.create(StationMenu::new));

    private static RegistryObject<Block> station(String name, StationType type) {
        RegistryObject<Block> b = ForgeOfAges.BLOCKS.register(name,
                () -> new StationBlock(type, BlockBehaviour.Properties.copy(Blocks.BLAST_FURNACE).lightLevel(state -> 0)));
        ForgeOfAges.ITEMS.register(name, () -> new BlockItem(b.get(), new Item.Properties()));
        return b;
    }

    public static void register(IEventBus bus) {
        BE.register(bus);
        MENUS.register(bus);
    }
}
