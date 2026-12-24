package org.infusedpvp.features.types.moneyshop;

import org.bukkit.Material;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.moneyshop.commands.ShopCommand;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.struct.SubLootTable;

public class MoneyShopFeature extends Feature {
    private SubLootTable rewards;

    public SubLootTable getRewards() {
        return this.rewards;
    }

    public MoneyShopFeature() {
        super("opshop", "&a&lMoney Shop &8➼ &7");
    }

    public void onEnable() {
        LootManagerPlugin.getInstance().getLootTableManager().addTable("Money_Shop", Material.DIAMOND);
        this.rewards = LootManagerPlugin.getInstance().getLootTableManager().findLootTable("Money_Shop").getActiveTable();
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new ShopCommand());
    }
}


