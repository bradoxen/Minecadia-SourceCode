package org.infusedpvp.enchants.abilities;

import lombok.Getter;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.abilities.rotmanager.RotManager;

public class AbilityManager {

    @Getter
    private final RotManager rotManager;

    public AbilityManager(Enchants plugin) {
        rotManager = new RotManager(plugin);
    }
}