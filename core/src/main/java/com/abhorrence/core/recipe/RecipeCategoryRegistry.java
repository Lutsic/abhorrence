package com.abhorrence.core.recipe;

import com.abhorrence.core.knowledge.KnowledgeManager;

import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.util.ResourceLocation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class RecipeCategoryRegistry {

    private static final ResourceLocation CRAFTING_STATION =
            new ResourceLocation("minecraft", "crafting");

    private final Map<ResourceLocation, Set<IRecipeType<?>>> typesByCategory =
            new LinkedHashMap<>();

    private final Map<ResourceLocation, Set<ResourceLocation>> stationsByCategory =
            new LinkedHashMap<>();

    private final Map<IRecipeType<?>, Set<ResourceLocation>> categoriesByType =
            new LinkedHashMap<>();

    public void registerCategory(ResourceLocation categoryId) {
        if (categoryId == null) {
            throw new IllegalArgumentException(
                    "Category ID cannot be null"
            );
        }

        if (typesByCategory.containsKey(categoryId)) {
            throw new IllegalStateException(
                    "Category already registered: " + categoryId
            );
        }

        typesByCategory.put(
                categoryId,
                new LinkedHashSet<>()
        );

        stationsByCategory.put(
                categoryId,
                new LinkedHashSet<>()
        );
    }

    public void addRecipeType(
            ResourceLocation categoryId,
            IRecipeType<?> recipeType
    ) {
        requireCategory(categoryId);

        if (recipeType == null) {
            throw new IllegalArgumentException(
                    "Recipe type cannot be null"
            );
        }

        typesByCategory.get(categoryId).add(recipeType);

        categoriesByType
                .computeIfAbsent(
                        recipeType,
                        type -> new LinkedHashSet<>()
                )
                .add(categoryId);
    }

    public void addStation(
            ResourceLocation categoryId,
            ResourceLocation stationId
    ) {
        requireCategory(categoryId);

        if (stationId == null) {
            throw new IllegalArgumentException(
                    "Station ID cannot be null"
            );
        }

        stationsByCategory.get(categoryId).add(stationId);
    }

    private void requireCategory(ResourceLocation categoryId) {
        if (!typesByCategory.containsKey(categoryId)) {
            throw new IllegalArgumentException(
                    "Unknown recipe category: " + categoryId
            );
        }
    }

    public Set<ResourceLocation> getCategoriesForType(
            IRecipeType<?> recipeType
    ) {
        Set<ResourceLocation> categories =
                categoriesByType.get(recipeType);

        if (categories == null) {
            return Collections.emptySet();
        }

        return Collections.unmodifiableSet(categories);
    }

    public Set<IRecipeType<?>> getRecipeTypes(
            ResourceLocation categoryId
    ) {
        requireCategory(categoryId);

        return Collections.unmodifiableSet(
                typesByCategory.get(categoryId)
        );
    }

    public Set<ResourceLocation> getStations(
            ResourceLocation categoryId
    ) {
        requireCategory(categoryId);

        return Collections.unmodifiableSet(
                stationsByCategory.get(categoryId)
        );
    }

    public boolean isCategoryAvailable(
            KnowledgeManager knowledge,
            ResourceLocation categoryId
    ) {
        requireCategory(categoryId);

        for (ResourceLocation station :
                stationsByCategory.get(categoryId)) {

            if (CRAFTING_STATION.equals(station)
                    || knowledge.isStationDiscovered(station)) {
                return true;
            }
        }

        return false;
    }

    public boolean isRecipeAvailable(
            KnowledgeManager knowledge,
            RecipeEntry recipe
    ) {
        for (ResourceLocation category :
                getCategoriesForType(recipe.getType())) {

            if (isCategoryAvailable(knowledge, category)) {
                return true;
            }
        }

        return false;
    }

    public Set<ResourceLocation> getAvailableCategories(
            KnowledgeManager knowledge
    ) {
        Set<ResourceLocation> result = new LinkedHashSet<>();

        for (ResourceLocation category : typesByCategory.keySet()) {
            if (isCategoryAvailable(knowledge, category)) {
                result.add(category);
            }
        }

        return Collections.unmodifiableSet(result);
    }
}
