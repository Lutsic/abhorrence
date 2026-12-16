
package com.abhorrence.core.client.gui;

import com.abhorrence.core.knowledge.KnowledgeManager;
import com.abhorrence.core.client.ClientKnowledgeCache;

import com.mojang.blaze3d.matrix.MatrixStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.text.StringTextComponent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class ItemListPanel {

    private static final int CELL_SIZE = 32;
    private static final int CELL_GAP = 4;
    private static final int SEARCH_HEIGHT = 18;

    private final KnowledgeManager knowledge;
    private final TextFieldWidget searchField;
    private final List<Entry> entries = new ArrayList<>();

    private int x;
    private int y;
    private int width;
    private int height;

    private int scrollOffset;
    private ResourceLocation selectedItem;
    private boolean showUnnamedOnly = false;

    private static final int FILTER_BUTTON_WIDTH = 48;
    private static final int FILTER_BUTTON_GAP = 4;

    private int lastRevision = -1;

    public ItemListPanel(
            KnowledgeManager knowledge,
            FontRenderer font,
            int x,
            int y,
            int width,
            int height
    ) {
        this.knowledge = knowledge;

        this.searchField = new TextFieldWidget(
                font,
                x + 5,
                y + 5,
                width - 10,
                SEARCH_HEIGHT,
                new StringTextComponent("Search")
        );

        this.searchField.setMaxStringLength(128);

        setBounds(x, y, width, height);
        refresh();
    }

    public void setBounds(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        searchField.x = x + 5;
        searchField.y = y + 5;

        searchField.setWidth(
                width - 10 - FILTER_BUTTON_WIDTH - FILTER_BUTTON_GAP
        );
    }

    public void refresh() {
        entries.clear();

        for (ResourceLocation id : ClientKnowledgeCache.getDiscoveredItems()) {
            Item item = Registry.ITEM.getOrDefault(id);

            if (item == null || item == net.minecraft.item.Items.AIR) {
                continue;
            }

            entries.add(new Entry(id, new ItemStack(item)));
        }

        entries.sort(Comparator.comparing(
                entry -> entry.id.toString()
        ));

        lastRevision = ClientKnowledgeCache.getRevision();
        scrollOffset = 0;
    }

    private void updateIfNeeded() {
        if (lastRevision != ClientKnowledgeCache.getRevision()) {
            refresh();
        }
    }

    public void render(
            MatrixStack matrixStack,
            FontRenderer font,
            int mouseX,
            int mouseY
    ) {
        updateIfNeeded();
        searchField.render(matrixStack, mouseX, mouseY, 0);

        int buttonX = x + width - 5 - FILTER_BUTTON_WIDTH;
        int buttonY = y + 5;

        boolean buttonHovered =
                mouseX >= buttonX
                        && mouseX < buttonX + FILTER_BUTTON_WIDTH
                        && mouseY >= buttonY
                        && mouseY < buttonY + SEARCH_HEIGHT;

        int buttonColor;

        if (showUnnamedOnly) {
            buttonColor = buttonHovered ? 0xFF777777 : 0xFF555555;
        } else {
            buttonColor = buttonHovered ? 0xFF505050 : 0xFF353535;
        }

        AbstractGui.fill(
                matrixStack,
                buttonX,
                buttonY,
                buttonX + FILTER_BUTTON_WIDTH,
                buttonY + SEARCH_HEIGHT,
                buttonColor
        );

        String buttonText = "No name";

        font.drawString(
                matrixStack,
                buttonText,
                buttonX + (FILTER_BUTTON_WIDTH - font.getStringWidth(buttonText)) / 2,
                buttonY + 5,
                0xFFFFFF
        );

        List<Entry> filtered = getFilteredEntries();

        int columns = getColumnCount();
        int listY = y + SEARCH_HEIGHT + 14;
        int listHeight = height - SEARCH_HEIGHT - 20;
        int rowStep = CELL_SIZE + CELL_GAP;

        int visibleRows = Math.max(0, listHeight / rowStep);
        int totalRows = (filtered.size() + columns - 1) / columns;
        int maxScroll = Math.max(0, totalRows - visibleRows);

        scrollOffset = Math.min(scrollOffset, maxScroll);

        for (int i = 0; i < filtered.size(); i++) {
            int row = i / columns;
            int column = i % columns;

            if (row < scrollOffset || row >= scrollOffset + visibleRows) {
                continue;
            }

            Entry entry = filtered.get(i);

            int cellX = x + 5 + column * rowStep;
            int cellY = listY + (row - scrollOffset) * rowStep;

            boolean hovered =
                    mouseX >= cellX &&
                            mouseX < cellX + CELL_SIZE &&
                            mouseY >= cellY &&
                            mouseY < cellY + CELL_SIZE;

            boolean selected = entry.id.equals(selectedItem);

            int background = selected
                    ? 0xFF555555
                    : hovered ? 0xFF414141 : 0xFF303030;

            AbstractGui.fill(
                    matrixStack,
                    cellX,
                    cellY,
                    cellX + CELL_SIZE,
                    cellY + CELL_SIZE,
                    background
            );

            Minecraft.getInstance().getItemRenderer()
                    .renderItemAndEffectIntoGUI(
                            entry.stack,
                            cellX + 8,
                            cellY + 8
                    );
        }

        String count = filtered.size() + " items";

        font.drawString(
                matrixStack,
                count,
                x + width - font.getStringWidth(count) - 7,
                y + height - 10,
                0x888888
        );
    }

    private int getColumnCount() {
        return Math.max(
                1,
                (width - 10 + CELL_GAP) / (CELL_SIZE + CELL_GAP)
        );
    }

    private List<Entry> getFilteredEntries() {
        updateIfNeeded();
        String query = searchField.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (query.isEmpty() && !showUnnamedOnly) {
            return entries;
        }

        List<Entry> result = new ArrayList<>();

        for (Entry entry : entries) {
            String id = entry.id.toString().toLowerCase(Locale.ROOT);
            String customName = ClientKnowledgeCache.getCustomName(entry.id)
                    .orElse("");

            if (showUnnamedOnly && !customName.isEmpty()) {
                continue;
            }

            if (customName.toLowerCase(Locale.ROOT).contains(query)) {
                result.add(entry);
            }
        }

        return result;
    }

    public String getHoveredCustomName(double mouseX, double mouseY) {
        int columns = getColumnCount();
        int listY = y + SEARCH_HEIGHT + 14;
        int listHeight = height - SEARCH_HEIGHT - 20;
        int rowStep = CELL_SIZE + CELL_GAP;

        int visibleRows = Math.max(0, listHeight / rowStep);

        if (mouseX < x || mouseX >= x + width
                || mouseY < listY || mouseY >= listY + visibleRows * rowStep) {
            return null;
        }

        int column = ((int) mouseX - x - 5) / rowStep;
        int row = ((int) mouseY - listY) / rowStep;

        if (column < 0 || column >= columns || row < 0) {
            return null;
        }

        int index = (row + scrollOffset) * columns + column;

        List<Entry> filtered = getFilteredEntries();

        if (index < 0 || index >= filtered.size()) {
            return null;
        }

        Entry entry = filtered.get(index);

        int cellX = x + 5 + column * rowStep;
        int cellY = listY + row * rowStep;

        if (mouseX < cellX || mouseX >= cellX + CELL_SIZE
                || mouseY < cellY || mouseY >= cellY + CELL_SIZE) {
            return null;
        }

        return ClientKnowledgeCache.getCustomName(entry.id).orElse(null);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int buttonX = x + width - 5 - FILTER_BUTTON_WIDTH;
        int buttonY = y + 5;

        if (mouseX >= buttonX
                && mouseX < buttonX + FILTER_BUTTON_WIDTH
                && mouseY >= buttonY
                && mouseY < buttonY + SEARCH_HEIGHT
                && button == 0) {

            showUnnamedOnly = !showUnnamedOnly;
            scrollOffset = 0;

            getFilteredEntries();
            refresh();

            return true;
        }

        if (searchField.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        if (button != 0) {
            return false;
        }

        int columns = getColumnCount();
        int listY = y + SEARCH_HEIGHT + 14;
        int rowStep = CELL_SIZE + CELL_GAP;

        int column = ((int) mouseX - x - 5) / rowStep;
        int row = ((int) mouseY - listY) / rowStep;

        if (column < 0 || column >= columns || row < 0) {
            return false;
        }

        int cellX = x + 5 + column * rowStep;
        int cellY = listY + row * rowStep;

        if (mouseX < cellX || mouseX >= cellX + CELL_SIZE
                || mouseY < cellY || mouseY >= cellY + CELL_SIZE) {
            return false;
        }

        int index = (row + scrollOffset) * columns + column;
        List<Entry> filtered = getFilteredEntries();

        if (index >= 0 && index < filtered.size()) {
            selectedItem = filtered.get(index).id;
            return true;
        }

        return false;
    }

    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double delta
    ) {
        int listY = y + SEARCH_HEIGHT + 14;

        if (mouseX < x || mouseX >= x + width
                || mouseY < listY || mouseY >= y + height) {
            return false;
        }

        List<Entry> filtered = getFilteredEntries();

        int columns = getColumnCount();
        int visibleRows = Math.max(
                0,
                (height - SEARCH_HEIGHT - 20) / (CELL_SIZE + CELL_GAP)
        );

        int totalRows = (filtered.size() + columns - 1) / columns;
        int maxScroll = Math.max(0, totalRows - visibleRows);

        scrollOffset -= (int) Math.signum(delta);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));

        return true;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return searchField.keyPressed(keyCode, scanCode, modifiers);
    }

    public boolean charTyped(char character, int modifiers) {
        return searchField.charTyped(character, modifiers);
    }

    public ResourceLocation getSelectedItem() {
        return selectedItem;
    }

    public void clearSelection() {
        selectedItem = null;
    }

    private static final class Entry {
        private final ResourceLocation id;
        private final ItemStack stack;

        private Entry(ResourceLocation id, ItemStack stack) {
            this.id = id;
            this.stack = stack;
        }
    }
}
