package com.forgeofages;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ForgeOfAges.ID)
public class ModEvents {
    private static final UUID MYTHRIL_SPEED = UUID.fromString("6f1c2a10-9b3d-4f55-8a77-1d2e3c4b5a60");

    private static int pickLevel(ItemStack stack) {
        if (!(stack.getItem() instanceof PickaxeItem pick)) return -1;
        Tier t = pick.getTier();
        if (t instanceof ModTier m) return m.gate;
        return switch (t.getLevel()) { case 0 -> 0; case 1 -> 1; case 2 -> 3; case 3 -> 6; default -> 7; };
    }

    private static int required(Block b) {
        if (b == Blocks.IRON_ORE || b == Blocks.DEEPSLATE_IRON_ORE) return 2;
        if (b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE) return 5;
        var key = ForgeRegistries.BLOCKS.getKey(b);
        if (key == null || !key.getNamespace().equals(ForgeOfAges.ID)) return -1;
        String n = key.getPath();
        if (n.contains("sky_ore")) return 3;
        if (n.contains("star_obsidian") || n.contains("abyss_stone")) return 7;
        if (n.contains("tin")) return 2;
        if (n.contains("silver") || n.contains("ruby")) return 4;
        if (n.contains("mythril")) return 6;
        return -1;
    }

    @SubscribeEvent
    public static void harvest(PlayerEvent.HarvestCheck e) {
        int need = required(e.getTargetBlock().getBlock());
        if (need >= 0) e.setCanHarvest(pickLevel(e.getEntity().getMainHandItem()) >= need);
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        if (!(e.getSource().getDirectEntity() instanceof LivingEntity attacker)) return;
        ItemStack stack = attacker.getMainHandItem();
        if (!(stack.getItem() instanceof TieredItem item) || !(item.getTier() instanceof ModTier tier)) return;
        LivingEntity target = e.getEntity();
        float chance = attacker.getRandom().nextFloat();
        switch (tier) {
            case FLINT -> { if (chance < 0.10F) stack.hurtAndBreak(1, attacker, a -> a.broadcastBreakEvent(InteractionHand.MAIN_HAND)); }
            case COPPER -> { if (chance < 0.05F) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1)); }
            case BRONZE -> { if (target.getArmorValue() > 0) e.setAmount(e.getAmount() * 1.10F); }
            case SILVER -> { if (target.getMobType() == MobType.UNDEAD) e.setAmount(e.getAmount() + 5F); }
            default -> { }
        }
    }

    @SubscribeEvent
    public static void attributes(ItemAttributeModifierEvent e) {
        if (e.getSlotType() == EquipmentSlot.MAINHAND && e.getItemStack().getItem() instanceof TieredItem item
                && item.getTier() == ModTier.MYTHRIL)
            e.addModifier(Attributes.MOVEMENT_SPEED,
                    new AttributeModifier(MYTHRIL_SPEED, "mythril speed", 0.05, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }
}
