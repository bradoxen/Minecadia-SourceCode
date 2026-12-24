package org.infusedpvp.factionextras.feature.sandbot;

import org.infusedpvp.factionextras.feature.sandbot.manager.SandbotManager;
import org.infusedpvp.features.Feature;

public class SandbotFeature extends Feature {

    private SandbotManager manager;

    public SandbotFeature() {
        super("Sandbots", "&e&lSand Bot &8➼ &7");
    }

    @Override
    public void onEnable() {
        manager = new SandbotManager(this);
    }

    @Override
    public void onDisable() {

    }
}
