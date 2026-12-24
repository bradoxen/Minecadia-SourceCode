package org.infusedpvp.features.types.xpshop;

import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.xpshop.data.XPShopCategory;
import org.infusedpvp.lootmanager.LootManagerPlugin;

public class XPShopFeature extends Feature {
    private final XPShopManager manager;

    public XPShopManager getManager() {
        return this.manager;
    }

    public XPShopFeature() {
        super("XpShop", "&5&lXP Shop &8➼ &7");
        this.manager = new XPShopManager(this);
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new XPShopCommand(this));
        for (XPShopCategory category : XPShopCategory.values())
            LootManagerPlugin.getInstance().getLootTableManager().addTable(category.name(), category.getDisplayItem());
    }
}


 