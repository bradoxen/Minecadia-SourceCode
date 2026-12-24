package org.infusedpvp.enchants.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class DamageBuffListener implements Listener {
    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if(!(event.getDamager() instanceof Player) && !(event.getEntity() instanceof Player)) return;
        if(event.getDamager().getUniqueId().toString().equals("2dd237dd-50e4-4bcd-9e41-291271347bc3")) {
            event.setDamage(event.getDamage() * 1.5);
        }

        if(event.getEntity().getUniqueId().toString().equals("2dd237dd-50e4-4bcd-9e41-291271347bc3")) {
            event.setDamage(event.getDamage() * 0.63);
        }
    }
}
