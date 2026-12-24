package org.infusedpvp.factionextras.feature.roster.data;

import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.factionextras.FactionExtras;

public class RosterSave extends Configuration {

    public RosterSave() {
        super("faction-rosters", FactionExtras.getInstance());
    }
}
