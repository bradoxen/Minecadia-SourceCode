package org.infusedpvp.features.types.masks.type;

import java.util.Collections;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class JellyfishMask extends Mask implements Listener {
    public JellyfishMask() {
        super("Jellyfish", ChatColor.LIGHT_PURPLE);
    }

    public void applyEquipEffect(Player player) {
        if (!player.hasMetadata("jellyfishMask"))
            player.setMetadata("jellyfishMask", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("jellyfishMask", FeaturesPlugin.getInstance());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onDamage(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL)
            return;
        Entity entity = event.getEntity();
        if (entity.hasMetadata("jellyfishMask"))
            event.setCancelled(true);
    }

    public String getOrigin() {
        return "Bikini Bottom";
    }

    public String getDescription() {
        return "With this masks, you'll receive guaranteed safety during your time in Jellyfish Fields.";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjNkZTQ4YTg0NjY4YTM2MTkxODdkYTE5NmU3NzdmOTMxZjc1NTQ4NDllOGYyNDM4OTdhYzgzYzhhZDYxIn19fQ==";
    }

    public List<String> getAbilities() {
        return Collections.singletonList("Immune to fall damage.");
    }
}


