package org.infusedpvp.features.types.gold.struct;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.bukkit.Bukkit;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.lootmanager.utils.RewardUtils;

public class LimitedTimeDeal {
    private long timeTillExpires;

    private List<Reward> rewards;

    public void setTimeTillExpires(long timeTillExpires) {
        this.timeTillExpires = timeTillExpires;
    }

    public void setRewards(List<Reward> rewards) {
        this.rewards = rewards;
    }

    public long getTimeTillExpires() {
        return this.timeTillExpires;
    }

    public List<Reward> getRewards() {
        return this.rewards;
    }

    public LimitedTimeDeal(long duration) {
        this.rewards = new ArrayList<>(getRewardsForRandom());
        this.timeTillExpires = TimeUnit.HOURS.toMillis(duration) + System.currentTimeMillis();
        Bukkit.broadcastMessage("");
        Bukkit.broadcastMessage(StringUtil.color("&e&lGold &8➼ &7New deals have arrived inside of the /gold shop."));
        Bukkit.broadcastMessage("");
    }

    public int getCost(int index) {
        return (int) (this.rewards.get(index).getCost() * 0.8D);
    }

    public boolean isExpired() {
        return (this.timeTillExpires < System.currentTimeMillis());
    }

    public long calculateRemainingTime() {
        return this.timeTillExpires - System.currentTimeMillis();
    }

    public void expire() {
        this.rewards = null;
        this.timeTillExpires = 0L;
    }

    public List<Reward> getRewardsForRandom() {
        List<Reward> rewards = new ArrayList<>();
        List<Reward> table = LootManagerPlugin.getInstance().getLootTableManager().findLootTable("Deals").getActiveTable().getRewards();
        if (table.isEmpty()) {
            System.out.println("Not starting deals till rewards are added to the table.");
            return null;
        }
        for (int i = 0; i < 3; i++)
            rewards.add(RewardUtils.getRandomReward(table));
        return rewards;
    }
}


 