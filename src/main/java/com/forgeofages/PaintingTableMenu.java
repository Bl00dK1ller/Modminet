package com.forgeofages;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Стол картин: кладёшь обычную картину, выбираешь вариант, забираешь картину именно этого рисунка. */
public class PaintingTableMenu extends AbstractContainerMenu {
    private static List<ResourceLocation> cache;

    public static List<ResourceLocation> variants() {
        if (cache == null) {
            List<ResourceLocation> l = new ArrayList<>(ForgeRegistries.PAINTING_VARIANTS.getKeys());
            l.sort(Comparator.comparing((ResourceLocation r) -> !r.getNamespace().equals("minecraft")).thenComparing(ResourceLocation::getPath));
            cache = l;
        }
        return cache;
    }

    private final ContainerLevelAccess access;
    private final DataSlot selected = DataSlot.standalone();
    private final Container input = new SimpleContainer(1) {
        @Override public void setChanged() { super.setChanged(); PaintingTableMenu.this.slotsChanged(this); }
    };
    private final ResultContainer result = new ResultContainer();
    private final Slot inputSlot;

    public PaintingTableMenu(int id, Inventory inv) { this(id, inv, ContainerLevelAccess.NULL); }

    public PaintingTableMenu(int id, Inventory inv, ContainerLevelAccess access) {
        super(ModPaintings.MENU.get(), id);
        this.access = access;
        this.selected.set(-1);
        this.inputSlot = addSlot(new Slot(input, 0, 11, 19) {
            @Override public boolean mayPlace(ItemStack s) { return s.is(Items.PAINTING); }
        });
        addSlot(new Slot(result, 0, 11, 41) {
            @Override public boolean mayPlace(ItemStack s) { return false; }
            @Override public void onTake(Player p, ItemStack s) {
                inputSlot.remove(1);
                setupResult();
                super.onTake(p, s);
            }
        });
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
        addDataSlot(selected);
    }

    public int getSelected() { return selected.get(); }

    private static ItemStack stackFor(ResourceLocation variant) {
        ItemStack s = new ItemStack(Items.PAINTING);
        CompoundTag e = new CompoundTag();
        e.putString("variant", variant.toString());
        s.getOrCreateTag().put("EntityTag", e);
        return s;
    }

    private void setupResult() {
        List<ResourceLocation> v = variants();
        int i = selected.get();
        ItemStack in = input.getItem(0);
        if (!in.isEmpty() && in.is(Items.PAINTING) && i >= 0 && i < v.size()) result.setItem(0, stackFor(v.get(i)));
        else result.setItem(0, ItemStack.EMPTY);
        broadcastChanges();
    }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (id >= 0 && id < variants().size()) {
            selected.set(id);
            setupResult();
            return true;
        }
        return false;
    }

    @Override public void slotsChanged(Container c) {
        if (c == input) setupResult();
    }

    @Override public boolean stillValid(Player player) { return stillValid(access, player, ModPaintings.TABLE.get()); }

    @Override public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, input));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (index == 1 || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack st = slot.getItem();
        ItemStack copy = st.copy();
        if (index == 0) { if (!moveItemStackTo(st, 2, 38, true)) return ItemStack.EMPTY; }
        else if (st.is(Items.PAINTING)) { if (!moveItemStackTo(st, 0, 1, false)) return ItemStack.EMPTY; }
        else if (index < 29) { if (!moveItemStackTo(st, 29, 38, false)) return ItemStack.EMPTY; }
        else if (!moveItemStackTo(st, 2, 29, false)) return ItemStack.EMPTY;
        if (st.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        return copy;
    }
}
