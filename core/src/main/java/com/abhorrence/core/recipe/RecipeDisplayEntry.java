
package com.abhorrence.core.recipe;

import com.abhorrence.core.knowledge.KnowledgeManager;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapedRecipe;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class RecipeDisplayEntry {

    private final ResourceLocation recipeId;

    private final List<DisplayIngredient> ingredients;

    private final int gridWidth;
    private final int gridHeight;

    private final boolean outputKnown;
    private final ItemStack output;

    public RecipeDisplayEntry(
            RecipeEntry recipe,
            KnowledgeManager knowledge
    ) {
        this.recipeId = recipe.getId();

        List<Ingredient> sourceIngredients =
                recipe.getIngredients();

        if (recipe.getRecipe() instanceof ShapedRecipe) {
            ShapedRecipe shaped =
                    (ShapedRecipe) recipe.getRecipe();

            this.gridWidth = shaped.getRecipeWidth();
            this.gridHeight = shaped.getRecipeHeight();

        } else {
            this.gridWidth = Math.max(
                    1,
                    Math.min(3, sourceIngredients.size())
            );

            this.gridHeight = Math.max(
                    1,
                    (sourceIngredients.size() + gridWidth - 1)
                            / gridWidth
            );
        }

        List<DisplayIngredient> visibleIngredients =
                new ArrayList<>();

        for (Ingredient ingredient : sourceIngredients) {
            visibleIngredients.add(
                    createDisplayIngredient(ingredient, knowledge)
            );
        }

        // Preserve the full shaped recipe grid.
        while (visibleIngredients.size()
                < gridWidth * gridHeight) {

            visibleIngredients.add(
                    new DisplayIngredient(
                            Collections.<ItemStack>emptyList(),
                            true
                    )
            );
        }

        this.ingredients = Collections.unmodifiableList(
                visibleIngredients
        );

        ItemStack recipeOutput = recipe.getOutput();

        if (!recipeOutput.isEmpty()) {
            ResourceLocation outputId =
                    Registry.ITEM.getKey(recipeOutput.getItem());

            this.outputKnown = outputId != null
                    && knowledge.isItemDiscovered(outputId);

            this.output = outputKnown
                    ? recipeOutput.copy()
                    : ItemStack.EMPTY;
        } else {
            this.outputKnown = false;
            this.output = ItemStack.EMPTY;
        }
    }

    private static DisplayIngredient createDisplayIngredient(
            Ingredient ingredient,
            KnowledgeManager knowledge
    ) {
        List<ItemStack> knownVariants = new ArrayList<>();

        boolean hasIngredient = false;

        for (ItemStack stack : ingredient.getMatchingStacks()) {
            if (stack.isEmpty()) {
                continue;
            }

            hasIngredient = true;

            ResourceLocation itemId =
                    Registry.ITEM.getKey(stack.getItem());

            if (itemId != null
                    && knowledge.isItemDiscovered(itemId)) {
                knownVariants.add(stack.copy());
            }
        }

        return new DisplayIngredient(
                knownVariants,
                !hasIngredient
        );
    }

    public ResourceLocation getRecipeId() {
        return recipeId;
    }

    public List<DisplayIngredient> getIngredients() {
        return ingredients;
    }

    public int getGridWidth() {
        return gridWidth;
    }

    public int getGridHeight() {
        return gridHeight;
    }

    public boolean isOutputKnown() {
        return outputKnown;
    }

    public ItemStack getOutput() {
        return output.copy();
    }

    public static final class DisplayIngredient {

        private final List<ItemStack> knownVariants;
        private final boolean empty;

        private DisplayIngredient(
                List<ItemStack> knownVariants,
                boolean empty
        ) {
            List<ItemStack> copies = new ArrayList<>();

            for (ItemStack stack : knownVariants) {
                copies.add(stack.copy());
            }

            this.knownVariants = Collections.unmodifiableList(copies);
            this.empty = empty;
        }

        public boolean isEmpty() {
            return empty;
        }

        public boolean isKnown() {
            return !empty && !knownVariants.isEmpty();
        }

        public boolean isUnknown() {
            return !empty && knownVariants.isEmpty();
        }

        public List<ItemStack> getKnownVariants() {
            List<ItemStack> copies = new ArrayList<>();

            for (ItemStack stack : knownVariants) {
                copies.add(stack.copy());
            }

            return Collections.unmodifiableList(copies);
        }
    }
}
