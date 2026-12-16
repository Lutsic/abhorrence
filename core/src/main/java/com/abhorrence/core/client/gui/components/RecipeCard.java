
package com.abhorrence.core.client.gui.components;

import com.abhorrence.core.recipe.RecipeDisplayEntry;

import com.mojang.blaze3d.matrix.MatrixStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RecipeCard {

    private static final int SLOT_SIZE = 18;
    private static final int SLOT_GAP = 2;

    private static final int CARD_PADDING = 6;
    private static final int HEADER_HEIGHT = 20;
    private static final int OUTPUT_GAP = 18;

    private static final int BACKGROUND = 0xCC202020;
    private static final int SLOT_BACKGROUND = 0xFF383838;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int MUTED_COLOR = 0xFFAAAAAA;

    private RecipeCard() {
    }

    public static final class State {

        private static final int SWITCH_INTERVAL = 40;

        private int ticks;

        public void tick() {
            ticks++;
        }

        private int getVariant(int ingredientIndex, int count) {
            if (count <= 0) {
                return 0;
            }

            return (ticks / SWITCH_INTERVAL) % count;
        }
    }

    public static int getHeight(RecipeDisplayEntry recipe) {
        int rows = Math.max(1, recipe.getGridHeight());

        int gridHeight =
                rows * SLOT_SIZE + (rows - 1) * SLOT_GAP;

        return HEADER_HEIGHT + gridHeight + CARD_PADDING * 2;
    }

    public static ItemStack render(
            Minecraft minecraft,
            MatrixStack matrixStack,
            int x,
            int y,
            int width,
            RecipeDisplayEntry recipe,
            State state,
            int mouseX,
            int mouseY
    ) {
        List<RecipeDisplayEntry.DisplayIngredient> ingredients =
                recipe.getIngredients();

        int columns = Math.max(1, recipe.getGridWidth());
        int rows = Math.max(1, recipe.getGridHeight());

        int gridWidth =
                columns * SLOT_SIZE + (columns - 1) * SLOT_GAP;

        int gridHeight =
                rows * SLOT_SIZE + (rows - 1) * SLOT_GAP;

        int contentHeight = Math.max(gridHeight, SLOT_SIZE);
        int height = getHeight(recipe);

        AbstractGui.fill(
                matrixStack,
                x,
                y,
                x + width,
                y + height,
                BACKGROUND
        );

        String recipeName = minecraft.fontRenderer.trimStringToWidth(
                recipe.getRecipeId().toString(),
                width - CARD_PADDING * 2
        );

        minecraft.fontRenderer.drawString(
                matrixStack,
                recipeName,
                x + CARD_PADDING,
                y + 5,
                MUTED_COLOR
        );

        int contentX = x + CARD_PADDING;
        int contentY = y + HEADER_HEIGHT;

        ItemStack hoveredStack = ItemStack.EMPTY;

        for (int i = 0; i < ingredients.size(); i++) {
            int column = i % columns;
            int row = i / columns;

            int slotX = contentX + column * (SLOT_SIZE + SLOT_GAP);
            int slotY = contentY + row * (SLOT_SIZE + SLOT_GAP);

            RecipeDisplayEntry.DisplayIngredient ingredient =
                    ingredients.get(i);

            if (ingredient.isEmpty()) {
                continue;
            }

            AbstractGui.fill(
                    matrixStack,
                    slotX,
                    slotY,
                    slotX + SLOT_SIZE,
                    slotY + SLOT_SIZE,
                    SLOT_BACKGROUND
            );

            if (ingredient.isKnown()) {
                List<ItemStack> variants =
                        ingredient.getKnownVariants();

                if (!variants.isEmpty()) {
                    int variantIndex = state.getVariant(
                            i,
                            variants.size()
                    );

                    ItemStack stack = variants.get(variantIndex);

                    minecraft.getItemRenderer()
                            .renderItemAndEffectIntoGUI(
                                    stack,
                                    slotX + 1,
                                    slotY + 1
                            );

                    if (isHovered(
                            mouseX, mouseY,
                            slotX, slotY
                    )) {
                        hoveredStack = stack;
                    }
                }
            } else {
                drawUnknown(
                        minecraft,
                        matrixStack,
                        slotX,
                        slotY
                );
            }
        }

        int outputX = contentX + gridWidth + OUTPUT_GAP;
        int outputY = contentY + (contentHeight - SLOT_SIZE) / 2;

        AbstractGui.fill(
                matrixStack,
                outputX,
                outputY,
                outputX + SLOT_SIZE,
                outputY + SLOT_SIZE,
                SLOT_BACKGROUND
        );

        ItemStack output = recipe.getOutput();

        if (recipe.isOutputKnown() && !output.isEmpty()) {
            minecraft.getItemRenderer().renderItemAndEffectIntoGUI(
                    output,
                    outputX + 1,
                    outputY + 1
            );

            if (isHovered(mouseX, mouseY, outputX, outputY)) {
                hoveredStack = output;
            }
        } else {
            drawUnknown(
                    minecraft,
                    matrixStack,
                    outputX,
                    outputY
            );
        }

        int arrowX = contentX + gridWidth + OUTPUT_GAP / 2 - 3;
        int arrowY = outputY + 5;

        minecraft.fontRenderer.drawString(
                matrixStack,
                ">",
                arrowX,
                arrowY,
                TEXT_COLOR
        );

        return hoveredStack;
    }

    private static boolean isHovered(
            int mouseX,
            int mouseY,
            int x,
            int y
    ) {
        return mouseX >= x
                && mouseX < x + SLOT_SIZE
                && mouseY >= y
                && mouseY < y + SLOT_SIZE;
    }

    private static void drawUnknown(
            Minecraft minecraft,
            MatrixStack matrixStack,
            int x,
            int y
    ) {
        minecraft.fontRenderer.drawString(
                matrixStack,
                "?",
                x + 6,
                y + 5,
                TEXT_COLOR
        );
    }
}
