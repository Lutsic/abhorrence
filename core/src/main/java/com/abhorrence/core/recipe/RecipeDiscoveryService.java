package com.abhorrence.core.recipe;

import com.abhorrence.core.knowledge.KnowledgeManager;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class RecipeDiscoveryService {

    private final RecipeCategoryRegistry categories;

    public RecipeDiscoveryService(
            RecipeCategoryRegistry categories
    ) {
        this.categories = categories;
    }

    public boolean isRecipeAvailable(
            KnowledgeManager knowledge,
            RecipeEntry recipe
    ) {
        return categories.isRecipeAvailable(
                knowledge,
                recipe
        );
    }

    public List<RecipeEntry> getAvailableRecipesInvolving(
            RecipeIndex index,
            KnowledgeManager knowledge,
            Item item
    ) {
        return filterAvailable(
                index.getRecipesInvolving(item),
                knowledge
        );
    }

    public List<RecipeEntry> getAvailableRecipesUsing(
            RecipeIndex index,
            KnowledgeManager knowledge,
            Item item
    ) {
        return filterAvailable(
                index.getRecipesUsing(item),
                knowledge
        );
    }

    public List<RecipeEntry> getAvailableRecipesProducing(
            RecipeIndex index,
            KnowledgeManager knowledge,
            Item item
    ) {
        return filterAvailable(
                index.getRecipesProducing(item),
                knowledge
        );
    }

    public List<RecipeEntry> getAvailableRecipesInCategory(
            RecipeIndex index,
            KnowledgeManager knowledge,
            ResourceLocation categoryId
    ) {
        List<RecipeEntry> result = new ArrayList<>();

        for (RecipeEntry recipe : index.getAllRecipes()) {
            if (categories.getCategoriesForType(recipe.getType())
                    .contains(categoryId)
                    && categories.isCategoryAvailable(
                    knowledge,
                    categoryId
            )) {
                result.add(recipe);
            }
        }

        return Collections.unmodifiableList(result);
    }

    private List<RecipeEntry> filterAvailable(
            List<RecipeEntry> recipes,
            KnowledgeManager knowledge
    ) {
        List<RecipeEntry> result = new ArrayList<>();

        for (RecipeEntry recipe : recipes) {
            if (isRecipeAvailable(knowledge, recipe)) {
                result.add(recipe);
            }
        }

        return Collections.unmodifiableList(result);
    }

    public List<RecipeDisplayEntry> getDisplayRecipesInvolving(
            RecipeIndex index,
            KnowledgeManager knowledge,
            Item item
    ) {
        List<RecipeDisplayEntry> result = new ArrayList<>();

        for (RecipeEntry recipe :
                getAvailableRecipesInvolving(index, knowledge, item)) {

            result.add(
                    new RecipeDisplayEntry(recipe, knowledge)
            );
        }

        return Collections.unmodifiableList(result);
    }
}
