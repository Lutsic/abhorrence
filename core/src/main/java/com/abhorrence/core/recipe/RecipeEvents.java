package com.abhorrence.core.recipe;

import com.abhorrence.core.Abhorrence;

import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = Abhorrence.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class RecipeEvents {

    private RecipeEvents() {
    }

    @SubscribeEvent
    public static void onAddReloadListeners(
            AddReloadListenerEvent event
    ) {
        event.addListener(
                new RecipeReloadListener(
                        event.getDataPackRegistries().getRecipeManager(),
                        Abhorrence.RECIPE_INDEX
                )
        );
    }
}
