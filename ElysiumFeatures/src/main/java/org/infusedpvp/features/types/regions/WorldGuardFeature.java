package org.infusedpvp.features.types.regions;

import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.regions.listeners.RegionListener;

public class WorldGuardFeature extends Feature {
    public WorldGuardFeature() {
        super("WorldGuard", "&3&lRegions &8➼ &7");
    }

    public void onEnable() {
        registerListener(new RegionListener(FeaturesPlugin.getInstance()));
    }
}


