package org.infusedpvp.armorsets.abilities;

import lombok.Getter;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.abilities.loversability.LoversManager;

public class AbilityManager {

    @Getter
    private final LoversManager loversManager;

    public AbilityManager(ArmorSetPlugin plugin) {
        loversManager = new LoversManager(plugin);
    }
}
