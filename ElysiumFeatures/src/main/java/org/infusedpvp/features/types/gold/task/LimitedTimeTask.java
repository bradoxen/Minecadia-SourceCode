package org.infusedpvp.features.types.gold.task;

import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.features.types.gold.GoldShopFeature;
import org.infusedpvp.features.types.gold.struct.LimitedTimeDeal;

public class LimitedTimeTask extends BukkitRunnable {
    private final GoldShopFeature feature;

    public LimitedTimeTask(GoldShopFeature feature) {
        this.feature = feature;
    }

    public void run() {
        LimitedTimeDeal deal = this.feature.getManager().getDeal();
        if (deal == null || deal.isExpired())
            this.feature.getManager().setDeal(new LimitedTimeDeal(3L));
    }
}


 