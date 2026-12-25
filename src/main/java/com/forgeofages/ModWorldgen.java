package com.forgeofages;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModWorldgen {
    static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, ForgeOfAges.ID);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> SKY_ISLAND =
            FEATURES.register("sky_island", () -> new SkyIslandFeature(NoneFeatureConfiguration.CODEC));

    public static void register(IEventBus bus) { FEATURES.register(bus); }
}
