package com.abhorrence.chemistry.recipe;

import net.minecraft.item.Item;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.tags.ItemTags;

import com.abhorrence.chemistry.ChemistryMod;

@Mod.EventBusSubscriber(modid = ChemistryMod.MOD_ID)
public class FuelHandler {

    @SubscribeEvent
    public static void onFuelBurnTime(FurnaceFuelBurnTimeEvent event) {
        if (ItemTags.WOOL.contains(event.getItemStack().getItem())) {
            event.setBurnTime(100);
        }
    }
}