package org.infusedpvp.features.types.event.treasurecove.data;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Location;
import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.features.FeaturesPlugin;

public class TreasureCoveFile extends Configuration {
    public TreasureCoveFile() {
        super("treasurecove", FeaturesPlugin.getInstance());
    }

    public void addLocation(Location location) {
        if (this.config.getConfigurationSection("chests") == null)
            this.config.createSection("chests");
        List<String> serializedLocations = this.config.getStringList("chests.locations");
        if (serializedLocations == null)
            serializedLocations = new ArrayList<>();
        String serializedLocation = LocUtil.serializeLocation(location);
        serializedLocations.add(serializedLocation);
        this.config.set("chests.locations", serializedLocations);
        save();
    }
}


