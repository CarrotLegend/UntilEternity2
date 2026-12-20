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

public class InfusionRecipeSerializer implements RecipeSerializer<InfusionRecipe> {
    @Override
    public InfusionRecipe fromJson(ResourceLocation id, JsonObject json) {
        JsonArray sides = GsonHelper.getAsJsonArray(json, "ingredients");
        checkSize(id, sides.size());
        NonNullList<Ingredient> inputs = NonNullList.create();
        inputs.add(readInput(id, json.get("center")));
        for (JsonElement element : sides) {
            inputs.add(readInput(id, element));
        }

        JsonObject result = GsonHelper.getAsJsonObject(json, "result");
        int count = GsonHelper.getAsInt(result, "count", 1);
        ItemStack output = CraftingHelper.getItemStack(result, true, true);
        if (output.isEmpty() || count < 1 || count > output.getMaxStackSize() || count != output.getCount()) {
            throw new JsonSyntaxException(id + " has an invalid infusion result");
        }
        return new InfusionRecipe(id, inputs, output);
    }

    private static Ingredient readInput(ResourceLocation id, JsonElement element) {
        if (element == null || element.isJsonNull() || element.isJsonObject() && element.getAsJsonObject().has("count")) {
            throw new JsonSyntaxException(id + " requires a center and one item per pedestal");
        }

        Ingredient input = Ingredient.fromJson(element);
        if (input.isEmpty()) {
            throw new JsonSyntaxException(id + " contains an empty infusion ingredient");
        }
        return input;
    }

    private static void checkSize(ResourceLocation id, int size) {
        if (size < 1 || size > InfusionRecipe.MAX_PEDESTALS) {
            throw new JsonSyntaxException(id + " requires 1 to " + InfusionRecipe.MAX_PEDESTALS + " pedestals");
        }
    }

    @Override
    public InfusionRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        int size = buffer.readVarInt();
        checkSize(id, size);
        NonNullList<Ingredient> inputs = NonNullList.create();
        for (int i = 0; i < size + 1; i++) {
            inputs.add(Ingredient.fromNetwork(buffer));
        }
        return new InfusionRecipe(id, inputs, buffer.readItem());
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, InfusionRecipe recipe) {
        buffer.writeVarInt(recipe.getIngredients().size() - 1);
        for (Ingredient input : recipe.getIngredients()) {
            input.toNetwork(buffer);
        }
        buffer.writeItem(recipe.outputCopy());
    }
}
