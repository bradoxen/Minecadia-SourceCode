package org.infusedpvp.factionextras.feature.roster.data;

import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.factionextras.FactionExtras;


public class RosterConfig extends Configuration {

    public RosterConfig() {
        super("roster-config", FactionExtras.getInstance());
    }
}
