package com.forgeofages;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ForgeOfAges.ID)
public class ArmorEvents {
    private static final UUID BRONZE_KB = UUID.fromString("a1b2c3d4-0001-4a5b-8c6d-000000000001");
    private static final UUID RUBY_AS = UUID.fromString("a1b2c3d4-0002-4a5b-8c6d-000000000002");
    private static final UUID MYTHRIL_MS = UUID.fromString("a1b2c3d4-0003-4a5b-8c6d-000000000003");
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static boolean fullSet(LivingEntity e, ModArmor m) {
        for (EquipmentSlot s : SLOTS)
            if (!(e.getItemBySlot(s).getItem() instanceof ArmorItem a) || a.getMaterial() != m) return false;
        return true;
    }

    private static void toggle(LivingEntity e, Attribute attr, UUID id, String name, double v, AttributeModifier.Operation op, boolean on) {
        AttributeInstance inst = e.getAttribute(attr);
        if (inst == null) return;
        boolean has = inst.getModifier(id) != null;
        if (on && !has) inst.addTransientModifier(new AttributeModifier(id, name, v, op));
        else if (!on && has) inst.removeModifier(id);
    }

    private static void update(LivingEntity e) {
        toggle(e, Attributes.KNOCKBACK_RESISTANCE, BRONZE_KB, "bronze set", 0.05, AttributeModifier.Operation.ADDITION, fullSet(e, ModArmor.BRONZE));
        toggle(e, Attributes.ATTACK_SPEED, RUBY_AS, "ruby set", 0.05, AttributeModifier.Operation.MULTIPLY_TOTAL, fullSet(e, ModArmor.RUBY));
        toggle(e, Attributes.MOVEMENT_SPEED, MYTHRIL_MS, "mythril set", 0.05, AttributeModifier.Operation.MULTIPLY_TOTAL, fullSet(e, ModArmor.MYTHRIL));
    }

    @SubscribeEvent public static void equip(LivingEquipmentChangeEvent ev) {
        if (ev.getSlot().getType() == EquipmentSlot.Type.ARMOR) update(ev.getEntity());
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent ev) { update(ev.getEntity()); }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent ev) { update(ev.getEntity()); }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent ev) {
        if (ev.getSource().getEntity() instanceof LivingEntity a && a.getMobType() == MobType.UNDEAD
                && fullSet(ev.getEntity(), ModArmor.SILVER))
            ev.setAmount(ev.getAmount() * 0.9F);
    }

    @SubscribeEvent
    public static void anvil(AnvilUpdateEvent ev) {
        ItemStack left = ev.getLeft(), right = ev.getRight();
        if (!(left.getItem() instanceof ArmorItem a) || a.getMaterial() != ModArmor.STEEL || !left.isDamaged()) return;
        if (right.getItem() != ForgeRegistries.ITEMS.getValue(new ResourceLocation(ForgeOfAges.ID, "steel_ingot"))) return;
        ItemStack out = left.copy();
        int per = Math.max(1, out.getMaxDamage() / 3), n = 0;
        while (n < right.getCount() && out.getDamageValue() > 0) {
            out.setDamageValue(Math.max(0, out.getDamageValue() - per));
            n++;
        }
        ev.setOutput(out); ev.setMaterialCost(n); ev.setCost(n);
    }
}
