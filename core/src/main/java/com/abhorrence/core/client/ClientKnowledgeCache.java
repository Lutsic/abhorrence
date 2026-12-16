
package com.abhorrence.core.client;

import net.minecraft.util.ResourceLocation;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class ClientKnowledgeCache {

    private static final Map<ResourceLocation, String> CUSTOM_NAMES =
            new HashMap<>();

    private static final Set<ResourceLocation> DISCOVERED_ITEMS =
            new HashSet<>();

    private static int revision = 0;

    private ClientKnowledgeCache() {
    }

    public static void replace(
            Set<ResourceLocation> discoveredItems,
            Map<ResourceLocation, String> names
    ) {
        boolean changed =
                !DISCOVERED_ITEMS.equals(discoveredItems)
                        || !CUSTOM_NAMES.equals(names);

        DISCOVERED_ITEMS.clear();
        DISCOVERED_ITEMS.addAll(discoveredItems);

        CUSTOM_NAMES.clear();
        CUSTOM_NAMES.putAll(names);

        if (changed) {
            revision++;
        }
    }

    public static Optional<String> getCustomName(ResourceLocation itemId) {
        return Optional.ofNullable(CUSTOM_NAMES.get(itemId));
    }

    public static void setCustomName(
            ResourceLocation itemId,
            String name
    ) {
        String normalized = name == null || name.trim().isEmpty()
                ? null
                : name.trim();

        String previous;

        if (normalized == null) {
            previous = CUSTOM_NAMES.remove(itemId);
        } else {
            previous = CUSTOM_NAMES.put(itemId, normalized);
        }

        if (!java.util.Objects.equals(previous, normalized)) {
            revision++;
        }
    }

    public static Set<ResourceLocation> getDiscoveredItems() {
        return Collections.unmodifiableSet(
                new HashSet<>(DISCOVERED_ITEMS)
        );
    }

    public static Map<ResourceLocation, String> getAll() {
        return Collections.unmodifiableMap(
                new HashMap<>(CUSTOM_NAMES)
        );
    }

    public static int getRevision() {
        return revision;
    }

    public static void clear() {
        DISCOVERED_ITEMS.clear();
        CUSTOM_NAMES.clear();
        revision++;
    }
}
