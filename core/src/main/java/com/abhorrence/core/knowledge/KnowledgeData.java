package com.abhorrence.core.knowledge;

import com.google.gson.annotations.SerializedName;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class KnowledgeData {

    public static final int CURRENT_VERSION = 1;

    @SerializedName("version")
    private int version = CURRENT_VERSION;

    @SerializedName("discovered_items")
    private Map<String, DiscoveredItem> discoveredItems =
            new LinkedHashMap<>();

    @SerializedName("discovered_stations")
    private Set<String> discoveredStations =
            new LinkedHashSet<>();

    public KnowledgeData() {
    }

    public int getVersion() {
        return version;
    }

    Map<String, DiscoveredItem> getDiscoveredItems() {
        return discoveredItems;
    }

    Set<String> getDiscoveredStations() {
        return discoveredStations;
    }

    void normalize() {
        if (discoveredItems == null) {
            discoveredItems = new LinkedHashMap<>();
        }

        if (discoveredStations == null) {
            discoveredStations = new LinkedHashSet<>();
        }

        discoveredItems.entrySet().removeIf(
                entry -> entry.getKey() == null
                        || entry.getKey().trim().isEmpty()
                        || entry.getValue() == null
        );

        discoveredStations.removeIf(
                station -> station == null
                        || station.trim().isEmpty()
        );
    }
}
