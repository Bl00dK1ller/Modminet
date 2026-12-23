package com.forgeofages;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.List;

@JeiPlugin
public class JeiCompat implements IModPlugin {
    @Override public ResourceLocation getPluginUid() { return new ResourceLocation(ForgeOfAges.ID, "jei"); }

    @Override
    public void registerCategories(IRecipeCategoryRegistration reg) {
        IGuiHelper gui = reg.getJeiHelpers().getGuiHelper();
        for (StationType t : StationType.values()) reg.addRecipeCategories(new StationCategory(gui, t));
    }

    @Override
    public void registerRecipes(IRecipeRegistration reg) {
        for (StationType t : StationType.values()) {
            List<StationRecipes.Recipe> list = StationRecipes.ALL.stream()
                    .filter(r -> r.st() == t && StationRecipes.valid(r)).toList();
            reg.addRecipes(StationCategory.type(t), list);
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration reg) {
        for (StationType t : StationType.values())
            reg.addRecipeCatalyst(new ItemStack(StationCategory.block(t)), StationCategory.type(t));
    }
}
