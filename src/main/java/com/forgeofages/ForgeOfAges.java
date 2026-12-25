package com.forgeofages;

import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import java.util.function.Supplier;

@Mod(ForgeOfAges.ID)
public class ForgeOfAges {
    public static final String ID = "forgeofages";
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public ForgeOfAges() {
        for (String n : new String[]{"raw_tin","tin_ingot","raw_silver","silver_ingot","ruby","raw_mythril","mythril_ingot","bronze_ingot","raw_steel","steel_ingot","upgrade_plate","star_dust","star_fragment","star_heart","aetherium_ingot","tempered_aetherium","aetherium_core","slag"})
            ITEMS.register(n, () -> new Item(new Item.Properties()));
        for (String n : new String[]{"tin_ore","silver_ore","deepslate_silver_ore","ruby_ore","deepslate_ruby_ore","deepslate_mythril_ore"}) {
            RegistryObject<Block> b = BLOCKS.register(n, () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(
                    n.startsWith("deepslate") ? Blocks.DEEPSLATE_IRON_ORE : Blocks.IRON_ORE),
                    n.contains("ruby") ? UniformInt.of(3, 7) : ConstantInt.of(0)));
            ITEMS.register(n, () -> new BlockItem(b.get(), new Item.Properties()));
        }
        for (ModTier t : ModTier.values()) {
            String p = t.id() + "_";
            ITEMS.register(p + "sword", () -> new SwordItem(t, 3, t.speedMod(-2.4F), props(t.gate >= 8)));
            ITEMS.register(p + "pickaxe", () -> new PickaxeItem(t, 1, t.speedMod(-2.8F), props(t.gate >= 8)));
            ITEMS.register(p + "axe", () -> new AxeItem(t, t.gate >= 8 ? 5.0F : 6.0F, t.speedMod(-3.1F), props(t.gate >= 8)));
            ITEMS.register(p + "shovel", () -> new ShovelItem(t, 1.5F, t.speedMod(-3.0F), props(t.gate >= 8)));
            ITEMS.register(p + "hoe", () -> new HoeItem(t, -(int) t.getAttackDamageBonus(), t.speedMod(-1.0F), props(t.gate >= 8)));
        }
        for (ModArmor m : ModArmor.values())
            for (ArmorItem.Type t : ArmorItem.Type.values())
                ITEMS.register(m.id() + "_" + t.getName(), () -> new ArmorItem(m, t, props(m.ordinal() >= ModArmor.AETHERIUM.ordinal())));
        ITEMS.register("wooden_bat", () -> new BatItem(new Item.Properties().durability(180), 1.0, -3.2, 1.6F, 6));
        ITEMS.register("steel_bat", () -> new BatItem(new Item.Properties().durability(600), 1.0, -3.2, 2.4F, 9));
        ITEMS.register("star_bat", () -> new BatItem(new Item.Properties().durability(1800).fireResistant(), 2.0, -3.0, 3.4F, 12));
        ITEMS.register("sticky_paw", () -> new StickyPawItem(new Item.Properties().durability(250)));
        ITEMS.register("wind_feather", () -> new Item(new Item.Properties().stacksTo(1)));
        reg("sky_ore", () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.IRON_ORE), net.minecraft.util.valueproviders.UniformInt.of(1, 3)));
        ITEMS.register("island_compass", () -> new IslandCompassItem(new Item.Properties().stacksTo(1)));
        ITEMS.register("star_apple", () -> new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
                .nutrition(4).saturationMod(1.2F).alwaysEat()
                .effect(() -> new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 6000), 1.0F)
                .effect(() -> new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 2400), 1.0F).build())));
        ITEMS.register("star_bread", () -> new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
                .nutrition(8).saturationMod(1.0F)
                .effect(() -> new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 4800), 1.0F)
                .effect(() -> new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.JUMP, 4800), 1.0F).build())));
        ITEMS.register("star_charge", () -> new Item(new Item.Properties()));
        reg("star_obsidian", () -> new Block(BlockBehaviour.Properties.copy(Blocks.OBSIDIAN).strength(75.0F, 1800.0F)));
        reg("waste_rock", () -> new Block(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)));
        reg("abyss_stone", () -> new Block(BlockBehaviour.Properties.copy(Blocks.OBSIDIAN)));
        reg("star_bricks", () -> new Block(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_BRICKS)));
        reg("star_lantern", () -> new Block(BlockBehaviour.Properties.copy(Blocks.GLOWSTONE).lightLevel(s -> 15)));
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + ID))
                .icon(() -> new ItemStack(ITEMS.getEntries().iterator().next().get()))
                .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
                .build());
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModStations.register(bus);
        ModPaintings.register(bus);
        ModWorldgen.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }

    private static void reg(String n, Supplier<Block> sup) {
        RegistryObject<Block> b = BLOCKS.register(n, sup);
        ITEMS.register(n, () -> new BlockItem(b.get(), new Item.Properties()));
    }

    private static Item.Properties props(boolean fireproof) {
        Item.Properties p = new Item.Properties();
        return fireproof ? p.fireResistant() : p;
    }
}
