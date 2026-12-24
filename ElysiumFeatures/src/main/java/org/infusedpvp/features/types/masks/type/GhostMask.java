package org.infusedpvp.features.types.masks.type;

import java.util.Collections;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class GhostMask extends Mask {
    public GhostMask() {
        super("Ghost", ChatColor.BLUE);
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjhkMjE4MzY0MDIxOGFiMzMwYWM1NmQyYWFiN2UyOWE5NzkwYTU0NWY2OTE2MTllMzg1NzhlYTRhNjlhZTBiNiJ9fX0=";
    }

    public void applyEquipEffect(Player player) {
        if (!player.hasMetadata("encryptedMask"))
            player.setMetadata("encryptedMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("encryptedMask", FeaturesPlugin.getInstance());
    }

    public String getOrigin() {
        return "Ralph Lauren";
    }

    public String getDescription() {
        return "\"A lot of hard work is hidden behind nice things.\"";
    }

    public List<String> getAbilities() {
        return Collections.singletonList("Immune to /invsee.");
    }
}


