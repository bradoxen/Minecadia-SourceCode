package org.infusedpvp.features.types.masks.type;

import java.util.Collections;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class CarverMask extends Mask {
    public CarverMask() {
        super("Carver", ChatColor.GOLD);
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTZjYzM3YjZjNWYxYWE1MWU5YzljOTYwMjNiNDJhM2NiOGI3MDg0N2MwNDE0OGUxMzViYjg4MTk3ZTBiMjRjYyJ9fX0=";
    }

    public void applyEquipEffect(Player player) {
        if (!player.hasMetadata("carverMask"))
            player.setMetadata("carverMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("carverMask", FeaturesPlugin.getInstance());
    }

    public String getOrigin() {
        return "Sleepy Hallow";
    }

    public String getDescription() {
        return "\"My body different, I can take your soul.\"";
    }

    public List<String> getAbilities() {
        return Collections.singletonList("Immune to Halloweenify.");
    }
}


