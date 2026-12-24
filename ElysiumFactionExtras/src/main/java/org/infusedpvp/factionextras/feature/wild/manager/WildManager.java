package org.infusedpvp.factionextras.feature.wild.manager;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.cooldown.Cooldown;
import org.infusedpvp.factionextras.feature.wild.WildFeature;
import org.infusedpvp.factionextras.feature.wild.struct.FindLocationTask;
import org.infusedpvp.factionextras.feature.wild.struct.WorldData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class WildManager {

    private Map<UUID, Cooldown> cooldowns;
    private int maxIterations;
    private int warmup;
    private Map<String, WorldData> worldDataMap;
    private Map<UUID, FindLocationTask> currentTasks;
    private WildFeature feature;

    public WildManager(WildFeature feature) {
        this.feature = feature;
    }

    public void disable() {
        for (FindLocationTask findLocationTask : this.currentTasks.values())
            findLocationTask.cancel();
        this.currentTasks.clear();
        this.worldDataMap.clear();
    }

    public void enable() {
        this.currentTasks = new HashMap<>();
        this.worldDataMap = new HashMap<>();
        this.cooldowns = new HashMap<>();
        this.maxIterations = 5;
        this.warmup = 5;
    }

    public void startSearcher(Player player, World world) {
        Cooldown cooldown = this.cooldowns.get(player.getUniqueId());
        if (cooldown != null && !cooldown.isOver()) {
            player.sendMessage(feature.prefix("&cYou are on a cooldown for {0}.", cooldown.getFormattedTime()));
            return;
        }
        if (this.currentTasks.containsKey(player.getUniqueId())) {
            player.sendMessage(feature.prefix("&cYou are already currently looking for a wild spot."));
            return;
        }
        FindLocationTask findLocationTask = new FindLocationTask(feature, new WorldData(world, 5000, -5000, 1), this.maxIterations, player, this.warmup);
        this.currentTasks.put(player.getUniqueId(), findLocationTask);
    }

    public void finish(UUID uuid) {
        this.currentTasks.remove(uuid);
        this.cooldowns.put(uuid, new Cooldown(120));
    }

}
