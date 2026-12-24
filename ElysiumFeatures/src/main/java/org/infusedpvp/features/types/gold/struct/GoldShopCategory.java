package org.infusedpvp.features.types.gold.struct;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.TimeUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.gold.GoldShopFeature;

public enum GoldShopCategory {
    RANKS("Ranks", "&5&lRanks", "Mythical upgrades that seem to enhance your very being.", Material.EMERALD, 13),
    CONSUMABLES("Consumables", "&e&lConsumables", "Rare materials used to forge the finest sets in the realm!", Material.EMPTY_MAP, 19),
    GKITS("Gkits", "&a&lGKits", "Fabled sets of armor and weapons, previously thought to be lost to the ages.", Material.DIAMOND_CHESTPLATE, 21),
    MISCELLANEOUS("Miscellaneous", "&b&lMisc. Items", "Various items created to help you with your journey on the server.", Material.BEACON, 23),
    CRATE_KEYS("Keys", "&6&lCrate Keys", "Scattered keys used to open long lost crates at /spawn.", Material.TRIPWIRE_HOOK, 25),
    DAILY_DEALS("Deals", "&a&lDaily Deals", "This category features mystery items that are picked daily which provide a sale on them.", Material.DIAMOND, 31);

    GoldShopCategory(String name, String displayName, String lore, Material displayItem, int slot) {
        this.name = name;
        this.displayName = displayName;
        this.lore = lore;
        this.displayItem = displayItem;
        this.slot = slot;
    }

    private final String name;

    private final String displayName;

    private final String lore;

    private final Material displayItem;

    private final int slot;

    public String getName() {
        return this.name;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public String getLore() {
        return this.lore;
    }

    public Material getDisplayItem() {
        return this.displayItem;
    }

    public int getSlot() {
        return this.slot;
    }

    public ItemStack buildDisplayStack() {
        ItemBuilder builder = new ItemBuilder(this.displayItem);
        builder.name(this.displayName);
        builder.lore("");
        for (String s : StringUtil.formatLore(this.lore)) {
            ChatColor.stripColor(s);
            builder.lore("&7&o" + s);
        }
        builder.lore("");
        if (this.name.equalsIgnoreCase("Deals")) {
            builder.lore("&6&lEXPIRES IN: " + TimeUtil.formatSeconds(FeatureManager.getInstance().getByClass(GoldShopFeature.class).getManager().getDeal().calculateRemainingTime() / 1000L));
            builder.lore("");
        }
        builder.lore("&6&lCLICK TO OPEN");
        return builder;
    }
}


