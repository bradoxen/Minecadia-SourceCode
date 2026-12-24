package org.infusedpvp.features.types.antidupe;

import org.bukkit.entity.Arrow;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
public class AntiDupeListener implements Listener {

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        Projectile projectile = event.getEntity();

        if (projectile instanceof Arrow) {
            if (projectile.getShooter() instanceof org.bukkit.block.Dispenser) {
                event.setCancelled(true);
            }
        }
    }
}
