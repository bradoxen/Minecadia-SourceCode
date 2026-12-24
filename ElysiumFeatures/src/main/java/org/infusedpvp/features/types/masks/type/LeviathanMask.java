package org.infusedpvp.features.types.masks.type;

import java.util.Collections;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class LeviathanMask extends Mask {
    public LeviathanMask() {
        super("Leviathan", ChatColor.DARK_AQUA);
    }

    public String getOrigin() {
        return "Davy Jones";
    }

    public String getDescription() {
        return "\"Release the Kraken!\"";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDIzOGYxYzM0OGQ4ZDNlOTJiYTk5YmM4NTUxNDVmOWZkODM3ZWVlN2E0NjA1OWYxYThjNjE1Mjk0Mjg5YzkzMiJ9fX0=";
    }

    public List<String> getAbilities() {
        return Collections.singletonList("Immune to enemy Kraken pet.");
    }

    public void applyEquipEffect(Player player) {
        player.setMetadata("immune_kraken", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("immune_kraken", FeaturesPlugin.getInstance());
    }
}


