package org.infusedpvp.features.types.staritems.data.impl.helmet;

import java.util.Arrays;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class SantasBeardStarItem extends StarItem {
    public SantasBeardStarItem() {
        super("Santas_Beard");
        setViewable(true);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("50% Chance to negate Pet Collars.", "Block enemy healing enchantments.");
    }

    public String getLore() {
        return "Jolly fuzz that tickles opponents and spreads holiday cheer!";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.STEP).durability(7);
    }

    public MaterialList getApplyable() {
        return MaterialList.HELMET;
    }

    public String getDisplayName() {
        return "&c&lSanta's &f&lBeard";
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("santasbeardStarItem", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("santasbeardStarItem", FeaturesPlugin.getInstance());
    }
}


 