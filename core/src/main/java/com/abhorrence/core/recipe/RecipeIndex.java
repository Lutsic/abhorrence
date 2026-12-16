package com.abhorrence.core.recipe;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.RecipeManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.crafting.IRecipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RecipeIndex {

    private Map<ResourceLocation, RecipeEntry> recipes =
            new LinkedHashMap<>();

    private Map<Item, List<RecipeEntry>> byIngredient =
            new LinkedHashMap<>();

    private Map<Item, List<RecipeEntry>> byResult =
            new LinkedHashMap<>();

    public void rebuild(RecipeManager manager) {
        Map<ResourceLocation, RecipeEntry> newRecipes =
                new LinkedHashMap<>();

        Map<Item, Set<RecipeEntry>> newByIngredient =
                new LinkedHashMap<>();

        Map<Item, Set<RecipeEntry>> newByResult =
                new LinkedHashMap<>();

        for (IRecipe<?> recipe : manager.getRecipes()) {
            RecipeEntry entry = new RecipeEntry(recipe);

            newRecipes.put(entry.getId(), entry);

            // Индексируем ингредиенты.
            for (Ingredient ingredient : entry.getIngredients()) {
                for (ItemStack stack : ingredient.getMatchingStacks()) {
                    if (stack.isEmpty()) {
                        continue;
                    }

                    newByIngredient
                            .computeIfAbsent(
                                    stack.getItem(),
                                    item -> new LinkedHashSet<>()
                            )
                            .add(entry);
                }
            }

            // Индексируем результат.
            ItemStack output = entry.getOutput();

            if (!output.isEmpty()) {
                newByResult
                        .computeIfAbsent(
                                output.getItem(),
                                item -> new LinkedHashSet<>()
                        )
                        .add(entry);
            }
        }

        this.recipes = newRecipes;
        this.byIngredient = convertIndex(newByIngredient);
        this.byResult = convertIndex(newByResult);
    }

    private Map<Item, List<RecipeEntry>> convertIndex(
            Map<Item, Set<RecipeEntry>> source
    ) {
        Map<Item, List<RecipeEntry>> result =
                new LinkedHashMap<>();

        source.forEach((item, entries) ->
                result.put(
                        item,
                        Collections.unmodifiableList(
                                new ArrayList<>(entries)
                        )
                )
        );

        return result;
    }

    public List<RecipeEntry> getRecipesUsing(Item item) {
        return byIngredient.getOrDefault(
                item,
                Collections.emptyList()
        );
    }

    public List<RecipeEntry> getRecipesProducing(Item item) {
        return byResult.getOrDefault(
                item,
                Collections.emptyList()
        );
    }

    public List<RecipeEntry> getRecipesInvolving(Item item) {
        Set<RecipeEntry> result = new LinkedHashSet<>();

        result.addAll(getRecipesUsing(item));
        result.addAll(getRecipesProducing(item));

        return Collections.unmodifiableList(
                new ArrayList<>(result)
        );
    }

    public RecipeEntry getRecipe(ResourceLocation id) {
        return recipes.get(id);
    }

    public List<RecipeEntry> getAllRecipes() {
        return Collections.unmodifiableList(
                new ArrayList<>(recipes.values())
        );
    }

    public int getRecipeCount() {
        return recipes.size();
    }
}
