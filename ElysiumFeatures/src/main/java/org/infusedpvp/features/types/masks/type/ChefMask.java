package org.infusedpvp.features.types.masks.type;

import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class ChefMask extends Mask {
    public ChefMask() {
        super("Chef", ChatColor.GREEN);
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDA5MTgwMzE5MWY1YTk0OWE2ZWMwZTRiZDJhNTY1OTlkMmViM2E2YjJmYzUxZjc3YjgyYTlhMzRkNWZkNDcwOCJ9fX0=";
    }

    public void applyEquipEffect(Player player) {
        if (!player.hasMetadata("chefMask"))
            player.setMetadata("chefMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("chefMask", FeaturesPlugin.getInstance());
    }

    public String getOrigin() {
        return "Steve Jobs";
    }

    public String getDescription() {
        return "\"Stay hungry. Stay foolish. Never let go of your appetite to go after new ideas, new experiences, and new adventures.\"";
    }

    public List<String> getAbilities() {
        return Arrays.asList("Immune to Thanksgiving Pet.", "Deal 10% more damage while utilizing the Chef enchantment.");
    }
}


