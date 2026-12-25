package com.forgeofages;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Компас островов: стрелка показывает на ближайший летающий остров. */
public class IslandCompassItem extends Item {
    public IslandCompassItem(Properties props) { super(props); }

    private static void update(ServerLevel level, ItemStack stack, BlockPos from) {
        CompoundTag tag = stack.getOrCreateTag();
        BlockPos t = level.dimension() == Level.OVERWORLD ? SkyIslands.nearest(level.getSeed(), from) : null;
        if (t == null) {
            if (tag.contains("IslandX")) { tag.remove("IslandX"); tag.remove("IslandZ"); }
            return;
        }
        if (!tag.contains("IslandX") || tag.getInt("IslandX") != t.getX() || tag.getInt("IslandZ") != t.getZ()) {
            tag.putInt("IslandX", t.getX());
            tag.putInt("IslandZ", t.getZ());
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level instanceof ServerLevel sl && entity.tickCount % 40 == 0
                && (selected || (entity instanceof Player p && p.getOffhandItem() == stack)))
            update(sl, stack, entity.blockPosition());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel sl) {
            update(sl, stack, player.blockPosition());
            CompoundTag t = stack.getTag();
            if (t != null && t.contains("IslandX")) {
                double dx = t.getInt("IslandX") - player.getX(), dz = t.getInt("IslandZ") - player.getZ();
                player.displayClientMessage(Component.literal("Ближайший остров: " + (int) Math.sqrt(dx * dx + dz * dz) + " блоков"), true);
            } else {
                player.displayClientMessage(Component.literal("Островов поблизости нет"), true);
            }
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
