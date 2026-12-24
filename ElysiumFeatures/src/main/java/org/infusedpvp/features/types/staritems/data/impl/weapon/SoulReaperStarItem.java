package org.infusedpvp.features.types.staritems.data.impl.weapon;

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

public class SoulReaperStarItem extends StarItem {
    public SoulReaperStarItem() {
        super("Soul_Reaper");
        setViewable(true);
        this.attatched = "Stone";
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Hit through your opponents' Spectral ability.", "100% Chance to block an enemy's Phoenix.");
    }

    public String getLore() {
        return "Become a reaper and utilize limitless souls to devour your opponents.";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.STONE_HOE);
    }

    public MaterialList getApplyable() {
        return MaterialList.WEAPONS;
    }

    public String getDisplayName() {
        return "&8&lSoul Reaper";
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("soulReaper", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("soulReaper", FeaturesPlugin.getInstance());
    }
}


