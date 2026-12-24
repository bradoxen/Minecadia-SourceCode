package org.infusedpvp.features.types.masks.type;

import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class VampireMask extends Mask {
    public VampireMask() {
        super("Vampire", ChatColor.DARK_RED);
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGQ0NDc1NmUwYjRlY2U4ZDc0NjI5NmEzZDVlMjk3ZTE0MTVmNGJhMTc2NDdmZmUyMjgzODUzODNkMTYxYTkifX19";
    }

    public void applyEquipEffect(Player player) {
        if (!player.hasMetadata("necromancerMask"))
            player.setMetadata("necromancerMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("necromancerMask", FeaturesPlugin.getInstance());
    }

    public String getOrigin() {
        return "Playboi Carti";
    }

    public String getDescription() {
        return "\"When them vamps outside, lil b****, you better be ready.\"";
    }

    public List<String> getAbilities() {
        return Arrays.asList("Immune to Lifesteal.", "Increased Lifesteal Proc Chance.");
    }
}


