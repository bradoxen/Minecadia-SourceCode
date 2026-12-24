package org.infusedpvp.features.types.xpshop.data;

import java.util.Arrays;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.struct.Reward;

public enum XPShopCategory {
    XPSHOP_PARTNER_ITEMS("&d&lPartner Items", Material.ENDER_PEARL, 1, Arrays.asList("", "&fLuck wins the battle, tactics win the", "&fwar. That's why you need your tactic", "&fitems.", "")),
    XPSHOP_PET_EGGS("&b&lPet Eggs", Material.MONSTER_EGG, 3, Arrays.asList("", "&fTo watch your baby grow is to live", "&fonce more. You can have infinite lives.", "")),
    XPSHOP_KEYS("&a&lKeys", Material.TRIPWIRE_HOOK, 5, Arrays.asList("", "&fIn order to enter a house, you must", "&fuse a key. Or maybe a thumb print. You", "&fnever know.", "")),
    XPSHOP_MISCELLANEOUS("&6&lMiscellaneous", Material.NETHER_STAR, 7, Arrays.asList("", "&fAnything is to anything as is", "&fsomething is to something.", ""));

    XPShopCategory(String displayName, Material displayItem, int slot, List<String> lore) {
        this.displayName = displayName;
        this.displayItem = displayItem;
        this.slot = slot;
        this.lore = lore;
    }

    private final String displayName;

    private final Material displayItem;

    private final int slot;

    private final List<String> lore;

    public String getDisplayName() {
        return this.displayName;
    }

    public Material getDisplayItem() {
        return this.displayItem;
    }

    public int getSlot() {
        return this.slot;
    }

    public List<String> getLore() {
        return this.lore;
    }

    public static XPShopCategory getByName(String name) {
        return Arrays.stream(values()).filter(category -> category.name().equals(name)).findFirst().orElse(null);
    }

    public static List<Reward> getItems(XPShopCategory category) {
        return LootManagerPlugin.getInstance().getLootTableManager().findLootTable(category.name()).getActiveTable().getRewards();
    }

    public ItemStack assembleDisplayStack() {
        return new ItemBuilder(this.displayItem).name(this.displayName).lore(this.lore);
    }
}


 