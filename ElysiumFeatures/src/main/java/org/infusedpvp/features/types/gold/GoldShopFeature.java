package org.infusedpvp.features.types.gold;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.gold.command.GoldCommand;
import org.infusedpvp.features.types.gold.listener.GoldVoucherListener;
import org.infusedpvp.features.types.gold.struct.GoldFile;
import org.infusedpvp.features.types.gold.struct.GoldManager;
import org.infusedpvp.features.types.gold.struct.GoldShopCategory;
import org.infusedpvp.features.types.gold.task.LimitedTimeTask;
import org.infusedpvp.lootmanager.LootManagerPlugin;

public class GoldShopFeature extends Feature {
    private GoldManager manager;

    private GoldFile goldFile;

    public GoldManager getManager() {
        return this.manager;
    }

    public GoldFile getGoldFile() {
        return this.goldFile;
    }

    public GoldShopFeature() {
        super("GoldShop", "&e&lGold &8➼ &7");
    }

    public void onEnable() {
        this.manager = new GoldManager(this);
        for (GoldShopCategory category : GoldShopCategory.values())
            LootManagerPlugin.getInstance().getLootTableManager().addTable(category.getName(), category.getDisplayItem());
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new GoldCommand(this));
        new LimitedTimeTask(this).runTaskTimerAsynchronously(FeaturesPlugin.getInstance(), 0L, 20L);
        Bukkit.getPluginManager().registerEvents(new GoldVoucherListener(this), FeaturesPlugin.getInstance());
        this.goldFile = new GoldFile();
    }

    public void onDisable() {
        this.goldFile.save();
    }
}


