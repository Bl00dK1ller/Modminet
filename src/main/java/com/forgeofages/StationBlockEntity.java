package com.forgeofages;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

public class StationBlockEntity extends BlockEntity implements MenuProvider {
    public final ItemStackHandler items = new ItemStackHandler(6) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private int progress = 0, max = 1;
    private final StationType type;

    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) { return i == 0 ? progress : max; }
        @Override public void set(int i, int v) { if (i == 0) progress = v; else max = v; }
        @Override public int getCount() { return 2; }
    };

    public StationBlockEntity(BlockPos pos, BlockState state) {
        super(ModStations.STATION_BE.get(), pos, state);
        this.type = ((StationBlock) state.getBlock()).type;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, StationBlockEntity be) {
        StationRecipes.Recipe r = StationRecipes.find(be.type, be.items);
        if (r == null || !be.canOutput(r)) {
            if (be.progress != 0) { be.progress = 0; be.setChanged(); }
            return;
        }
        be.max = r.ticks();
        be.progress++;
        if (be.progress >= be.max) { be.progress = 0; be.craft(r); }
        be.setChanged();
    }

    private ItemStack primary(StationRecipes.Recipe r, int[] slots) {
        ItemStack out = new ItemStack(StationRecipes.item(r.out()));
        if (r.keepNbt()) {
            CompoundTag tag = items.getStackInSlot(slots[0]).getTag();
            if (tag != null) { tag = tag.copy(); tag.remove("Damage"); out.setTag(tag); }
        }
        return out;
    }

    private boolean canOutput(StationRecipes.Recipe r) {
        int[] slots = StationRecipes.assign(r, items);
        if (slots == null) return false;
        if (!items.insertItem(4, primary(r, slots), true).isEmpty()) return false;
        return r.out2() == null || items.insertItem(5, new ItemStack(StationRecipes.item(r.out2())), true).isEmpty();
    }

    private void craft(StationRecipes.Recipe r) {
        int[] slots = StationRecipes.assign(r, items);
        if (slots == null) return;
        ItemStack out = primary(r, slots);
        for (int k = 0; k < slots.length; k++) items.extractItem(slots[k], r.in().get(k).count(), false);
        items.insertItem(4, out, false);
        if (r.out2() != null) items.insertItem(5, new ItemStack(StationRecipes.item(r.out2())), false);
    }

    public void dropContents(Level level, BlockPos pos) {
        for (int i = 0; i < items.getSlots(); i++)
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), items.getStackInSlot(i));
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Items", items.serializeNBT());
        tag.putInt("Progress", progress);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("Items"));
        progress = tag.getInt("Progress");
    }

    @Override public Component getDisplayName() { return Component.translatable(getBlockState().getBlock().getDescriptionId()); }

    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) { return new StationMenu(id, inv, this, data); }
}
