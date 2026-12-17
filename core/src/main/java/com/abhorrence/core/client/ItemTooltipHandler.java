
package com.abhorrence.core.client;

import com.abhorrence.core.Abhorrence;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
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

    //@SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onItemTooltip(ItemTooltipEvent event) {
        ResourceLocation itemId =
                event.getItemStack().getItem().getRegistryName();

        if (itemId == null) {
            return;
        }

        event.getToolTip().removeIf(
                line -> line.getString().equals(
                        event.getItemStack().getDisplayName().getString()
                )
        );

        ClientKnowledgeCache.getCustomName(itemId)
                .ifPresent(name ->
                        event.getToolTip().add(
                                0,
                                new StringTextComponent(name)
                        )
                );
    }
}
