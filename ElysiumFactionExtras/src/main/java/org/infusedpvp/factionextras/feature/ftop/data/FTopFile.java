package org.infusedpvp.factionextras.feature.ftop.data;

import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.factionextras.FactionExtras;

public class FTopFile extends Configuration {

    public FTopFile() {
        super("spawner-values", FactionExtras.getInstance());
    }
}
