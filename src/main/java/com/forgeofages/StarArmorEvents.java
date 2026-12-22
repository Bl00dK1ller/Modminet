package com.forgeofages;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ForgeOfAges.ID)
public class StarArmorEvents {
    private static final UUID AETH_KB = UUID.fromString("a1b2c3d4-0004-4a5b-8c6d-000000000004");
    private static final UUID TEMP_KB = UUID.fromString("a1b2c3d4-0005-4a5b-8c6d-000000000005");
    private static final int COOLDOWN_TICKS = 6000; // 5 минут

    private static void kb(LivingEntity e, UUID id, String name, double v, boolean on) {
        AttributeInstance inst = e.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (inst == null) return;
        boolean has = inst.getModifier(id) != null;
        if (on && !has) inst.addTransientModifier(new AttributeModifier(id, name, v, AttributeModifier.Operation.ADDITION));
        else if (!on && has) inst.removeModifier(id);
    }

    private static void update(LivingEntity e) {
        kb(e, AETH_KB, "aetherium set", 0.10, ArmorEvents.fullSet(e, ModArmor.AETHERIUM));
        kb(e, TEMP_KB, "tempered aetherium set", 0.15, ArmorEvents.fullSet(e, ModArmor.TEMPERED_AETHERIUM));
    }

    @SubscribeEvent public static void equip(LivingEquipmentChangeEvent ev) {
        if (ev.getSlot().getType() == EquipmentSlot.Type.ARMOR) update(ev.getEntity());
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent ev) { update(ev.getEntity()); }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent ev) { update(ev.getEntity()); }

    // Ночное зрение в этериевом шлеме
    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.player.level().isClientSide || e.player.tickCount % 20 != 0) return;
        if (e.player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof ArmorItem a
                && (a.getMaterial() == ModArmor.AETHERIUM || a.getMaterial() == ModArmor.TEMPERED_AETHERIUM))
            e.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
    }

    // Закалённый сет: иммунитет к урону от падения
    @SubscribeEvent
    public static void fall(LivingFallEvent e) {
        if (ArmorEvents.fullSet(e.getEntity(), ModArmor.TEMPERED_AETHERIUM)) e.setCanceled(true);
    }

    // Звёздный доспех: смертельный урон оставляет 1 HP и 3 секунды неуязвимости, перезарядка 5 минут
    @SubscribeEvent
    public static void lethal(LivingDamageEvent e) {
        LivingEntity v = e.getEntity();
        if (v.level().isClientSide || !ArmorEvents.fullSet(v, ModArmor.TEMPERED_AETHERIUM)) return;
        float pool = v.getHealth() + v.getAbsorptionAmount();
        if (e.getAmount() < pool) return;
        long now = v.level().getGameTime();
        if (now < v.getPersistentData().getLong("foa_star_cd")) return;
        e.setAmount(Math.max(0F, pool - 1F));
        v.getPersistentData().putLong("foa_star_cd", now + COOLDOWN_TICKS);
        v.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 4, false, true));
        v.level().playSound(null, v.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        if (v instanceof Player p) p.displayClientMessage(Component.literal("Звёздный доспех спас вас"), true);
    }
}
