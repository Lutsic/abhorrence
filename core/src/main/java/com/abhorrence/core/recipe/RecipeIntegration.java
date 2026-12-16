
package com.abhorrence.core.recipe;

import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.util.ResourceLocation;

public final class RecipeIntegration {

    private RecipeIntegration() {
    }

    public static void registerVanilla(
            RecipeCategoryRegistry registry
    ) {
        registerCategory(
                registry,
                "crafting",
                IRecipeType.CRAFTING,
                "crafting"
        );

        registerCategory(
                registry,
                "smelting",
                IRecipeType.SMELTING,
                "furnace"
        );

        registerCategory(
                registry,
                "blasting",
                IRecipeType.BLASTING,
                "blast_furnace"
        );

        registerCategory(
                registry,
                "smoking",
                IRecipeType.SMOKING,
                "smoker"
        );

        registerCategory(
                registry,
                "stonecutting",
                IRecipeType.STONECUTTING,
                "stonecutter"
        );
    }

    private static void registerCategory(
            RecipeCategoryRegistry registry,
            String categoryName,
            IRecipeType<?> recipeType,
            String stationName
    ) {
        ResourceLocation categoryId =
                new ResourceLocation("abhorrence", categoryName);

        ResourceLocation stationId =
                new ResourceLocation("minecraft", stationName);

        registry.registerCategory(categoryId);
        registry.addRecipeType(categoryId, recipeType);
        registry.addStation(categoryId, stationId);
    }
}
