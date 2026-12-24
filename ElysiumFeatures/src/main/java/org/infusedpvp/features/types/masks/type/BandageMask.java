package org.infusedpvp.features.types.masks.type;

import java.util.Collections;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class BandageMask extends Mask {
    public BandageMask() {
        super("Bandage", ChatColor.GOLD);
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTY0ZTRiODc0Y2RmN2IyNWFhMmIyODdlMmE3MDYzZDA4MmU2NGY5ZmYxNTEwYzEyMjY5MDUzNDhlMDA1YzNlIn19fQ";
    }

    public void applyEquipEffect(Player player) {
        if (!player.hasMetadata("chewyMask"))
            player.setMetadata("chewyMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("chewyMask", FeaturesPlugin.getInstance());
    }

    public String getOrigin() {
        return "Friedrich Nietzsche";
    }

    public String getDescription() {
        return "\"That which does not kill us, makes us stronger.\"";
    }

    public List<String> getAbilities() {
        return Collections.singletonList("Immune to Bleed effects.");
    }
}


