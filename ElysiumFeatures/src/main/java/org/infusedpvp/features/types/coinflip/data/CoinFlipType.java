package org.infusedpvp.features.types.coinflip.data;

public enum CoinFlipType {
    MONEY("&aMoney", "&2$ &a"),
    GOLD("&6Gold", "&6⛃ &e");

    CoinFlipType(String displayName, String icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    private final String displayName;

    private final String icon;

    public String getDisplayName() {
        return this.displayName;
    }

    public String getIcon() {
        return this.icon;
    }

    public String getInternalName() {
        return name();
    }
}


 