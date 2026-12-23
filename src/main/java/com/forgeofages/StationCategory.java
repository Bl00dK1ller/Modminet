package com.forgeofages;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class StationCategory implements IRecipeCategory<StationRecipes.Recipe> {
    private static final ResourceLocation TEX = new ResourceLocation(ForgeOfAges.ID, "textures/gui/station.png");
    private static final RecipeType<StationRecipes.Recipe> BLAST_T = RecipeType.create(ForgeOfAges.ID, "blast_furnace_2", StationRecipes.Recipe.class);
    private static final RecipeType<StationRecipes.Recipe> STAR_T = RecipeType.create(ForgeOfAges.ID, "star_forge", StationRecipes.Recipe.class);
    private static final RecipeType<StationRecipes.Recipe> AETHER_T = RecipeType.create(ForgeOfAges.ID, "aether_forge", StationRecipes.Recipe.class);

    private final StationType station;
    private final IDrawable background, icon, arrow;

    public StationCategory(IGuiHelper gui, StationType station) {
        this.station = station;
        this.background = gui.createBlankDrawable(124, 42);
        this.icon = gui.createDrawableItemStack(new ItemStack(block(station)));
        this.arrow = gui.drawableBuilder(TEX, 176, 0, 24, 17).setTextureSize(256, 256).build();
    }

    public static Block block(StationType t) {
        return switch (t) {
            case BLAST -> ModStations.BLAST.get();
            case STAR -> ModStations.STAR.get();
            case AETHER -> ModStations.AETHER.get();
        };
    }

    public static RecipeType<StationRecipes.Recipe> type(StationType t) {
        return switch (t) { case BLAST -> BLAST_T; case STAR -> STAR_T; case AETHER -> AETHER_T; };
    }

    @Override public RecipeType<StationRecipes.Recipe> getRecipeType() { return type(station); }
    @Override public Component getTitle() { return block(station).getName(); }
    @Override public IDrawable getBackground() { return background; }
    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder b, StationRecipes.Recipe r, IFocusGroup focuses) {
        int[][] pos = {{1, 1}, {21, 1}, {1, 21}, {21, 21}};
        for (int i = 0; i < r.in().size() && i < 4; i++) {
            StationRecipes.In in = r.in().get(i);
            b.addSlot(RecipeIngredientRole.INPUT, pos[i][0], pos[i][1]).addItemStack(new ItemStack(StationRecipes.item(in.id()), in.count()));
        }
        b.addSlot(RecipeIngredientRole.OUTPUT, 100, 1).addItemStack(StationRecipes.stack(r.out()));
        if (r.out2() != null) b.addSlot(RecipeIngredientRole.OUTPUT, 100, 21).addItemStack(StationRecipes.stack(r.out2()));
    }

    @Override
    public void draw(StationRecipes.Recipe r, IRecipeSlotsView view, GuiGraphics g, double mx, double my) {
        arrow.draw(g, 55, 12);
    }
}
