package com.abhorrence.core.client;

import com.abhorrence.core.Abhorrence;
import com.abhorrence.core.knowledge.KnowledgeCapability;
import com.abhorrence.core.knowledge.KnowledgeManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.text.StringTextComponent;

import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import com.abhorrence.core.client.gui.components.RecipeCard;
import com.abhorrence.core.client.gui.KnowledgeScreen;

import net.minecraft.client.util.InputMappings;
import net.minecraft.util.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;

import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(
        modid = Abhorrence.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class RecipeCardTestClient {

    private static final KeyBinding OPEN_TEST_SCREEN =
            new KeyBinding(
                    "key.abhorrence.recipe_card_test",
                    InputMappings.Type.KEYSYM,
                    GLFW.GLFW_KEY_K,
                    "key.categories.abhorrence"
            );

    private RecipeCardTestClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientRegistry.registerKeyBinding(OPEN_TEST_SCREEN);

            MinecraftForge.EVENT_BUS.addListener(
                    RecipeCardTestClient::onKeyInput
            );
        });
    }

    private static void onKeyInput(InputEvent.KeyInputEvent event) {
        if (event.getAction() != GLFW.GLFW_PRESS
                || !OPEN_TEST_SCREEN.isPressed()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null
                || minecraft.world == null
                || minecraft.currentScreen != null) {
            return;
        }

        KnowledgeManager knowledge = minecraft.player
                .getCapability(KnowledgeCapability.KNOWLEDGE)
                .orElse(null);

        if (knowledge == null) {
            return;
        }

        minecraft.displayGuiScreen(new KnowledgeScreen(knowledge));
    }
}
