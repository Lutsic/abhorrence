package com.abhorrence.core.knowledge;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;

import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.Map;

public final class KnowledgeManager {

    private static final Logger LOGGER =
            LogManager.getLogger();

    private static final Gson GSON =
            new GsonBuilder()
                    .setPrettyPrinting()
                    .disableHtmlEscaping()
                    .create();

    private static final String DIRECTORY =
            "abhorrence/knowledge";

    private final UUID playerId;
    private final Path file;
    private final KnowledgeData data;
    private boolean dirty = false;
    private int revision = 0;

    public synchronized int getRevision() {
        return revision;
    }

    private KnowledgeManager(
            UUID playerId,
            KnowledgeData data
    ) {
        this.playerId = playerId;
        this.data = data;

        this.file = FMLPaths.GAMEDIR.get()
                .resolve(DIRECTORY)
                .resolve(playerId + ".json");
    }

    public synchronized boolean hasUnsavedChanges() {
        return dirty;
    }

    public static KnowledgeManager load(UUID playerId)
            throws IOException {

        Path file = FMLPaths.GAMEDIR.get()
                .resolve(DIRECTORY)
                .resolve(playerId + ".json");

        if (!Files.exists(file)) {
            return new KnowledgeManager(
                    playerId,
                    new KnowledgeData()
            );
        }

        KnowledgeData data;

        try (BufferedReader reader = Files.newBufferedReader(
                file,
                StandardCharsets.UTF_8
        )) {
            data = GSON.fromJson(reader, KnowledgeData.class);
        }

        if (data == null) {
            throw new IOException(
                    "Knowledge file is empty: " + file
            );
        }

        if (data.getVersion() > KnowledgeData.CURRENT_VERSION) {
            throw new IOException(
                    "Unsupported knowledge version: "
                            + data.getVersion()
            );
        }

        data.normalize();

        return new KnowledgeManager(playerId, data);
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public synchronized boolean discoverItem(
            ResourceLocation itemId
    ) {
        String id = itemId.toString();

        if (data.getDiscoveredItems().containsKey(id)) {
            return false;
        }

        data.getDiscoveredItems().put(
                id,
                new DiscoveredItem()
        );

        dirty = true;
        revision++;

        LOGGER.info(
                "[Abhorrence] Discovered item: {} ({})",
                id,
                playerId
        );

        return true;
    }

    public synchronized boolean discoverStation(
            ResourceLocation stationId
    ) {
        String id = stationId.toString();

        if (!data.getDiscoveredStations().add(id)) {
            return false;
        }

        dirty = true;

        LOGGER.info(
                "[Abhorrence] Discovered station: {} ({})",
                id,
                playerId
        );

        return true;
    }

    public synchronized boolean isItemDiscovered(
            ResourceLocation itemId
    ) {
        return data.getDiscoveredItems().containsKey(
                itemId.toString()
        );
    }

    public synchronized boolean isStationDiscovered(
            ResourceLocation stationId
    ) {
        return data.getDiscoveredStations().contains(
                stationId.toString()
        );
    }

    public synchronized boolean setCustomName(
            ResourceLocation itemId,
            String customName
    ) {
        DiscoveredItem item =
                data.getDiscoveredItems().get(itemId.toString());

        if (item == null) {
            return false;
        }

        String previousName = item.getCustomName();

        item.setCustomName(customName);

        if (java.util.Objects.equals(
                previousName,
                item.getCustomName()
        )) {
            return false;
        }

        dirty = true;

        return true;
    }

    public synchronized Optional<String> getCustomName(
            ResourceLocation itemId
    ) {
        DiscoveredItem item =
                data.getDiscoveredItems().get(itemId.toString());

        if (item == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(item.getCustomName());
    }

    public synchronized Set<ResourceLocation> getDiscoveredItems() {
        Set<ResourceLocation> result = new LinkedHashSet<>();

        for (String id : data.getDiscoveredItems().keySet()) {
            result.add(new ResourceLocation(id));
        }

        return Collections.unmodifiableSet(result);
    }

    public synchronized Set<ResourceLocation> getDiscoveredStations() {
        Set<ResourceLocation> result = new LinkedHashSet<>();

        for (String id : data.getDiscoveredStations()) {
            result.add(new ResourceLocation(id));
        }

        return Collections.unmodifiableSet(result);
    }

    public synchronized int getDiscoveredItemCount() {
        return data.getDiscoveredItems().size();
    }

    public synchronized int getDiscoveredStationCount() {
        return data.getDiscoveredStations().size();
    }

    public synchronized void save() throws IOException {
        Files.createDirectories(file.getParent());

        Path temporaryFile = file.resolveSibling(
                file.getFileName() + ".tmp"
        );

        try (BufferedWriter writer = Files.newBufferedWriter(
                temporaryFile,
                StandardCharsets.UTF_8
        )) {
            GSON.toJson(data, writer);
        }

        try {
            Files.move(
                    temporaryFile,
                    file,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(
                    temporaryFile,
                    file,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }

        dirty = false;
    }

    public synchronized void saveIfDirty() throws IOException {
        if (dirty) {
            save();
        }
    }

    public synchronized Map<ResourceLocation, String> getCustomNames() {
        Map<ResourceLocation, String> result = new LinkedHashMap<>();

        for (Map.Entry<String, DiscoveredItem> entry
                : data.getDiscoveredItems().entrySet()) {

            String name = entry.getValue().getCustomName();

            if (name != null && !name.isEmpty()) {
                result.put(
                        new ResourceLocation(entry.getKey()),
                        name
                );
            }
        }

        return Collections.unmodifiableMap(result);
    }
}
