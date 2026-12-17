package com.abhorrence.core.network;

import com.abhorrence.core.Abhorrence;
import com.abhorrence.core.client.ClientKnowledgeCache;
import com.abhorrence.core.knowledge.KnowledgeManager;
// import com.abhorrence.core.jei.JeiIngredientVisibility;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;

import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class NetworkHandler {

    private static final String PROTOCOL = "1";

    private static final SimpleChannel CHANNEL =
            NetworkRegistry.newSimpleChannel(
                    new ResourceLocation(Abhorrence.MOD_ID, "main"),
                    () -> PROTOCOL,
                    PROTOCOL::equals,
                    PROTOCOL::equals
            );

    private static int packetId = 0;

    private NetworkHandler() {
    }

    public static void register() {
        CHANNEL.registerMessage(
                packetId++,
                SyncPacket.class,
                SyncPacket::encode,
                SyncPacket::decode,
                SyncPacket::handle,
                java.util.Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
                packetId++,
                RenamePacket.class,
                RenamePacket::encode,
                RenamePacket::decode,
                RenamePacket::handle,
                java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
    }

    public static void sendKnowledge(
            ServerPlayerEntity player,
            KnowledgeManager knowledge,
            boolean announce
    ) {
        CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new SyncPacket(
                        knowledge.getDiscoveredItems(),
                        knowledge.getCustomNames(),
                        announce
                )
        );
    }

    public static void sendKnowledge(
            ServerPlayerEntity player,
            KnowledgeManager knowledge
    ) {
        sendKnowledge(player, knowledge, false);
    }

    public static void setCustomName(
            ResourceLocation itemId,
            String name
    ) {
        ClientKnowledgeCache.setCustomName(itemId, name);

        CHANNEL.sendToServer(
                new RenamePacket(itemId, name == null ? "" : name)
        );
    }


    private static final class SyncPacket {

        private final java.util.Set<ResourceLocation> discoveredItems;
        private final Map<ResourceLocation, String> names;
        private final boolean announce;

        private SyncPacket(
                java.util.Set<ResourceLocation> discoveredItems,
                Map<ResourceLocation, String> names,
                boolean announce
        ) {
            this.discoveredItems = new java.util.HashSet<>(discoveredItems);
            this.names = new HashMap<>(names);
            this.announce = announce;
        }

        private static void encode(
                SyncPacket packet,
                PacketBuffer buffer
        ) {
            buffer.writeVarInt(packet.discoveredItems.size());

            for (ResourceLocation id : packet.discoveredItems) {
                buffer.writeResourceLocation(id);
            }

            buffer.writeVarInt(packet.names.size());


            for (Map.Entry<ResourceLocation, String> entry
                    : packet.names.entrySet()) {

                buffer.writeResourceLocation(entry.getKey());
                buffer.writeString(entry.getValue());
            }
            buffer.writeBoolean(packet.announce);
        }

        private static SyncPacket decode(PacketBuffer buffer) {
            int itemCount = buffer.readVarInt();

            java.util.Set<ResourceLocation> discoveredItems =
                    new java.util.HashSet<>();

            for (int i = 0; i < itemCount; i++) {
                discoveredItems.add(buffer.readResourceLocation());
            }

            int nameCount = buffer.readVarInt();

            Map<ResourceLocation, String> names = new HashMap<>();

            for (int i = 0; i < nameCount; i++) {
                ResourceLocation id = buffer.readResourceLocation();
                String name = buffer.readString(256);

                names.put(id, name);
            }

            boolean announce = buffer.readBoolean();

            return new SyncPacket(
                    discoveredItems,
                    names,
                    announce
            );
        }

        private static void handle(
                SyncPacket packet,
                Supplier<net.minecraftforge.fml.network.NetworkEvent.Context> context
        ) {
            context.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(
                            net.minecraftforge.api.distmarker.Dist.CLIENT,
                            () -> () -> {
                                ClientKnowledgeCache.replace(
                                        packet.discoveredItems,
                                        packet.names
                                );
                                // JeiIngredientVisibility.refresh();

                                if (packet.announce) {
                                    com.abhorrence.core.client.DiscoveryNotification.show();
                                }
                            }
                    )
            );

            context.get().setPacketHandled(true);
        }
    }


    private static final class RenamePacket {

        private final ResourceLocation itemId;
        private final String name;

        private RenamePacket(ResourceLocation itemId, String name) {
            this.itemId = itemId;
            this.name = name;
        }

        private static void encode(
                RenamePacket packet,
                PacketBuffer buffer
        ) {
            buffer.writeResourceLocation(packet.itemId);
            buffer.writeString(packet.name);
        }

        private static RenamePacket decode(PacketBuffer buffer) {
            return new RenamePacket(
                    buffer.readResourceLocation(),
                    buffer.readString(256)
            );
        }

        private static void handle(
                RenamePacket packet,
                Supplier<net.minecraftforge.fml.network.NetworkEvent.Context> context
        ) {
            context.get().enqueueWork(() -> {
                ServerPlayerEntity player =
                        context.get().getSender();

                if (player == null) {
                    return;
                }

                player.getCapability(
                        com.abhorrence.core.knowledge.KnowledgeCapability.KNOWLEDGE
                ).ifPresent(knowledge -> {
                    if (!knowledge.isItemDiscovered(packet.itemId)) {
                        return;
                    }

                    knowledge.setCustomName(
                            packet.itemId,
                            packet.name
                    );

                    try {
                        knowledge.saveIfDirty();
                    } catch (IOException exception) {
                        Abhorrence.LOGGER.error(
                                "[Abhorrence] Failed to save custom item name",
                                exception
                        );
                    }

                    sendKnowledge(player, knowledge);
                });
            });

            context.get().setPacketHandled(true);
        }

    }
}