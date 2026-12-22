package com.forgeofages;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ForgeOfAges.ID)
public class AetheriumEvents {
    private static boolean busy = false;

    private static ModTier aetherTier(LivingEntity attacker) {
        ItemStack stack = attacker.getMainHandItem();
        if (stack.getItem() instanceof TieredItem ti && ti.getTier() instanceof ModTier t
                && (t == ModTier.AETHERIUM || t == ModTier.TEMPERED_AETHERIUM)) return t;
        return null;
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        if (!(e.getSource().getDirectEntity() instanceof LivingEntity attacker)) return;
        ModTier tier = aetherTier(attacker);
        if (tier == null) return;
        LivingEntity target = e.getEntity();
        if (target.getType().is(Tags.EntityTypes.BOSSES))
            e.setAmount(e.getAmount() * (tier == ModTier.AETHERIUM ? 1.15F : 1.25F));
        // Звёздный удар: 10% шанс, урон по области вокруг цели
        if (tier == ModTier.TEMPERED_AETHERIUM && !busy && attacker.getRandom().nextFloat() < 0.10F
                && attacker.level() instanceof ServerLevel sl) {
            busy = true;
            try {
                DamageSource src = attacker instanceof Player p ? sl.damageSources().playerAttack(p) : sl.damageSources().mobAttack(attacker);
                AABB box = target.getBoundingBox().inflate(1.5, 0.5, 1.5);
                for (LivingEntity o : sl.getEntitiesOfClass(LivingEntity.class, box, x -> x != attacker && x != target && x.isAlive())) {
                    if (attacker.isAlliedTo(o) || (o instanceof TamableAnimal pet && pet.isOwnedBy(attacker))) continue;
                    o.hurt(src, e.getAmount() * 0.75F);
                }
                sl.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + 0.5, target.getZ(), 30, 0.9, 0.3, 0.9, 0.05);
                sl.playSound(null, target.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.2F);
            } finally {
                busy = false;
            }
        }
    }

    // Этериевое оружие наполовину пробивает щит
    @SubscribeEvent
    public static void shield(ShieldBlockEvent e) {
        if (e.getDamageSource().getDirectEntity() instanceof LivingEntity a && aetherTier(a) != null)
            e.setBlockedDamage(e.getBlockedDamage() * 0.5F);
    }
}
