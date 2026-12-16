package com.abhorrence.core.knowledge;

import com.abhorrence.core.Abhorrence;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;

import java.io.IOException;

import net.minecraft.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;

import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.ItemCraftedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.ItemSmeltedEvent;

import com.abhorrence.core.network.NetworkHandler;
import net.minecraft.entity.player.ServerPlayerEntity;

@Mod.EventBusSubscriber(
        modid = Abhorrence.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class KnowledgeEvents {
    private static final Logger LOGGER =
            LogManager.getLogger();

    private static final ResourceLocation CAPABILITY_ID =
            new ResourceLocation(
                    Abhorrence.MOD_ID,
                    "knowledge"
            );

    private KnowledgeEvents() {
    }

    private static void discoverItem(
            PlayerEntity player,
            ResourceLocation itemId,
            KnowledgeManager knowledge
    ) {
        if (knowledge.discoverItem(itemId)
                && player instanceof ServerPlayerEntity) {

            NetworkHandler.sendKnowledge(
                    (ServerPlayerEntity) player,
                    knowledge,
                    true
            );
        }
    }

    private static void discoverStack(
            PlayerEntity player,
            ItemStack stack
    ) {
        if (player.world.isRemote || stack.isEmpty()) {
            return;
        }

        ResourceLocation itemId =
                stack.getItem().getRegistryName();

        if (itemId == null) {
            return;
        }

        player.getCapability(KnowledgeCapability.KNOWLEDGE)
                .ifPresent(knowledge ->
                        discoverItem(player, itemId, knowledge)
                );
    }

    @SubscribeEvent
    public static void attachCapabilities(
            AttachCapabilitiesEvent<Entity> event
    ) {
        if (!(event.getObject() instanceof PlayerEntity)) {
            return;
        }

        PlayerEntity player = (PlayerEntity) event.getObject();

        KnowledgeProvider provider = new KnowledgeProvider(player);

        event.addCapability(CAPABILITY_ID, provider);
        event.addListener(provider::invalidate);
    }

    @SubscribeEvent
    public static void onPlayerLogin(
            PlayerEvent.PlayerLoggedInEvent event
    ) {
        PlayerEntity player = event.getPlayer();

        player.getCapability(KnowledgeCapability.KNOWLEDGE)
                .ifPresent(knowledge -> {
                    LOGGER.info(
                            "[Abhorrence] Player logged in: name={}, uuid={}, discovered={}",
                            player.getGameProfile().getName(),
                            player.getGameProfile().getId(),
                            knowledge.getDiscoveredItemCount()
                    );

                    NetworkHandler.sendKnowledge(
                            (ServerPlayerEntity) player,
                            knowledge,
                            false
                    );
                });
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        PlayerEntity player = event.player;

        if (player.world.isRemote) {
            return;
        }

        player.getCapability(KnowledgeCapability.KNOWLEDGE)
                .ifPresent(knowledge -> {

                    // Scan inventory every second.
                    if (player.ticksExisted % 20 == 0) {
                        for (int i = 0;
                             i < player.inventory.getSizeInventory();
                             i++) {

                            ItemStack stack =
                                    player.inventory.getStackInSlot(i);

                            if (stack.isEmpty()) {
                                continue;
                            }

                            ResourceLocation itemId =
                                    stack.getItem().getRegistryName();

                            if (itemId != null) {
                                discoverItem(player, itemId, knowledge);
                            }
                        }
                    }

                    // Save every five seconds.
                    if (player.ticksExisted % 100 == 0) {
                        try {
                            knowledge.saveIfDirty();
                        } catch (IOException exception) {
                            LOGGER.error(
                                    "[Abhorrence] Failed to save knowledge for {}",
                                    player.getUniqueID(),
                                    exception
                            );
                        }
                    }
                });
    }

    @SubscribeEvent
    public static void onPlayerLogout(
            PlayerEvent.PlayerLoggedOutEvent event
    ) {
        PlayerEntity player = event.getPlayer();

        player.getCapability(KnowledgeCapability.KNOWLEDGE)
                .ifPresent(knowledge -> {
                    try {
                        knowledge.save();

                        LOGGER.info(
                                "Saved knowledge for {}",
                                player.getUniqueID()
                        );

                    } catch (IOException exception) {
                        LOGGER.error(
                                "Failed to save knowledge for {}",
                                player.getUniqueID(),
                                exception
                        );
                    }
                });
    }

    @SubscribeEvent
    public static void onItemPickup(EntityItemPickupEvent event) {
        discoverStack(
                event.getPlayer(),
                event.getItem().getItem()
        );
    }

    @SubscribeEvent
    public static void onItemCrafted(ItemCraftedEvent event) {
        discoverStack(
                event.getPlayer(),
                event.getCrafting()
        );
    }

    @SubscribeEvent
    public static void onItemSmelted(ItemSmeltedEvent event) {
        discoverStack(
                event.getPlayer(),
                event.getSmelting()
        );
    }
}