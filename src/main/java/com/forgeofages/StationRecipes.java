package com.forgeofages;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.ArrayList;
import java.util.List;

/** Рецепты станций. Первые 4 слота станции это входы, слоты 4 и 5 это выходы. */
public final class StationRecipes {
    public record In(String id, int count) {}
    public record Recipe(StationType st, List<In> in, String out, String out2, int ticks, boolean keepNbt) {}

    public static final List<Recipe> ALL = new ArrayList<>();
    private static In in(String id, int c) { return new In(id, c); }
    private static final String[] TYPES = {"sword", "pickaxe", "axe", "shovel", "hoe", "helmet", "chestplate", "leggings", "boots"};

    static {
        // Доменная печь 2.0: сердце звезды + незеритовый слиток + мифрил -> этериевый слиток + шлак
        ALL.add(new Recipe(StationType.BLAST,
                List.of(in("forgeofages:star_heart", 1), in("minecraft:netherite_ingot", 1), in("forgeofages:mythril_ingot", 1)),
                "forgeofages:aetherium_ingot", "forgeofages:slag", 200, false));
        // Звёздная кузня: звезда Иссушителя + пыль -> 3 сердца звезды
        ALL.add(new Recipe(StationType.STAR,
                List.of(in("minecraft:nether_star", 1), in("forgeofages:star_dust", 2)),
                "forgeofages:star_heart*3", null, 200, false));
        // Звёздная кузня: закалка слитка
        ALL.add(new Recipe(StationType.STAR,
                List.of(in("forgeofages:aetherium_ingot", 1), in("forgeofages:slag", 1), in("minecraft:netherite_scrap", 1)),
                "forgeofages:tempered_aetherium", null, 200, false));
        // Звёздная кузня: этериевое ядро
        ALL.add(new Recipe(StationType.STAR,
                List.of(in("forgeofages:tempered_aetherium", 4), in("forgeofages:star_heart", 1), in("minecraft:netherite_block", 1), in("forgeofages:star_dust", 4)),
                "forgeofages:aetherium_core", null, 300, false));
        // Звёздная кузня: ядро, альтернативный рецепт
        ALL.add(new Recipe(StationType.STAR,
                List.of(in("forgeofages:star_fragment", 1), in("forgeofages:tempered_aetherium", 2), in("forgeofages:star_heart", 1)),
                "forgeofages:aetherium_core", null, 300, false));
        // Этериевая кузня: улучшение незеритовых вещей и финальная закалка (вещи появятся в следующей части)
        for (String t : TYPES) {
            ALL.add(new Recipe(StationType.AETHER,
                    List.of(in("minecraft:netherite_" + t, 1), in("forgeofages:tempered_aetherium", 2), in("forgeofages:star_heart", 1)),
                    "forgeofages:aetherium_" + t, null, 300, true));
            ALL.add(new Recipe(StationType.AETHER,
                    List.of(in("forgeofages:aetherium_" + t, 1), in("forgeofages:aetherium_core", 1), in("forgeofages:star_fragment", 1)),
                    "forgeofages:tempered_aetherium_" + t, null, 400, true));
        }
    }

    /** Стопка результата из строки вида "id" или "id*количество". */
    public static ItemStack stack(String spec) {
        String[] parts = spec.split("\\*");
        int count = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
        Item it = item(parts[0]);
        return it == Items.AIR ? ItemStack.EMPTY : new ItemStack(it, count);
    }

    public static Item item(String id) {
        Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return it == null ? Items.AIR : it;
    }

    /** Возвращает слоты, из которых берётся каждый вход, или null, если рецепт не подходит. */
    public static int[] assign(Recipe r, ItemStackHandler h) {
        if (stack(r.out()).isEmpty()) return null;
        int[] used = new int[r.in().size()];
        boolean[] taken = new boolean[4];
        for (int k = 0; k < used.length; k++) {
            In in = r.in().get(k);
            Item it = item(in.id());
            if (it == Items.AIR) return null;
            int found = -1;
            for (int s = 0; s < 4; s++) {
                ItemStack st = h.getStackInSlot(s);
                if (!taken[s] && st.is(it) && st.getCount() >= in.count()) { found = s; break; }
            }
            if (found < 0) return null;
            taken[found] = true;
            used[k] = found;
        }
        return used;
    }

    /** Рецепт можно показывать в JEI, если все его предметы существуют. */
    public static boolean valid(Recipe r) {
        if (stack(r.out()).isEmpty()) return false;
        if (r.out2() != null && stack(r.out2()).isEmpty()) return false;
        for (In in : r.in()) if (item(in.id()) == Items.AIR) return false;
        return true;
    }

    public static Recipe find(StationType type, ItemStackHandler h) {
        for (Recipe r : ALL)
            if (r.st() == type && assign(r, h) != null) return r;
        return null;
    }
}
