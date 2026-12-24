package org.infusedpvp.features.types.event.stronghold.data.type;

import java.util.Arrays;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.features.types.event.stronghold.data.Stronghold;

public class FrozenStronghold extends Stronghold {
    public FrozenStronghold() {
        super("Frozen", ChatColor.AQUA, new ItemStack(Material.ICE));
        setDescription("As an ancient frost awakens from its slumber, the echoes of a long-forgotten curse resurface, revealing untold mysteries and enchanting dangers from a frozen past.");
        setSlot(14);
        setBuffs(Arrays.asList("Enjoy a 10% damage reduction from all enemies.", "Immune to Divine Immolation.", "No Soul Gem usage.", "No Coin Flip Tax."));
    }
}


