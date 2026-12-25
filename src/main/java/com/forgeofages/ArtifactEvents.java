package com.forgeofages;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = ForgeOfAges.ID)
public class ArtifactEvents {

    /** Базовый отброс при ударе в ваниле равен 0.4, именно его мы усиливаем или заменяем. */
    @SubscribeEvent
    public static void knockback(LivingKnockBackEvent e) {
        LivingEntity target = e.getEntity();
        LivingEntity attacker = target.getLastHurtByMob();
        if (attacker == null || Math.abs(e.getOriginalStrength() - 0.4F) > 0.001F) return;
        ItemStack held = attacker.getMainHandItem();
        if (held.getItem() instanceof BatItem bat) {
            e.setStrength(bat.knock());
        } else if (held.getItem() instanceof StickyPawItem) {
            e.setCanceled(true);
            Vec3 d = attacker.position().subtract(target.position());
            double len = Math.max(0.1, Math.hypot(d.x, d.z));
            double k = 0.9 * (1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            target.setDeltaMovement(d.x / len * k, 0.25, d.z / len * k);
            target.hurtMarked = true;
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
        }
    }

    private static boolean isFeather(ItemStack s) {
        var key = ForgeRegistries.ITEMS.getKey(s.getItem());
        return key != null && key.getNamespace().equals(ForgeOfAges.ID) && key.getPath().equals("wind_feather");
    }

    /** Перо ветра в руке: медленное падение и усиленный прыжок. */
    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.player.level().isClientSide || e.player.tickCount % 10 != 0) return;
        if (isFeather(e.player.getMainHandItem()) || isFeather(e.player.getOffhandItem())) {
            e.player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, true, false, false));
            e.player.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, 1, true, false, false));
        }
    }
}
