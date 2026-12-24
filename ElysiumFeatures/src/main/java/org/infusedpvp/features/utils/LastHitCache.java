package org.infusedpvp.features.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.FeaturesPlugin;

public class LastHitCache implements Listener {
    private final Map<UUID, LastHitInfo> lastHitCache;

    public LastHitCache(FeaturesPlugin plugin) {
        this.lastHitCache = new HashMap<>();
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player && event.getDamager() instanceof Player) {
            if (event.isCancelled())
                return;
            Player victim = (Player) event.getEntity();
            Player attacker = (Player) event.getDamager();
            UUID attackerUUID = attacker.getUniqueId();
            long currentTime = System.currentTimeMillis();
            this.lastHitCache.put(attackerUUID, new LastHitInfo(victim.getUniqueId(), currentTime));
        }
    }

    public UUID getLastHitPlayer(UUID attacker) {
        LastHitInfo lastHitInfo = this.lastHitCache.get(attacker);
        if (lastHitInfo != null) {
            long currentTime = System.currentTimeMillis();
            long timeDifference = currentTime - lastHitInfo.getTime();
            if (timeDifference <= 10000L)
                return lastHitInfo.getPlayerUUID();
            this.lastHitCache.remove(attacker);
        }
        return null;
    }

    public void setLastHitPlayer(UUID attackerUUID, UUID victimUUID) {
        long currentTime = System.currentTimeMillis();
        this.lastHitCache.put(attackerUUID, new LastHitInfo(victimUUID, currentTime));
    }

    public void clearLastHitPlayer(UUID attackerUUID) {
        this.lastHitCache.remove(attackerUUID);
    }

    private static class LastHitInfo {
        private final UUID playerUUID;

        private final long time;

        public LastHitInfo(UUID playerUUID, long time) {
            this.playerUUID = playerUUID;
            this.time = time;
        }

        public UUID getPlayerUUID() {
            return this.playerUUID;
        }

        public long getTime() {
            return this.time;
        }
    }
}


