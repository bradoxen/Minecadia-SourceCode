package org.infusedpvp.factionextras.feature.wild.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.infusedpvp.factionextras.feature.wild.WildFeature;
import org.infusedpvp.factionextras.feature.wild.WildFeature;

public class FactionsWildListener implements Listener {

    private final WildFeature feature;

    public FactionsWildListener(WildFeature feature) {
        this.feature = feature;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onCommandPreProcess(PlayerCommandPreprocessEvent event) {
        if (event.getMessage().equalsIgnoreCase("/f wild")) {
            event.setMessage("/wild");
        }
    }
}
