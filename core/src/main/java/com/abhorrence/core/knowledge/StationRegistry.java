package com.abhorrence.core.knowledge;

import net.minecraft.inventory.container.Container;
import net.minecraft.util.ResourceLocation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import net.minecraft.inventory.container.BlastFurnaceContainer;
import net.minecraft.inventory.container.BrewingStandContainer;
import net.minecraft.inventory.container.CartographyContainer;
import net.minecraft.inventory.container.EnchantmentContainer;
import net.minecraft.inventory.container.FurnaceContainer;
import net.minecraft.inventory.container.GrindstoneContainer;
import net.minecraft.inventory.container.LoomContainer;
import net.minecraft.inventory.container.RepairContainer;
import net.minecraft.inventory.container.SmithingTableContainer;
import net.minecraft.inventory.container.SmokerContainer;
import net.minecraft.inventory.container.StonecutterContainer;

public final class StationRegistry {

    private static final Map<Class<? extends Container>, ResourceLocation>
            STATIONS = new LinkedHashMap<>();

    private StationRegistry() {
    }

    public static void registerVanillaStations() {
        register(
                FurnaceContainer.class,
                new ResourceLocation("minecraft", "furnace")
        );

        register(
                BlastFurnaceContainer.class,
                new ResourceLocation("minecraft", "blast_furnace")
        );

        register(
                SmokerContainer.class,
                new ResourceLocation("minecraft", "smoker")
        );

        register(
                BrewingStandContainer.class,
                new ResourceLocation("minecraft", "brewing_stand")
        );

        register(
                EnchantmentContainer.class,
                new ResourceLocation("minecraft", "enchanting")
        );

        register(
                RepairContainer.class,
                new ResourceLocation("minecraft", "anvil")
        );

        register(
                GrindstoneContainer.class,
                new ResourceLocation("minecraft", "grindstone")
        );

        register(
                LoomContainer.class,
                new ResourceLocation("minecraft", "loom")
        );

        register(
                CartographyContainer.class,
                new ResourceLocation("minecraft", "cartography")
        );

        register(
                SmithingTableContainer.class,
                new ResourceLocation("minecraft", "smithing")
        );

        register(
                StonecutterContainer.class,
                new ResourceLocation("minecraft", "stonecutter")
        );
    }

    public static void register(
            Class<? extends Container> containerClass,
            ResourceLocation stationId
    ) {
        if (containerClass == null || stationId == null) {
            throw new IllegalArgumentException(
                    "Container class and station ID cannot be null"
            );
        }

        ResourceLocation previous =
                STATIONS.putIfAbsent(containerClass, stationId);

        if (previous != null) {
            throw new IllegalStateException(
                    "Container already registered: "
                            + containerClass.getName()
                            + " -> "
                            + previous
            );
        }
    }

    public static Optional<ResourceLocation> getStationId(
            Container container
    ) {
        if (container == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(
                STATIONS.get(container.getClass())
        );
    }

    public static Map<Class<? extends Container>, ResourceLocation>
    getRegisteredStations() {
        return Collections.unmodifiableMap(STATIONS);
    }
}
