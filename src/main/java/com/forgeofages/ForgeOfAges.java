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

@Mod(ForgeOfAges.ID)
public class ForgeOfAges {
    public static final String ID = "forgeofages";
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public ForgeOfAges() {
        for (String n : new String[]{"raw_tin","tin_ingot","raw_silver","silver_ingot","ruby","raw_mythril","mythril_ingot","bronze_ingot","raw_steel","steel_ingot","upgrade_plate"})
            ITEMS.register(n, () -> new Item(new Item.Properties()));
        for (String n : new String[]{"tin_ore","silver_ore","deepslate_silver_ore","ruby_ore","deepslate_ruby_ore","deepslate_mythril_ore"}) {
            RegistryObject<Block> b = BLOCKS.register(n, () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(
                    n.startsWith("deepslate") ? Blocks.DEEPSLATE_IRON_ORE : Blocks.IRON_ORE),
                    n.contains("ruby") ? UniformInt.of(3, 7) : ConstantInt.of(0)));
            ITEMS.register(n, () -> new BlockItem(b.get(), new Item.Properties()));
        }
        for (ModTier t : ModTier.values()) {
            String p = t.id() + "_";
            ITEMS.register(p + "sword", () -> new SwordItem(t, 3, t.speedMod(-2.4F), new Item.Properties()));
            ITEMS.register(p + "pickaxe", () -> new PickaxeItem(t, 1, t.speedMod(-2.8F), new Item.Properties()));
            ITEMS.register(p + "axe", () -> new AxeItem(t, 6.0F, t.speedMod(-3.1F), new Item.Properties()));
            ITEMS.register(p + "shovel", () -> new ShovelItem(t, 1.5F, t.speedMod(-3.0F), new Item.Properties()));
            ITEMS.register(p + "hoe", () -> new HoeItem(t, -(int) t.getAttackDamageBonus(), t.speedMod(-1.0F), new Item.Properties()));
        }
        for (ModArmor m : ModArmor.values())
            for (ArmorItem.Type t : ArmorItem.Type.values())
                ITEMS.register(m.id() + "_" + t.getName(), () -> new ArmorItem(m, t, new Item.Properties()));
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + ID))
                .icon(() -> new ItemStack(ITEMS.getEntries().iterator().next().get()))
                .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
                .build());
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
