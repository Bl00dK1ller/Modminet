package com.forgeofages;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.UUID;

/** Звёздные заряды: до 3 на этериевый предмет, каждый даёт постоянный бонус. */
@Mod.EventBusSubscriber(modid = ForgeOfAges.ID)
public class StarChargeEvents {
    public static final int MAX = 3;
    private static final UUID WEAPON_UUID = UUID.fromString("a1b2c3d4-0006-4a5b-8c6d-000000000006");

    public static boolean eligible(ItemStack s) {
        if (s.getItem() instanceof TieredItem t && t.getTier() instanceof ModTier m) return m.gate >= 8;
        return s.getItem() instanceof ArmorItem a
                && (a.getMaterial() == ModArmor.AETHERIUM || a.getMaterial() == ModArmor.TEMPERED_AETHERIUM);
    }

    public static int charges(ItemStack s) { return s.hasTag() ? s.getTag().getInt("StarCharges") : 0; }

    @SubscribeEvent
    public static void anvil(AnvilUpdateEvent e) {
        ItemStack left = e.getLeft(), right = e.getRight();
        if (right.getItem() != ForgeRegistries.ITEMS.getValue(new ResourceLocation(ForgeOfAges.ID, "star_charge"))) return;
        if (!eligible(left) || charges(left) >= MAX) return;
        ItemStack out = left.copy();
        out.getOrCreateTag().putInt("StarCharges", charges(left) + 1);
        e.setOutput(out);
        e.setMaterialCost(1);
        e.setCost(3);
    }

    @SubscribeEvent
    public static void attributes(ItemAttributeModifierEvent e) {
        ItemStack s = e.getItemStack();
        int n = charges(s);
        if (n <= 0 || !eligible(s)) return;
        if (s.getItem() instanceof ArmorItem a) {
            if (e.getSlotType() == a.getEquipmentSlot())
                e.addModifier(Attributes.ARMOR, new AttributeModifier(UUID.nameUUIDFromBytes(("foa_charge_" + e.getSlotType().getName()).getBytes()),
                        "star charge", 0.5 * n, AttributeModifier.Operation.ADDITION));
        } else if (e.getSlotType() == EquipmentSlot.MAINHAND) {
            e.addModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(WEAPON_UUID, "star charge", 0.75 * n, AttributeModifier.Operation.ADDITION));
        }
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent e) {
        ItemStack s = e.getItemStack();
        if (eligible(s))
            e.getToolTip().add(1, Component.literal("Звёздные заряды: " + charges(s) + "/" + MAX).withStyle(ChatFormatting.AQUA));
    }
}
