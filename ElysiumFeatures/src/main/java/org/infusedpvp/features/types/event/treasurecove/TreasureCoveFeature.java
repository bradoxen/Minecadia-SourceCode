package org.infusedpvp.features.types.event.treasurecove;

import org.bukkit.Material;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.treasurecove.command.TreasureCoveCommand;
import org.infusedpvp.features.types.event.treasurecove.listener.TreasureCoveListener;
import org.infusedpvp.features.types.event.treasurecove.task.TreasureCoveTask;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.struct.SubLootTable;

public class TreasureCoveFeature extends Feature {
    private SubLootTable rewards;

    private TreasureCoveManager treasureCoveManager;

    public SubLootTable getRewards() {
        return this.rewards;
    }

    public TreasureCoveManager getTreasureCoveManager() {
        return this.treasureCoveManager;
    }

    public TreasureCoveFeature() {
        super("TreasureCove", "&d&lTreasure Cove &8➼ &7");
    }

    public void onEnable() {
        LootManagerPlugin.getInstance().getLootTableManager().addTable("Treasure_Cove", Material.GOLD_INGOT);
        this.rewards = LootManagerPlugin.getInstance().getLootTableManager().findLootTable("Treasure_Cove").getActiveTable();
        this.treasureCoveManager = new TreasureCoveManager(this);
        new TreasureCoveTask(this.treasureCoveManager, this).runTaskTimer(FeaturesPlugin.getInstance(), 0L, 20L);
        registerListener(new TreasureCoveListener(this.treasureCoveManager, this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new TreasureCoveCommand(this.treasureCoveManager, this));
    }
}


