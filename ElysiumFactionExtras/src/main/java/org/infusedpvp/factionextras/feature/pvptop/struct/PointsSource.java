package org.infusedpvp.factionextras.feature.pvptop.struct;

import org.infusedpvp.commons.utils.StringUtil;

public enum PointsSource {
    KILL("&cKill"),
    CAPTURE("&2Capture Point"),
    KOTH("&5King of the Hill"),
    STRONGHOLD("&9Stronghold"),
    MINIGAME("&6Minigame"),
    EVENTS("&bEvent");

    private final String displayName;

    PointsSource(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return StringUtil.color(displayName);
    }

}