package org.infusedpvp.features.types.masks.type;

import java.util.Collections;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class ControlMask extends Mask {
    public ControlMask() {
        super("Control", ChatColor.BLUE);
    }

    public String getOrigin() {
        return "A missing submarine.";
    }

    public String getDescription() {
        return "\"A fabled submarine, lost in the murky depths, met a mysterious fate, imploding silently into the abyss, leaving behind haunting whispers of its enigmatic journey.\"";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzE1NmUzYzJlMjVhNzljZDk4YTBlMTM3MjQzYzVmZjVkMDE3OGNkYzAwZmM3M2QyZGIzNDc1NTdmOTFjY2NiNSJ9fX0=";
    }

    public void applyEquipEffect(Player player) {
        player.setMetadata("no_stronghold_effects", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("no_stronghold_effects", FeaturesPlugin.getInstance());
    }

    public List<String> getAbilities() {
        return Collections.singletonList("Immune to enemy Stronghold buffs.");
    }
}


