package org.infusedpvp.features.types.masks.type;

import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.data.Mask;

public class FishermanMask extends Mask implements Listener {
    public FishermanMask() {
        super("Fisherman", ChatColor.YELLOW);
    }

    public String getOrigin() {
        return "Fishing Businessman";
    }

    public String getDescription() {
        return "\"Not a scam. It's called fishing, not phishing.\"";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDgwNGU0MmVjOWIwN2ZjZTFjZTAwNThiNzhkZjU3NjNmNmU0MTBkOWNlODJlZjFlYmI5NTk3YTE1MmI2ZDRjOCJ9fX0";
    }

    public List<String> getAbilities() {
        return Arrays.asList("Immune to being attacked by fishing rods.", "Enjoy a 5% damage reduction.", "25% Reduced Grappler Cooldown.");
    }

    public void applyEquipEffect(Player player) {
        player.setMetadata("fisherman", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player player) {
        player.removeMetadata("fisherman", FeaturesPlugin.getInstance());
    }

    public void applyDefenseEffect(Player player, LivingEntity attacker, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 0.95D);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (event.getCause() == EntityDamageEvent.DamageCause.PROJECTILE &&
                event.getDamager() instanceof org.bukkit.entity.FishHook) {
            if (!event.getEntity().hasMetadata("fisherman"))
                return;
            event.setCancelled(true);
        }
    }
}


