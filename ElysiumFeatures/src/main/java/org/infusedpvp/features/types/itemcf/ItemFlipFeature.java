package org.infusedpvp.features.types.itemcf;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Pair;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.itemcf.data.ItemFlipWager;
import org.infusedpvp.features.types.itemcf.task.ItemFlipRequestTask;
import org.infusedpvp.features.types.itemcf.task.ItemFlipTask;

public class ItemFlipFeature extends Feature {
    private ConcurrentMap<UUID, Pair<Integer, Integer>> icfRig;

    public ConcurrentMap<UUID, Pair<Integer, Integer>> getIcfRig() {
        return this.icfRig;
    }

    public ItemFlipFeature() {
        super("ItemFlip", "&a&lItem Flip &8➼ &7");
    }

    public void onEnable() {
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new ItemFlipCommand(this));
        registerListener(new ItemFlipListener());
        this.icfRig = new ConcurrentHashMap<>();
        RunnableBuilder.bind(new ItemFlipTask()).runSyncTimer(100L, 20L);
        RunnableBuilder.bind(new ItemFlipRequestTask()).runAsyncTimer(1200L, 20L);
    }

    public void onDisable() {
        for (ItemFlipWager wager : ItemFlipWager.wagers) {
            if (wager.isClosed()) ;
        }
    }

    public boolean isRigged(UUID uuid) {
        return this.icfRig.containsKey(uuid);
    }

    public int getRiggedChance(UUID uuid) {
        return this.icfRig.get(uuid).getKey();
    }

    public int getRiggedTime(UUID uuid) {
        return this.icfRig.get(uuid).getKey();
    }
}


