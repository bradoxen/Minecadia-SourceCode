package org.infusedpvp.features.types.antidupe.data;

import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.features.FeaturesPlugin;

public class AntiDupeFile extends Configuration {
    public AntiDupeFile() {
        super("antidupe", FeaturesPlugin.getInstance());
    }
}


