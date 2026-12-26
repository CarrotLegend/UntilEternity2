package com.untileternity2.client.jei;

import com.untileternity2.recipe.InfusionRecipe;
import com.untileternity2.registry.InfusionRegistration;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

class InfusionRecipeCategory extends AltarRecipeCategory<InfusionRecipe> {
    private static final int COLUMNS = 9;

    InfusionRecipeCategory(IGuiHelper gui) {
        super(gui, UntilEternityJeiPlugin.INFUSION, "recipe.untileternity2.infusion", InfusionRegistration.ALTAR.get(), 146);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, InfusionRecipe recipe, IFocusGroup focuses) {
        var ingredients = recipe.getIngredients();
        input(builder, ingredients.get(0), 27, 16);
        for (int index = 1; index < ingredients.size(); index++) {
            int pedestal = index - 1;
            input(builder, ingredients.get(index), 4 + pedestal % COLUMNS * SLOT_STEP,
                    53 + pedestal / COLUMNS * SLOT_STEP);
        }
        output(builder, recipe, 124, 16);
    }

    @Override
    public void draw(InfusionRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        label(graphics, Component.translatable("jei.untileternity2.infusion.center"), 3, 3);
        label(graphics, Component.translatable("jei.untileternity2.result"), 117, 3);
        arrow(graphics, 74, 16);
        label(graphics, Component.translatable("jei.untileternity2.infusion.pedestals",
                recipe.getIngredients().size() - 1), 3, 39);
        instructions(graphics, "jei.untileternity2.infusion.steps", 111);
    }
}
