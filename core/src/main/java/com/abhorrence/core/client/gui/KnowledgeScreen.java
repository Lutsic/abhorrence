
package com.abhorrence.core.client.gui;

import com.abhorrence.core.knowledge.KnowledgeManager;

import com.mojang.blaze3d.matrix.MatrixStack;

import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.ResourceLocation;

public final class KnowledgeScreen extends Screen {

    private static final int PANEL_WIDTH = 320;
    private static final int PANEL_HEIGHT = 220;

    private static final int BACKGROUND = 0xEE151515;
    private static final int PANEL_BACKGROUND = 0xFF252525;
    private static final int TAB_BACKGROUND = 0xFF353535;
    private static final int SELECTED_TAB = 0xFF555555;

    private final KnowledgeManager knowledge;

    private Tab selectedTab = Tab.ITEMS;

    private ItemListPanel itemListPanel;
    private ItemDetailsPanel itemDetailsPanel;
    private boolean showingItemDetails;

    private int panelX;
    private int panelY;

    public KnowledgeScreen(KnowledgeManager knowledge) {
        super(new StringTextComponent("Abhorrence Knowledge"));
        this.knowledge = knowledge;
    }

    private enum Tab {
        ITEMS("Items"),
        RECIPES("Recipes"),
        PERIODIC_TABLE("Periodic Table");

        private final String title;

        Tab(String title) {
            this.title = title;
        }
    }

    @Override
    protected void init() {
        super.init();

        panelX = (width - PANEL_WIDTH) / 2;
        panelY = (height - PANEL_HEIGHT) / 2;

        if (itemListPanel == null) {
            itemListPanel = new ItemListPanel(
                    knowledge,
                    font,
                    panelX + 12,
                    panelY + 30,
                    PANEL_WIDTH - 24,
                    PANEL_HEIGHT - 38
            );
        } else {
            itemListPanel.setBounds(
                    panelX + 12,
                    panelY + 30,
                    PANEL_WIDTH - 24,
                    PANEL_HEIGHT - 38
            );
        }

        if (showingItemDetails && itemDetailsPanel != null) {
            itemDetailsPanel.setBounds(
                    panelX + 12,
                    panelY + 12,
                    PANEL_WIDTH - 24,
                    PANEL_HEIGHT - 24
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
        renderBackground(matrixStack);

        AbstractGui.fill(
                matrixStack,
                panelX,
                panelY,
                panelX + PANEL_WIDTH,
                panelY + PANEL_HEIGHT,
                BACKGROUND
        );

        // Основная область начинается под вкладками.
        AbstractGui.fill(
                matrixStack,
                panelX + 8,
                panelY + 29,
                panelX + PANEL_WIDTH - 8,
                panelY + PANEL_HEIGHT - 8,
                PANEL_BACKGROUND
        );

        // Вкладки рисуются последними, поэтому фон их не перекрывает.
        renderTabs(matrixStack, mouseX, mouseY);

        renderSelectedPanel(matrixStack, mouseX, mouseY);

        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    private void renderTabs(
            MatrixStack matrixStack,
            int mouseX,
            int mouseY
    ) {
        int tabY = panelY + 8;
        int tabWidth = (PANEL_WIDTH - 16) / 3;

        Tab[] tabs = Tab.values();

        for (int i = 0; i < tabs.length; i++) {
            int tabX = panelX + 8 + i * tabWidth;

            int color = tabs[i] == selectedTab
                    ? SELECTED_TAB
                    : TAB_BACKGROUND;

            AbstractGui.fill(
                    matrixStack,
                    tabX,
                    tabY,
                    tabX + tabWidth - 2,
                    tabY + 18,
                    color
            );

            drawCenteredString(
                    matrixStack,
                    font,
                    tabs[i].title,
                    tabX + tabWidth / 2 - 1,
                    tabY + 5,
                    0xFFFFFF
            );
        }
    }

    private void renderSelectedPanel(
            MatrixStack matrixStack,
            int mouseX,
            int mouseY
    ) {
        switch (selectedTab) {
            case ITEMS:
                if (showingItemDetails && itemDetailsPanel != null) {
                    itemDetailsPanel.render(
                            matrixStack,
                            font,
                            mouseX,
                            mouseY
                    );
                } else {
                    itemListPanel.render(
                            matrixStack,
                            font,
                            mouseX,
                            mouseY
                    );

                    String hoveredName = itemListPanel.getHoveredCustomName(
                            mouseX,
                            mouseY
                    );

                    if (hoveredName != null && !hoveredName.isEmpty()) {
                        renderTooltip(
                                matrixStack,
                                new StringTextComponent(hoveredName),
                                mouseX,
                                mouseY
                        );
                    }
                }
                break;

            case RECIPES:
                drawCenteredString(
                        matrixStack,
                        font,
                        "Recipe Viewer",
                        width / 2,
                        panelY + 85,
                        0xFFFFFF
                );
                break;

            case PERIODIC_TABLE:
                drawCenteredString(
                        matrixStack,
                        font,
                        "Periodic Table",
                        width / 2,
                        panelY + 85,
                        0xFFFFFF
                );

                drawCenteredString(
                        matrixStack,
                        font,
                        "Not implemented yet",
                        width / 2,
                        panelY + 105,
                        0x888888
                );
                break;
        }
    }

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button
    ) {
        if (button == 0) {
            int tabY = panelY + 8;
            int tabWidth = (PANEL_WIDTH - 16) / 3;

            if (mouseY >= tabY && mouseY < tabY + 18) {
                for (int i = 0; i < Tab.values().length; i++) {
                    int tabX = panelX + 8 + i * tabWidth;

                    if (mouseX >= tabX && mouseX < tabX + tabWidth - 2) {
                        selectedTab = Tab.values()[i];
                        return true;
                    }
                }
            }
        }

        if (selectedTab == Tab.ITEMS) {
            if (showingItemDetails) {
                if (itemDetailsPanel.mouseClicked(mouseX, mouseY, button)) {
                    if (itemDetailsPanel.consumeBackRequested()) {
                        showingItemDetails = false;
                        itemDetailsPanel = null;

                        itemListPanel.clearSelection();
                        itemListPanel.refresh();
                    }
                    return true;
                }
            } else if (itemListPanel.mouseClicked(mouseX, mouseY, button)) {
                ResourceLocation selected = itemListPanel.getSelectedItem();

                if (selected != null) {
                    itemDetailsPanel = new ItemDetailsPanel(
                            knowledge,
                            selected,
                            font,
                            panelX + 12,
                            panelY + 30,
                            PANEL_WIDTH - 24,
                            PANEL_HEIGHT - 38
                    );

                    showingItemDetails = true;
                }

                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double delta
    ) {
        if (selectedTab == Tab.ITEMS && !showingItemDetails
                && itemListPanel.mouseScrolled(mouseX, mouseY, delta)) {
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (selectedTab == Tab.ITEMS) {
            if (showingItemDetails) {
                if (itemDetailsPanel.keyPressed(keyCode, scanCode, modifiers)) {
                    return true;
                }
            } else if (itemListPanel.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        if (selectedTab == Tab.ITEMS) {
            if (showingItemDetails) {
                if (itemDetailsPanel.charTyped(character, modifiers)) {
                    return true;
                }
            } else if (itemListPanel.charTyped(character, modifiers)) {
                return true;
            }
        }

        return super.charTyped(character, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
