package org.infusedpvp.features.types.masks.type;

import java.util.Collections;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class SantaMask extends Mask {
    public SantaMask() {
        super("Santa", ChatColor.RED);
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTRlNDI0YjE2NzZmZWVjM2EzZjhlYmFkZTllN2Q2YTZmNzFmNzc1NmE4NjlmMzZmN2RmMGZjMTgyZDQzNmUifX19";
    }

    public String getOrigin() {
        return "Santa Claus";
    }

    public String getDescription() {
        return "\"Better get your milk and cookies out! Ho ho ho!\"";
    }

    public List<String> getAbilities() {
        return Collections.singletonList("+2 Max Hearts");
    }

    public void applyEquipEffect(Player player) {
        boolean leviathan = player.hasMetadata("levi");
        boolean vandalCrew = (player.hasMetadata("vandalCrew") || player.hasMetadata("hybridShard"));
        boolean colossal = player.hasMetadata("colossal");
        boolean lovers = player.hasMetadata("loversBalloon");
        double bonusHealth = 0.0D;
        if (leviathan)
            bonusHealth += 8.0D;
        if (vandalCrew)
            bonusHealth += 4.0D;
        if (colossal)
            bonusHealth += 4.0D;
        if (lovers)
            bonusHealth += 4.0D;
        player.setMaxHealth(24.0D + bonusHealth);
        player.setMetadata("santaMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.setMaxHealth(20.0D);
        player.removeMetadata("santaMask", FeaturesPlugin.getInstance());
    }
}


