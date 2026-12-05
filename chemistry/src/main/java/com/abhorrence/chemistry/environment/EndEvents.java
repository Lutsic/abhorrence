package com.abhorrence.chemistry.environment;

import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "chemistry")
public class EndEvents {

    @SubscribeEvent
    public static void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.getWorld().isRemote()) {
            return;
        }

        if (event.getEntity() instanceof EnderDragonEntity) {
            event.setCanceled(true);
        }
    }
}
