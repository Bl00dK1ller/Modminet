package com.forgeofages;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.Locale;

public enum ModArmor implements ArmorMaterial {
    // durability multiplier, defense {helmet, chestplate, leggings, boots}, enchant, toughness, repair item
    FLINT(9, new int[]{1, 3, 2, 1}, 8, 0F, "minecraft:flint"),
    COPPER(12, new int[]{2, 5, 4, 1}, 12, 0F, "minecraft:copper_ingot"),
    BRONZE(17, new int[]{2, 6, 5, 2}, 10, 0F, "forgeofages:bronze_ingot"),
    STEEL(22, new int[]{3, 7, 6, 3}, 12, 1F, "forgeofages:steel_ingot"),
    SILVER(19, new int[]{3, 6, 5, 2}, 20, 0F, "forgeofages:silver_ingot"),
    RUBY(26, new int[]{3, 7, 6, 3}, 14, 1F, "forgeofages:ruby"),
    MYTHRIL(36, new int[]{3, 8, 6, 3}, 18, 2.5F, "forgeofages:mythril_ingot"),
    AETHERIUM(56, new int[]{4, 9, 7, 4}, 22, 3F, "forgeofages:aetherium_ingot"),
    TEMPERED_AETHERIUM(75, new int[]{4, 10, 7, 4}, 24, 3.5F, "forgeofages:tempered_aetherium");

    private static final int[] BASE = {11, 16, 15, 13};
    private final int mult, enchant; private final int[] defense; private final float toughness; private final String repair;

    ModArmor(int mult, int[] defense, int enchant, float toughness, String repair) {
        this.mult = mult; this.defense = defense; this.enchant = enchant; this.toughness = toughness; this.repair = repair;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    @Override public int getDurabilityForType(ArmorItem.Type t) { return BASE[t.ordinal()] * mult; }
    @Override public int getDefenseForType(ArmorItem.Type t) { return defense[t.ordinal()]; }
    @Override public int getEnchantmentValue() { return enchant; }
    @Override public SoundEvent getEquipSound() { return this == FLINT ? SoundEvents.ARMOR_EQUIP_LEATHER : (ordinal() >= AETHERIUM.ordinal() ? SoundEvents.ARMOR_EQUIP_NETHERITE : SoundEvents.ARMOR_EQUIP_IRON); }
    @Override public Ingredient getRepairIngredient() {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(repair));
        return Ingredient.of(item == null ? Items.AIR : item);
    }
    @Override public String getName() { return ForgeOfAges.ID + ":" + id(); }
    @Override public float getToughness() { return toughness; }
    @Override public float getKnockbackResistance() { return 0F; }
}
