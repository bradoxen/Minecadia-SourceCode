package org.infusedpvp.features.types.gold.struct;

import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.features.FeaturesPlugin;

public class GoldFile extends Configuration {
    public GoldFile() {
        super("gold-purchase-history", FeaturesPlugin.getInstance());
    }
}


