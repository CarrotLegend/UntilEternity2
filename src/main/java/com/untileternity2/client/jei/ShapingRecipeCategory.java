package com.untileternity2.client.jei;

import com.untileternity2.recipe.ShapingRecipe;
import com.untileternity2.registry.ShapingRegistration;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

class ShapingRecipeCategory extends AltarRecipeCategory<ShapingRecipe> {
    private static final int COLUMNS = 4;

    ShapingRecipeCategory(IGuiHelper gui) {
        super(gui, UntilEternityJeiPlugin.SHAPING, "recipe.untileternity2.shaping", ShapingRegistration.ALTAR.get(), 87);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ShapingRecipe recipe, IFocusGroup focuses) {
        var ingredients = recipe.getIngredients();
        for (int index = 0; index < ingredients.size(); index++) {
            input(builder, ingredients.get(index), 4 + index % COLUMNS * SLOT_STEP, 16 + index / COLUMNS * SLOT_STEP);
        }
        output(builder, recipe, 124, 25);
    }

    @Override
    public void draw(ShapingRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        label(graphics, Component.translatable("jei.untileternity2.shaping.inputs"), 3, 3);
        label(graphics, Component.translatable("jei.untileternity2.result"), 117, 3);
        arrow(graphics, 85, 24);
        instructions(graphics, "jei.untileternity2.shaping.steps", 56);
    }
}
