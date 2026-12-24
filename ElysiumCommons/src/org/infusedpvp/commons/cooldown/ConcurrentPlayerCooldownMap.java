
package org.infusedpvp.commons.cooldown;

import com.google.common.collect.Maps;
import java.util.Map;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.TimeUtil;

public class ConcurrentPlayerCooldownMap {
    private final Map<String, Long> playerMap = Maps.newConcurrentMap();
    private final String defaultCooldownId;

    public ConcurrentPlayerCooldownMap(String defaultCooldownId) {
        this.defaultCooldownId = defaultCooldownId;
    }

    public void add(Player player, String cooldownId, long duration) {
        this.playerMap.put(player.getName() + cooldownId, System.currentTimeMillis() + duration);
    }

    public void add(Player player, long duration) {
        this.add(player, this.defaultCooldownId, duration);
    }

    public boolean isOnCooldown(Player player, String cooldownId) {
        return this.getRemainingMillis(player, cooldownId) > 1L;
    }

    public long getRemainingMillis(Player player, String cooldownId) {
        return !this.playerMap.containsKey(player.getName() + cooldownId) ? 0L : (Long)this.playerMap.get(player.getName() + cooldownId) - System.currentTimeMillis();
    }

    public int getRemainingSeconds(Player player, String cooldownId) {
        return (int)(this.getRemainingMillis(player, cooldownId) / 1000L);
    }

    public String getRemainingTimeFormatted(Player player, String cooldownId) {
        return TimeUtil.getTime(this.getRemainingSeconds(player, cooldownId));
    }
}
