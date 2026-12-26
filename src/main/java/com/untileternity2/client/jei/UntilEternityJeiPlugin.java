package com.untileternity2.client.jei;

import com.untileternity2.UntilEternity2;
import com.untileternity2.recipe.InfusionRecipe;
import com.untileternity2.recipe.ShapingRecipe;
import com.untileternity2.registry.InfusionRegistration;
import com.untileternity2.registry.ShapingRegistration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@JeiPlugin
public class UntilEternityJeiPlugin implements IModPlugin {
    static final RecipeType<ShapingRecipe> SHAPING =
            RecipeType.create(UntilEternity2.MOD_ID, "shaping", ShapingRecipe.class);
    static final RecipeType<InfusionRecipe> INFUSION =
            RecipeType.create(UntilEternity2.MOD_ID, "infusion", InfusionRecipe.class);

    private IRecipeManager recipeManager;
    private Map<ResourceLocation, RecipeSnapshot<ShapingRecipe>> shaping = Map.of();
    private Map<ResourceLocation, RecipeSnapshot<InfusionRecipe>> infusion = Map.of();
    private boolean refreshPending;

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(UntilEternity2.MOD_ID, "jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new ShapingRecipeCategory(gui), new InfusionRecipeCategory(gui));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ShapingRegistration.ALTAR.get()), SHAPING);
        registration.addRecipeCatalyst(new ItemStack(InfusionRegistration.ALTAR.get()), INFUSION);
        registration.addRecipeCatalyst(new ItemStack(InfusionRegistration.PEDESTAL.get()), INFUSION);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        shaping = recipes(ShapingRegistration.SHAPING.get());
        infusion = recipes(InfusionRegistration.INFUSION.get());
        registration.addRecipes(SHAPING, shaping.values().stream().map(RecipeSnapshot::recipe).toList());
        registration.addRecipes(INFUSION, infusion.values().stream().map(RecipeSnapshot::recipe).toList());
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        if (recipeManager == null) {
            MinecraftForge.EVENT_BUS.register(this);
        }
        recipeManager = runtime.getRecipeManager();
    }

    @Override
    public void onRuntimeUnavailable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        recipeManager = null;
        shaping = Map.of();
        infusion = Map.of();
        refreshPending = false;
    }

    @SubscribeEvent
    public void onRecipesUpdated(RecipesUpdatedEvent event) {
        refreshPending = true;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !refreshPending || recipeManager == null) {
            return;
        }

        refreshPending = false;
        shaping = refresh(SHAPING, shaping, recipes(ShapingRegistration.SHAPING.get()));
        infusion = refresh(INFUSION, infusion, recipes(InfusionRegistration.INFUSION.get()));
    }

    private <T> Map<ResourceLocation, RecipeSnapshot<T>> refresh(RecipeType<T> type,
            Map<ResourceLocation, RecipeSnapshot<T>> before, Map<ResourceLocation, RecipeSnapshot<T>> after) {
        List<T> removed = new ArrayList<>();
        List<T> added = new ArrayList<>();
        Map<ResourceLocation, RecipeSnapshot<T>> current = new LinkedHashMap<>();
        before.forEach((id, previous) -> {
            RecipeSnapshot<T> next = after.get(id);
            if (previous.sameIngredientsAndResult(next)) {
                current.put(id, previous);
            } else {
                removed.add(previous.recipe());
            }
        });
        after.forEach((id, next) -> {
            if (!current.containsKey(id)) {
                added.add(next.recipe());
                current.put(id, next);
            }
        });
        if (!removed.isEmpty()) {
            recipeManager.hideRecipes(type, removed);
        }
        if (!added.isEmpty()) {
            recipeManager.addRecipes(type, added);
            recipeManager.unhideRecipes(type, added);
        }
        return current;
    }

    private static <C extends Container, T extends Recipe<C>> Map<ResourceLocation, RecipeSnapshot<T>> recipes(
            net.minecraft.world.item.crafting.RecipeType<T> type) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            return Map.of();
        }

        Map<ResourceLocation, RecipeSnapshot<T>> result = new LinkedHashMap<>();
        for (T recipe : connection.getRecipeManager().getAllRecipesFor(type)) {
            result.put(recipe.getId(), RecipeSnapshot.capture(recipe, connection.registryAccess()));
        }
        return result;
    }

    private record RecipeSnapshot<T>(T recipe, List<List<ItemStack>> inputs, ItemStack result) {
        static <T extends Recipe<?>> RecipeSnapshot<T> capture(T recipe, RegistryAccess registries) {
            var inputs = recipe.getIngredients().stream()
                    .map(ingredient -> Arrays.stream(ingredient.getItems()).map(ItemStack::copy).toList())
                    .toList();
            return new RecipeSnapshot<>(recipe, inputs, recipe.getResultItem(registries).copy());
        }

        boolean sameIngredientsAndResult(RecipeSnapshot<T> other) {
            if (other == null || inputs.size() != other.inputs.size() || !ItemStack.matches(result, other.result)) {
                return false;
            }

            for (int i = 0; i < inputs.size(); i++) {
                List<ItemStack> first = inputs.get(i);
                List<ItemStack> second = other.inputs.get(i);
                if (first.size() != second.size()) {
                    return false;
                }
                for (int j = 0; j < first.size(); j++) {
                    if (!ItemStack.matches(first.get(j), second.get(j))) {
                        return false;
                    }
                }
            }
            return true;
        }
    }
}
