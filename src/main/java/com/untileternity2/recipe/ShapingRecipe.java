package com.untileternity2.recipe;

import com.untileternity2.registry.ShapingRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.RecipeMatcher;

import java.util.ArrayList;
import java.util.List;

public class ShapingRecipe implements Recipe<SimpleContainer> {
    public static final int MAX_INPUTS = 8;
    private final ResourceLocation id;
    private final NonNullList<Ingredient> ingredients;
    private final ItemStack result;

    public ShapingRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, ItemStack result) {
        this.id = id;
        this.ingredients = ingredients;
        this.result = result;
    }

    @Override
    public boolean matches(SimpleContainer input, Level level) {
        List<ItemStack> supplied = new ArrayList<>(ingredients.size());
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                if (stack.getCount() != 1) {
                    return false;
                }
                supplied.add(stack);
            }
        }

        return !supplied.isEmpty() && RecipeMatcher.findMatches(supplied, ingredients) != null;
    }

    @Override
    public ItemStack assemble(SimpleContainer input, RegistryAccess access) {
        return outputCopy();
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return outputCopy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= ingredients.size();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeType<?> getType() {
        return ShapingRegistration.SHAPING.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ShapingRegistration.SHAPING_SERIALIZER.get();
    }

    ItemStack outputCopy() {
        return result.copy();
    }
}
