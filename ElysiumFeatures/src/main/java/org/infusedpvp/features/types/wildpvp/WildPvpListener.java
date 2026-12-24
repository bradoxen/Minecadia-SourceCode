package org.infusedpvp.features.types.wildpvp;

import java.beans.ConstructorProperties;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.enchants.util.LocUtil;
import org.infusedpvp.features.FeaturesPlugin;

public class WildPvpListener implements Listener {
    private final WildPvPFeature pvPFeature;

    @ConstructorProperties({"pvpSystem"})
    public WildPvpListener(WildPvPFeature pvPFeature) {
        this.pvPFeature = pvPFeature;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onDamage(EntityDamageByEntityEvent event) {
        Entity entity = event.getEntity();
        if (!entity.hasMetadata("wildDuel"))
            return;
        event.setCancelled(true);
        if (event.getDamager() instanceof Player)
            event.getDamager().sendMessage(this.pvPFeature.prefix("&cThis player is currently starting a match."));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;
        Player player = (Player) event.getEntity();
        if (this.pvPFeature.removeData(player))
            player.sendMessage(this.pvPFeature.prefix("You have been removed from the queue for taking damage."));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onMove(PlayerMoveEvent event) {
        if (event.getFrom().getBlockX() == event.getTo().getBlockX() && event.getFrom().getBlockZ() == event.getTo().getBlockZ())
            return;
        Player player = event.getPlayer();
        if (LocUtil.isWilderness(event.getTo()) && LocUtil.canPvp(player, event.getTo()))
            return;
        if (this.pvPFeature.removeData(player))
            player.sendMessage(this.pvPFeature.prefix("You have been removed from the queue for walking into a non-PvP region."));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        this.pvPFeature.removeData(event.getPlayer());
        if (event.getPlayer().hasMetadata("wildDuel"))
            event.getPlayer().removeMetadata("wildDuel", FeaturesPlugin.getInstance());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onKick(PlayerKickEvent event) {
        this.pvPFeature.removeData(event.getPlayer());
        if (event.getPlayer().hasMetadata("wildDuel"))
            event.getPlayer().removeMetadata("wildDuel", FeaturesPlugin.getInstance());
    }
}


