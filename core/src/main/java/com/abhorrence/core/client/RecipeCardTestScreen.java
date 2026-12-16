package com.abhorrence.core.client;

import com.abhorrence.core.Abhorrence;
import com.abhorrence.core.knowledge.KnowledgeManager;
import com.abhorrence.core.recipe.RecipeDisplayEntry;
import com.abhorrence.core.recipe.RecipeEntry;
import com.abhorrence.core.client.gui.components.RecipeCard;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputMappings;
import net.minecraft.item.crafting.ShapedRecipe;
import net.minecraft.util.text.StringTextComponent;

import net.minecraft.item.ItemStack;

import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.ArrayList;
import java.util.List;

public final class RecipeCardTestScreen extends Screen {

    private final KnowledgeManager knowledge;

    private final List<RecipeDisplayEntry> testRecipes =
            new ArrayList<>();

    private final List<RecipeCard.State> cardStates =
            new ArrayList<>();

    public RecipeCardTestScreen(KnowledgeManager knowledge) {
        super(new StringTextComponent("Recipe Card Test"));
        this.knowledge = knowledge;

        findTestRecipes();
        for (int i = 0; i < testRecipes.size(); i++) {
            cardStates.add(new RecipeCard.State());
        }
    }

    @Override
    public void tick() {
        super.tick();

        for (RecipeCard.State state : cardStates) {
            state.tick();
        }
    }

    private void findTestRecipes() {
        RecipeEntry recipe2x2 = null;
        RecipeEntry recipe3x3 = null;



        for (RecipeEntry entry :
                Abhorrence.RECIPE_INDEX.getAllRecipes()) {

            if (!(entry.getRecipe() instanceof ShapedRecipe)) {
                continue;
            }

            ShapedRecipe shaped =
                    (ShapedRecipe) entry.getRecipe();

            if (shaped.getRecipeWidth() == 2
                    && shaped.getRecipeHeight() == 2
                    && recipe2x2 == null) {
                recipe2x2 = entry;
            }

            if (shaped.getRecipeWidth() == 3
                    && shaped.getRecipeHeight() == 3
                    && recipe3x3 == null) {
                recipe3x3 = entry;
            }

            if (recipe2x2 != null && recipe3x3 != null) {
                break;
            }
        }

        if (recipe2x2 != null) {
            testRecipes.add(
                    new RecipeDisplayEntry(recipe2x2, knowledge)
            );
        }

        if (recipe3x3 != null) {
            testRecipes.add(
                    new RecipeDisplayEntry(recipe3x3, knowledge)
            );
        }
    }

    @Override
    public void render(
            MatrixStack matrixStack,
            int mouseX,
            int mouseY,
            float partialTicks
    ) {
        this.renderBackground(matrixStack);

        drawCenteredString(
                matrixStack,
                this.font,
                "Recipe Card Test",
                this.width / 2,
                15,
                0xFFFFFF
        );

        Minecraft minecraft = Minecraft.getInstance();

        int cardWidth = 176;
        int cardX = (this.width - cardWidth) / 2;
        int cardY = 40;

        if (testRecipes.isEmpty()) {
            drawCenteredString(
                    matrixStack,
                    this.font,
                    "No suitable recipes found",
                    this.width / 2,
                    60,
                    0xFF5555
            );
        }

        ItemStack hoveredStack = ItemStack.EMPTY;

        for (int i = 0; i < testRecipes.size(); i++) {
            RecipeDisplayEntry recipe = testRecipes.get(i);

            ItemStack cardHoveredStack = RecipeCard.render(
                    minecraft,
                    matrixStack,
                    cardX,
                    cardY,
                    cardWidth,
                    recipe,
                    cardStates.get(i),
                    mouseX,
                    mouseY
            );

            if (!cardHoveredStack.isEmpty()) {
                hoveredStack = cardHoveredStack;
            }

            cardY += RecipeCard.getHeight(recipe) + 12;
        }

        super.render(matrixStack, mouseX, mouseY, partialTicks);

        if (!hoveredStack.isEmpty()) {
            this.renderTooltip(
                    matrixStack,
                    hoveredStack,
                    mouseX,
                    mouseY
            );
        }

        drawCenteredString(
                matrixStack,
                this.font,
                "Press ESC to close",
                this.width / 2,
                this.height - 25,
                0xAAAAAA
        );

        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
