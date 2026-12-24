package org.infusedpvp.features.types.noties;

import java.beans.ConstructorProperties;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.infusedpvp.features.types.noties.data.NotificationMap;

public class NotificationListener implements Listener {
    private final NotificationFeature notificationFeature;

    @ConstructorProperties({"notificationFeature"})
    public NotificationListener(NotificationFeature notificationFeature) {
        this.notificationFeature = notificationFeature;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        this.notificationFeature.getMapFor(event.getPlayer()).load();
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onQuit(PlayerQuitEvent event) {
        NotificationMap notificationMap = this.notificationFeature.getNoties().remove(event.getPlayer().getUniqueId());
        if (notificationMap != null)
            notificationMap.save();
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onKick(PlayerKickEvent event) {
        NotificationMap notificationMap = this.notificationFeature.getNoties().remove(event.getPlayer().getUniqueId());
        if (notificationMap != null)
            notificationMap.save();
    }
}


