package com.abhorrence.core.client;

import com.abhorrence.core.Abhorrence;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = Abhorrence.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public final class ItemTooltipHandler {

    private ItemTooltipHandler() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (event.getToolTip().isEmpty()) {
            return;
        }

        // Удаляем стандартное имя предмета.
        event.getToolTip().remove(0);

        ResourceLocation itemId =
                event.getItemStack().getItem().getRegistryName();

        if (itemId == null) {
            return;
        }

        ClientKnowledgeCache.getCustomName(itemId)
                .ifPresent(name ->
                        event.getToolTip().add(
                                0,
                                new StringTextComponent(name)
                        )
                );
    }
}