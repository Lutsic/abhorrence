package com.abhorrence.core.knowledge;

import com.abhorrence.core.Abhorrence;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;

import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Optional;

@Mod.EventBusSubscriber(
        modid = Abhorrence.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class StationEvents {

    private static final Logger LOGGER =
            LogManager.getLogger();

    private StationEvents() {
    }

    @SubscribeEvent
    public static void onContainerOpen(
            PlayerContainerEvent.Open event
    ) {
        PlayerEntity player = event.getPlayer();

        if (player.world.isRemote) {
            return;
        }

        Optional<ResourceLocation> stationId =
                StationRegistry.getStationId(
                        event.getContainer()
                );

        if (!stationId.isPresent()) {
            return;
        }

        player.getCapability(KnowledgeCapability.KNOWLEDGE)
                .ifPresent(knowledge -> {
                    ResourceLocation id = stationId.get();

                    if (knowledge.discoverStation(id)) {
                        LOGGER.info(
                                "[Abhorrence] Player {} discovered station {}",
                                player.getGameProfile().getName(),
                                id
                        );
                    }
                });
    }
}
