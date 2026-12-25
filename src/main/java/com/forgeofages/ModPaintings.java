package com.forgeofages;

import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class ModPaintings {
    static final DeferredRegister<PaintingVariant> VARIANTS = DeferredRegister.create(ForgeRegistries.PAINTING_VARIANTS, ForgeOfAges.ID);
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ForgeOfAges.ID);

    public static final RegistryObject<Block> TABLE = ForgeOfAges.BLOCKS.register("painting_table",
            () -> new PaintingTableBlock(BlockBehaviour.Properties.copy(Blocks.CRAFTING_TABLE)));
    public static final RegistryObject<MenuType<PaintingTableMenu>> MENU = MENUS.register("painting_table",
            () -> new MenuType<>(PaintingTableMenu::new, FeatureFlags.VANILLA_SET));

    static {
        ForgeOfAges.ITEMS.register("painting_table", () -> new BlockItem(TABLE.get(), new Item.Properties()));
        loadCustom();
    }

    /** Свои картины читаются из custom_paintings.txt: имя, ширина и высота в блоках. */
    private static void loadCustom() {
        try (InputStream in = ModPaintings.class.getResourceAsStream("/custom_paintings.txt")) {
            if (in == null) return;
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\\s+");
                if (p.length < 3) continue;
                final String name = p[0].toLowerCase();
                final int w = Integer.parseInt(p[1]) * 16, h = Integer.parseInt(p[2]) * 16;
                VARIANTS.register(name, () -> new PaintingVariant(w, h));
            }
        } catch (Exception ignored) {
        }
    }

    public static void register(IEventBus bus) {
        VARIANTS.register(bus);
        MENUS.register(bus);
    }
}
