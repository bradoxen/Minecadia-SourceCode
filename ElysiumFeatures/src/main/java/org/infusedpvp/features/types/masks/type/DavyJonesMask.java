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

public class DavyJonesMask extends Mask {
    public DavyJonesMask() {
        super("Davy_Jones", ChatColor.DARK_PURPLE);
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTU2ZWM3MGYwNDQxYzdkMWYwM2ZjOTcwOWZkZjcwZTU1OGY3ZDJlYzE5MWQzNzMwYjhjMDYyMWJlZjg5OWVkZSJ9fX0=";
    }

    public void applyEquipEffect(Player player) {
        if (!player.hasMetadata("davyJonesMask"))
            player.setMetadata("davyJonesMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("davyJonesMask", FeaturesPlugin.getInstance());
    }

    public void applyDefenseEffect(Player player, LivingEntity attacker, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 0.95D);
    }

    public String getOrigin() {
        return "Davy Jones";
    }

    public String getDescription() {
        return "\"Are you prepared for what comes after death?\"";
    }

    public List<String> getAbilities() {
        return Arrays.asList("Enjoy a 5% damage reduction.", "33% chance to negate Holy White Scrolls.");
    }
}


 