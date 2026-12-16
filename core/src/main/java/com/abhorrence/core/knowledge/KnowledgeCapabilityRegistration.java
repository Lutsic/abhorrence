package com.abhorrence.core.knowledge;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;

public final class KnowledgeCapabilityRegistration {

    @CapabilityInject(KnowledgeCapability.class)
    public static final Capability<KnowledgeCapability> CAPABILITY = null;

    private KnowledgeCapabilityRegistration() {
    }
}