package com.abhorrence.core.client.gui;

import com.abhorrence.core.knowledge.KnowledgeManager;
import com.abhorrence.core.network.NetworkHandler;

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

public final class ItemDetailsPanel {

    private final KnowledgeManager knowledge;
    private final ResourceLocation itemId;
    private final ItemStack stack;
    private final TextFieldWidget nameField;

    private int x;
    private int y;
    private int width;
    private int height;

    private boolean backRequested;

    public ItemDetailsPanel(
            KnowledgeManager knowledge,
            ResourceLocation itemId,
            FontRenderer font,
            int x,
            int y,
            int width,
            int height
    ) {
        this.knowledge = knowledge;
        this.itemId = itemId;

        Item item = Registry.ITEM.getOrDefault(itemId);
        this.stack = new ItemStack(item);

        this.nameField = new TextFieldWidget(
                font,
                x + 20,
                y + 105,
                width - 40,
                20,
                new StringTextComponent("Item name")
        );

        this.nameField.setMaxStringLength(64);
        this.nameField.setText(
                knowledge.getCustomName(itemId).orElse("")
        );

        setBounds(x, y, width, height);
    }

    public void setBounds(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        nameField.x = x + 20;
        nameField.y = y + 105;
        nameField.setWidth(width - 40);
    }

    public void render(
            MatrixStack matrixStack,
            FontRenderer font,
            int mouseX,
            int mouseY
    ) {
        // Back button
        AbstractGui.fill(
                matrixStack,
                x + 8,
                y + 5,
                x + 58,
                y + 23,
                0xFF353535
        );

        font.drawString(
                matrixStack,
                "< Back",
                x + 17,
                y + 10,
                0xFFFFFF
        );

        // Item icon
        Minecraft.getInstance().getItemRenderer()
                .renderItemAndEffectIntoGUI(
                        stack,
                        x + width / 2 - 8,
                        y + 35
                );

        AbstractGui.drawCenteredString(
                matrixStack,
                font,
                "Item name",
                x + width / 2,
                y + 75,
                0xFFFFFF
        );

        nameField.render(matrixStack, mouseX, mouseY, 0);

        // Save button
        int buttonX = x + width / 2 - 40;
        int buttonY = y + 145;

        boolean hovered = mouseX >= buttonX
                && mouseX < buttonX + 80
                && mouseY >= buttonY
                && mouseY < buttonY + 20;

        AbstractGui.fill(
                matrixStack,
                buttonX,
                buttonY,
                buttonX + 80,
                buttonY + 20,
                hovered ? 0xFF555555 : 0xFF404040
        );

        AbstractGui.drawCenteredString(
                matrixStack,
                font,
                "Save",
                buttonX + 40,
                buttonY + 6,
                0xFFFFFF
        );
    }

    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button
    ) {
        if (nameField.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        if (button != 0) {
            return false;
        }

        // Back
        if (mouseX >= x + 8 && mouseX < x + 58
                && mouseY >= y + 5 && mouseY < y + 23) {
            backRequested = true;
            return true;
        }

        // Save
        int buttonX = x + width / 2 - 40;
        int buttonY = y + 145;

        if (mouseX >= buttonX && mouseX < buttonX + 80
                && mouseY >= buttonY && mouseY < buttonY + 20) {
            NetworkHandler.setCustomName(
                    itemId,
                    nameField.getText()
            );
            return true;
        }

        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return nameField.keyPressed(keyCode, scanCode, modifiers);
    }

    public boolean charTyped(char character, int modifiers) {
        return nameField.charTyped(character, modifiers);
    }

    public boolean consumeBackRequested() {
        boolean result = backRequested;
        backRequested = false;
        return result;
    }
}
