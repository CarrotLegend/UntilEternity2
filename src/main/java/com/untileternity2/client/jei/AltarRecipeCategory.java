package com.untileternity2.client.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

abstract class AltarRecipeCategory<T extends Recipe<?>> implements IRecipeCategory<T> {
    static final int WIDTH = 168;
    static final int SLOT_STEP = 18;
    private static final int TEXT_COLOR = 0x404040;

    private final RecipeType<T> type;
    private final Component title;
    private final int height;
    private final IDrawable icon;
    private final IDrawable slot;
    private final IDrawable arrow;

    AltarRecipeCategory(IGuiHelper gui, RecipeType<T> type, String titleKey, ItemLike icon, int height) {
        this.type = type;
        this.title = Component.translatable(titleKey);
        this.height = height;
        this.icon = gui.createDrawableItemStack(new ItemStack(icon));
        this.slot = gui.getSlotDrawable();
        this.arrow = gui.createDrawable(
                new ResourceLocation("minecraft", "textures/gui/container/furnace.png"),
                79, 34, 24, 17);
    }

    @Override
    public RecipeType<T> getRecipeType() {
        return type;
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public ResourceLocation getRegistryName(T recipe) {
        return recipe.getId();
    }

    void input(IRecipeLayoutBuilder builder, Ingredient ingredient, int x, int y) {
        builder.addSlot(RecipeIngredientRole.INPUT, x, y)
                .setBackground(slot, -1, -1)
                .addIngredients(ingredient);
    }

    void output(IRecipeLayoutBuilder builder, T recipe, int x, int y) {
        var connection = Minecraft.getInstance().getConnection();
        RegistryAccess registries = connection == null ? RegistryAccess.EMPTY : connection.registryAccess();
        builder.addSlot(RecipeIngredientRole.OUTPUT, x, y)
                .setBackground(slot, -1, -1)
                .addItemStack(recipe.getResultItem(registries));
    }

    void arrow(GuiGraphics graphics, int x, int y) {
        arrow.draw(graphics, x, y);
    }

    static void label(GuiGraphics graphics, Component label, int x, int y) {
        graphics.drawString(Minecraft.getInstance().font, label, x, y, TEXT_COLOR, false);
    }

    static void instructions(GuiGraphics graphics, String key, int y) {
        graphics.drawWordWrap(Minecraft.getInstance().font, Component.translatable(key), 3, y, WIDTH - 6, TEXT_COLOR);
    }
}
