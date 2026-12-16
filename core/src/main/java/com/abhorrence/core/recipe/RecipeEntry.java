package com.abhorrence.core.recipe;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class RecipeEntry {

    private final IRecipe<?> recipe;
    private final List<Ingredient> ingredients;
    private final ItemStack output;

    public RecipeEntry(IRecipe<?> recipe) {
        this.recipe = recipe;

        this.ingredients = Collections.unmodifiableList(
                new ArrayList<>(recipe.getIngredients())
        );

        this.output = recipe.getRecipeOutput().copy();
    }

    public ResourceLocation getId() {
        return recipe.getId();
    }

    public IRecipeType<?> getType() {
        return recipe.getType();
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public ItemStack getOutput() {
        return output.copy();
    }

    public IRecipe<?> getRecipe() {
        return recipe;
    }
}
