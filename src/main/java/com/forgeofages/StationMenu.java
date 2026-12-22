package com.forgeofages;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class StationMenu extends AbstractContainerMenu {
    private final StationBlockEntity be;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    public StationMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, (StationBlockEntity) inv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(2));
    }

    public StationMenu(int id, Inventory inv, StationBlockEntity be, ContainerData data) {
        super(ModStations.MENU.get(), id);
        this.be = be;
        this.data = data;
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());
        int[][] pos = {{30, 26}, {50, 26}, {30, 46}, {50, 46}};
        for (int i = 0; i < 4; i++) addSlot(new SlotItemHandler(be.items, i, pos[i][0], pos[i][1]));
        addSlot(new OutSlot(be.items, 4, 116, 26));
        addSlot(new OutSlot(be.items, 5, 116, 46));
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
        addDataSlots(data);
    }

    private static class OutSlot extends SlotItemHandler {
        OutSlot(net.minecraftforge.items.IItemHandler h, int i, int x, int y) { super(h, i, x, y); }
        @Override public boolean mayPlace(ItemStack s) { return false; }
    }

    public int getProgress() { return data.get(0); }
    public int getMax() { return Math.max(1, data.get(1)); }

    @Override public boolean stillValid(Player player) { return stillValid(access, player, be.getBlockState().getBlock()); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack st = slot.getItem();
            copy = st.copy();
            if (index < 6) { if (!moveItemStackTo(st, 6, 42, true)) return ItemStack.EMPTY; }
            else if (!moveItemStackTo(st, 0, 4, false)) return ItemStack.EMPTY;
            if (st.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        }
        return copy;
    }
}
