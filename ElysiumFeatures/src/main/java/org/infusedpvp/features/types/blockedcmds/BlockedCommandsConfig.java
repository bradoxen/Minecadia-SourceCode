package org.infusedpvp.features.types.blockedcmds;

import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.features.FeaturesPlugin;

public class BlockedCommandsConfig extends Configuration {
    public BlockedCommandsConfig() {
        super("blocked-commands", FeaturesPlugin.getInstance());
    }
}


