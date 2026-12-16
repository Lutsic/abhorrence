package com.abhorrence.core.knowledge;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;

public final class KnowledgeCapability {

    @CapabilityInject(KnowledgeManager.class)
    public static final Capability<KnowledgeManager> KNOWLEDGE = null;

    private KnowledgeCapability() {
    }
}