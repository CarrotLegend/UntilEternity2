package com.untileternity2.recipe;

import com.untileternity2.registry.InfusionRegistration;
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

public class InfusionRecipe implements Recipe<SimpleContainer> {
    public static final int MAX_PEDESTALS = 26;
    private final ResourceLocation id;
    private final NonNullList<Ingredient> ingredients;
    private final ItemStack output;

    public InfusionRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, ItemStack output) {
        this.id = id;
        this.ingredients = ingredients;
        this.output = output;
    }

    @Override
    public boolean matches(SimpleContainer input, Level level) {
        int count = ingredients.size() - 1;
        if (count < 1 || count > MAX_PEDESTALS || input.getContainerSize() != ingredients.size()) {
            return false;
        }

        ItemStack center = input.getItem(0);
        if (center.getCount() != 1 || !ingredients.get(0).test(center)) {
            return false;
        }

        boolean[][] allowed = new boolean[count][count];
        for (int slot = 0; slot < count; slot++) {
            ItemStack stack = input.getItem(slot + 1);
            if (stack.getCount() != 1) {
                return false;
            }

            for (int requirement = 0; requirement < count; requirement++) {
                allowed[requirement][slot] = ingredients.get(requirement + 1).test(stack);
            }
        }

        int[] owners = new int[count];
        for (int requirement = 0; requirement < count; requirement++) {
            if (!assign(requirement, allowed, owners, new boolean[count])) {
                return false;
            }
        }
        return true;
    }

    private static boolean assign(int requirement, boolean[][] allowed, int[] owners, boolean[] visited) {
        for (int slot = 0; slot < owners.length; slot++) {
            if (visited[slot] || !allowed[requirement][slot]) {
                continue;
            }

            visited[slot] = true;
            int owner = owners[slot];
            if (owner == 0 || assign(owner - 1, allowed, owners, visited)) {
                owners[slot] = requirement + 1;
                return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(SimpleContainer input, RegistryAccess access) {
        return outputCopy();
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return outputCopy();
    }

    ItemStack outputCopy() {
        return output.copy();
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
        return InfusionRegistration.INFUSION.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return InfusionRegistration.SERIALIZER.get();
    }
}
