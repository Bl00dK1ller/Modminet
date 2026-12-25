package com.forgeofages;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;
import java.util.Locale;

public enum ModTier implements Tier {
    // vanillaLevel, gateLevel, uses, speed, damage, enchant, attackSpeedBonus, repair
    FLINT(0, 0, 90, 3F, 0.5F, 8, 1.0F, "minecraft:flint"),
    COPPER(1, 2, 190, 5F, 1.5F, 12, 1.0F, "minecraft:copper_ingot"),
    BRONZE(2, 4, 400, 6.5F, 2.2F, 12, 1.0F, "forgeofages:bronze_ingot"),
    STEEL(2, 4, 650, 7F, 2.5F, 12, 1.15F, "forgeofages:steel_ingot"),
    SILVER(2, 5, 500, 7F, 2.0F, 20, 1.0F, "forgeofages:silver_ingot"),
    RUBY(2, 5, 900, 7.5F, 2.8F, 14, 1.05F, "forgeofages:ruby"),
    MYTHRIL(4, 7, 1900, 8.5F, 3.5F, 18, 1.0F, "forgeofages:mythril_ingot"),
    AETHERIUM(4, 8, 2800, 12F, 6F, 22, 1.0F, "forgeofages:aetherium_ingot"),
    TEMPERED_AETHERIUM(4, 8, 3500, 15F, 7F, 24, 1.0F, "forgeofages:tempered_aetherium");

    private final int level, uses, enchant;
    public final int gate;
    private final float speed, damage, attackSpeed;
    private final String repair;

    ModTier(int level, int gate, int uses, float speed, float damage, int enchant, float attackSpeed, String repair) {
        this.level = level; this.gate = gate; this.uses = uses; this.speed = speed;
        this.damage = damage; this.enchant = enchant; this.attackSpeed = attackSpeed; this.repair = repair;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public float speedMod(float base) { return (4F + base) * attackSpeed - 4F; }

    @Override public int getUses() { return uses; }
    @Override public float getSpeed() { return speed; }
    @Override public float getAttackDamageBonus() { return damage; }
    @Override public int getLevel() { return level; }
    @Override public int getEnchantmentValue() { return enchant; }
    @Override public Ingredient getRepairIngredient() {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(repair));
        return Ingredient.of(item == null ? Items.AIR : item);
    }
}
