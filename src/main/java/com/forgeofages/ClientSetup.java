package com.forgeofages;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ForgeOfAges.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> {
            MenuScreens.register(ModStations.MENU.get(), StationScreen::new);
            MenuScreens.register(ModPaintings.MENU.get(), PaintingTableScreen::new);
            net.minecraft.world.item.Item compass = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(ForgeOfAges.ID, "island_compass"));
            net.minecraft.client.renderer.item.ItemProperties.register(compass, new net.minecraft.resources.ResourceLocation(ForgeOfAges.ID, "angle"),
                    new net.minecraft.client.renderer.item.CompassItemPropertyFunction((level, stack, entity) -> {
                        net.minecraft.nbt.CompoundTag t = stack.getTag();
                        if (t == null || !t.contains("IslandX")) return null;
                        return net.minecraft.core.GlobalPos.of(level.dimension(), new net.minecraft.core.BlockPos(t.getInt("IslandX"), 0, t.getInt("IslandZ")));
                    }));
        });
    }
}
