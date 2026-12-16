package com.abhorrence.core.client;

import com.mojang.blaze3d.matrix.MatrixStack;

import net.minecraft.client.Minecraft;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = "abhorrence",
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class DiscoveryNotification {

    private static final String MESSAGE = "New item discovered!";
    private static final long DISPLAY_TIME = 2500L;
    private static final long FADE_TIME = 500L;

    private static long showUntil = 0;

    private DiscoveryNotification() {
    }

    public static void show() {
        showUntil = System.currentTimeMillis() + DISPLAY_TIME;
    }

    @SubscribeEvent
    public static void render(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }

        long remaining = showUntil - System.currentTimeMillis();

        if (remaining <= 0) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        int width = minecraft.getMainWindow().getScaledWidth();
        int height = minecraft.getMainWindow().getScaledHeight();

        int textWidth = minecraft.fontRenderer.getStringWidth(MESSAGE);

        float x = (width - textWidth) / 2.0F;
        float y = height - 65;

        int alpha = 255;

        if (remaining < FADE_TIME) {
            alpha = (int) (255 * remaining / (float) FADE_TIME);
        }

        int color = (alpha << 24) | 0xFFFFFF;

        MatrixStack matrixStack = event.getMatrixStack();

        minecraft.fontRenderer.drawStringWithShadow(
                matrixStack,
                MESSAGE,
                x,
                y,
                color
        );
    }
}
