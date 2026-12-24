package org.infusedpvp.features.types.masks.type;

import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class KingslayerMask extends Mask {
    public KingslayerMask() {
        super("Kingslayer", ChatColor.DARK_RED);
    }

    public String getOrigin() {
        return "Mufasa";
    }

    public String getDescription() {
        return "\"While others look for what he can take, a true king gives back.\"";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGU2YjBhOTQyY2U4MWZmYjQwYzA5OGYwMjZkOGRmY2YzNjg2YWY5NzhjM2IzZWMxZjUyOTQwMGM0ODBhYjlkNSJ9fX0=";
    }

    public List<String> getAbilities() {
        return Arrays.asList("Block all surrounding armor set special abilities.", "Deal 2.5% more damage to all enemies.");
    }

    public void applyEquipEffect(Player player) {
        player.setMetadata("kingslayer", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("kingslayer", FeaturesPlugin.getInstance());
    }

    public void applyEffect(Player player, LivingEntity target, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 0.975D);
    }
}


