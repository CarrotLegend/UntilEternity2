package com.untileternity2.client.jei;

import com.untileternity2.recipe.InfusionRecipe;
import com.untileternity2.registry.InfusionRegistration;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

class InfusionRecipeCategory extends AltarRecipeCategory<InfusionRecipe> {
    private static final int CENTER_X = WIDTH / 2;
    private static final int CENTER_Y = 68;
    private static final int INNER_LIMIT = 7;
    private static final int RESULT_Y = 138;
    private static final int[][] OUTER_RING = {
            {-22, -46}, {-44, -46}, {-65, -42}, {-70, -21}, {-72, 0},
            {-70, 21}, {-65, 42}, {-44, 46}, {-22, 46}, {0, 46},
            {22, 46}, {44, 46}, {65, 42}, {70, 21}, {72, 0},
            {70, -21}, {65, -42}, {44, -46}, {22, -46}
    };

    InfusionRecipeCategory(IGuiHelper gui) {
        super(gui, UntilEternityJeiPlugin.INFUSION, "recipe.untileternity2.infusion", InfusionRegistration.ALTAR.get(), 150);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, InfusionRecipe recipe, IFocusGroup focuses) {
        var ingredients = recipe.getIngredients();
        int count = ingredients.size() - 1;
        int inner = count <= INNER_LIMIT ? count : Math.min(INNER_LIMIT, (count + 1) / 3);
        int outer = count - inner;
        int radius = outer == 0 ? 36 : 27;

        input(builder, ingredients.get(0), CENTER_X - 8, CENTER_Y - radius - 8);
        for (int i = 1; i <= inner; i++) {
            double angle = 2.0 * Math.PI * i / (inner + 1);
            int x = CENTER_X - (int) Math.round(radius * Math.sin(angle));
            int y = CENTER_Y - (int) Math.round(radius * Math.cos(angle));
            input(builder, ingredients.get(i), x - 8, y - 8);
        }
        for (int i = 1; i <= outer; i++) {
            int index = Math.round((float) i * (OUTER_RING.length + 1) / (outer + 1)) - 1;
            int[] offset = OUTER_RING[index];
            input(builder, ingredients.get(inner + i), CENTER_X + offset[0] - 8, CENTER_Y + offset[1] - 8);
        }
        output(builder, recipe, 108, RESULT_Y - 8);
    }

    @Override
    public void draw(InfusionRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        boolean twoRings = recipe.getIngredients().size() - 1 > INNER_LIMIT;
        int size = twoRings ? 20 : 32;
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(CENTER_X - size / 2, CENTER_Y - size / 2, 0);
        pose.scale(size / 16.0F, size / 16.0F, 1.0F);
        getIcon().draw(graphics);
        pose.popPose();

        var font = Minecraft.getInstance().font;
        Component center = Component.translatable("jei.untileternity2.infusion.center");
        label(graphics, center, CENTER_X - font.width(center) / 2, twoRings ? 2 : 9);
        Component result = Component.translatable("jei.untileternity2.result");
        label(graphics, result, 66 - font.width(result), RESULT_Y - 4);
        arrow(graphics, 74, RESULT_Y - 8);
    }
}
