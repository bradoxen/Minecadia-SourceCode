package org.infusedpvp.features.types.event.treasurecove.data;

public enum ChestStatus {
    INACTIVE("&c&lINACTIVE"),
    CLAIMED("&a&lCLAIMED"),
    UNCLAIMED("&e&lUNCLAIMED");

    private final String displayName;

    public String getDisplayName() {
        return this.displayName;
    }

    ChestStatus(String displayName) {
        this.displayName = displayName;
    }
}


