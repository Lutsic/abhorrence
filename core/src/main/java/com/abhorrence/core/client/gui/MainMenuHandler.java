package com.abhorrence.core.client.gui;

import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.TranslationTextComponent;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = "abhorrence",
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class MainMenuHandler {

    private MainMenuHandler() {}

    @SubscribeEvent
    public static void onGuiInit(GuiScreenEvent.InitGuiEvent.Post event) {

        if (!(event.getGui() instanceof MainMenuScreen)) {
            return;
        }

        // Remove Singleplayer
        event.getWidgetList().stream()
                .filter(widget ->
                        widget instanceof Button
                                && ((Button) widget).getMessage()
                                instanceof TranslationTextComponent
                                && ((TranslationTextComponent) ((Button) widget).getMessage())
                                .getKey()
                                .equals("menu.singleplayer")
                )
                .findFirst()
                .ifPresent(event::removeWidget);

        // Add custom buttons
        MainMenuButtons.initialize(event);
    }
}
