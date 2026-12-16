package com.abhorrence.core.knowledge;

import com.google.gson.annotations.SerializedName;

public final class DiscoveredItem {

    @SerializedName("custom_name")
    private String customName;

    public DiscoveredItem() {
        this.customName = null;
    }

    public String getCustomName() {
        return customName;
    }

    public void setCustomName(String customName) {
        if (customName == null || customName.trim().isEmpty()) {
            this.customName = null;
            return;
        }

        this.customName = customName.trim();
    }

    public boolean hasCustomName() {
        return customName != null;
    }
}
