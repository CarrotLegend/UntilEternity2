package com.untileternity2.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.crafting.CraftingHelper;

public class ShapingRecipeSerializer implements RecipeSerializer<ShapingRecipe> {
    @Override
    public ShapingRecipe fromJson(ResourceLocation id, JsonObject json) {
        JsonArray array = GsonHelper.getAsJsonArray(json, "ingredients");
        checkSize(id, array.size());
        NonNullList<Ingredient> ingredients = NonNullList.create();
        for (JsonElement element : array) {
            if (element.isJsonObject() && element.getAsJsonObject().has("count")) {
                throw new JsonSyntaxException(id + " requires one entry per input item");
            }

            Ingredient ingredient = Ingredient.fromJson(element);
            if (ingredient.isEmpty()) {
                throw new JsonSyntaxException(id + " contains an empty ingredient");
            }
            ingredients.add(ingredient);
        }

        JsonObject output = GsonHelper.getAsJsonObject(json, "result");
        ItemStack result = CraftingHelper.getItemStack(output, true, true);
        if (result.isEmpty() || result.getCount() > result.getMaxStackSize()
                || result.getCount() != GsonHelper.getAsInt(output, "count", 1)) {
            throw new JsonSyntaxException(id + " has an invalid result count");
        }
        return new ShapingRecipe(id, ingredients, result);
    }

    @Override
    public ShapingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        checkSize(id, count);
        NonNullList<Ingredient> ingredients = NonNullList.create();
        for (int i = 0; i < count; i++) {
            ingredients.add(Ingredient.fromNetwork(buffer));
        }

        return new ShapingRecipe(id, ingredients, buffer.readItem());
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, ShapingRecipe recipe) {
        buffer.writeVarInt(recipe.getIngredients().size());
        for (Ingredient ingredient : recipe.getIngredients()) {
            ingredient.toNetwork(buffer);
        }
        buffer.writeItem(recipe.outputCopy());
    }

    private static void checkSize(ResourceLocation id, int size) {
        if (size < 1 || size > ShapingRecipe.MAX_INPUTS) {
            throw new JsonSyntaxException(id + " requires 1 to " + ShapingRecipe.MAX_INPUTS + " ingredients");
        }
    }
}
