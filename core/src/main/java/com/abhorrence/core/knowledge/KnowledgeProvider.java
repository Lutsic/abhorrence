package com.abhorrence.core.knowledge;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Direction;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.UUID;

public final class KnowledgeProvider implements ICapabilityProvider {

    private static final Logger LOGGER = LogManager.getLogger();

    private final PlayerEntity player;
    private KnowledgeManager manager;

    private final LazyOptional<KnowledgeManager> optional;

    public KnowledgeProvider(PlayerEntity player) {
        this.player = player;
        this.optional = LazyOptional.of(this::loadManager);
    }

    private KnowledgeManager loadManager() {
        if (manager != null) {
            return manager;
        }

        UUID playerId = player.getGameProfile().getId();

        try {
            manager = KnowledgeManager.load(playerId);

            LOGGER.info(
                    "[Abhorrence] Loaded knowledge for {} ({})",
                    player.getGameProfile().getName(),
                    playerId
            );

            return manager;

        } catch (IOException exception) {
            LOGGER.error(
                    "[Abhorrence] Failed to load knowledge for {}",
                    playerId,
                    exception
            );

            throw new IllegalStateException(
                    "Failed to load player knowledge",
                    exception
            );
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            Direction side
    ) {
        return KnowledgeCapability.KNOWLEDGE.orEmpty(
                capability,
                optional
        );
    }

    public void invalidate() {
        optional.invalidate();
    }
}