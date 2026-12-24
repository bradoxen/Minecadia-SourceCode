package org.infusedpvp.features.types.staritems.task;

import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.StarItemManager;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class StarItemRefreshTask extends BukkitRunnable {
    private final StarItemManager starItemManager;

    private final StarItemFeature feature;

    public StarItemRefreshTask(StarItemManager starItemManager, StarItemFeature feature) {
        this.starItemManager = starItemManager;
        this.feature = feature;
    }

    public void run() {
        for (UUID uuid : this.starItemManager.getAppliedStarItemsByUUID().keySet()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null)
                continue;

            if (this.starItemManager.getStarItemEquippedToItemStack(player.getItemInHand()) == null) {
                List<StarItem> items = this.feature.getManager().getAppliedStarItemsByUUID().get(uuid);
                if (items == null || items.isEmpty())
                    continue;

                items.removeIf(starItem -> {
                    if (starItem.getApplyable() == MaterialList.WEAPONS) {
                        player.sendMessage(this.feature.prefix("You have unequipped a " + starItem.getDisplayName() + " &7star item!"));
                        return true;
                    }
                    return false;
                });

                this.feature.getManager().getAppliedStarItemsByUUID().computeIfPresent(uuid, (k, v) -> v.isEmpty() ? null : v);
            }
        }
    }
}


 