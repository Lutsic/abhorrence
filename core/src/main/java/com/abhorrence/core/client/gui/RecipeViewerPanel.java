package com.abhorrence.core.client.gui;

import com.abhorrence.core.knowledge.KnowledgeManager;
import com.abhorrence.core.recipe.RecipeDisplayEntry;
import com.abhorrence.core.recipe.RecipeDiscoveryService;
import com.abhorrence.core.recipe.RecipeIndex;

import net.minecraft.item.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class RecipeViewerPanel {

    private final RecipeIndex recipeIndex;
    private final RecipeDiscoveryService discoveryService;
    private final KnowledgeManager knowledge;

    private Item selectedItem;

    private List<RecipeDisplayEntry> recipes =
            Collections.emptyList();

    public RecipeViewerPanel(
            RecipeIndex recipeIndex,
            RecipeDiscoveryService discoveryService,
            KnowledgeManager knowledge
    ) {
        this.recipeIndex = recipeIndex;
        this.discoveryService = discoveryService;
        this.knowledge = knowledge;
    }

    public void selectItem(Item item) {
        this.selectedItem = item;
        refresh();
    }

    public void refresh() {
        if (selectedItem == null) {
            recipes = Collections.emptyList();
            return;
        }

        List<RecipeDisplayEntry> result =
                discoveryService.getDisplayRecipesInvolving(
                        recipeIndex,
                        knowledge,
                        selectedItem
                );

        recipes = Collections.unmodifiableList(
                new ArrayList<>(result)
        );
    }

    public Item getSelectedItem() {
        return selectedItem;
    }

    public List<RecipeDisplayEntry> getRecipes() {
        return recipes;
    }

    public boolean hasSelectedItem() {
        return selectedItem != null;
    }

    public boolean hasRecipes() {
        return !recipes.isEmpty();
    }

    public void clearSelection() {
        selectedItem = null;
        recipes = Collections.emptyList();
    }
}