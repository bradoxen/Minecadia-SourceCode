package org.infusedpvp.features.types.event.koth.data;

import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.features.FeaturesPlugin;

public class KothFile extends Configuration {
    public KothFile() {
        super("capture_events", FeaturesPlugin.getInstance());
    }
}


