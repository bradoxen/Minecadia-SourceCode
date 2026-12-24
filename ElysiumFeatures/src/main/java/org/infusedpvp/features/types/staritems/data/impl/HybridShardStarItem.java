package org.infusedpvp.features.types.staritems.data.impl;

import java.util.Arrays;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class HybridShardStarItem extends StarItem {
    public HybridShardStarItem() {
        super("Hybrid_Shard");
        setViewable(false);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("&bPlunderer &fSector Effects", "&aVandal &fSector Effects", "&dBandit &fSector Effects", "&cPyro &fSector Effects");
    }

    public String getLore() {
        return "Evolve and become a mixture of all sectors, and harness their power!";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemStack(Material.PRISMARINE_SHARD);
    }

    public MaterialList getApplyable() {
        return MaterialList.ARMOR;
    }

    public String getDisplayName() {
        return "&3&lHybrid Shard";
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("hybridShard", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("hybridShard", FeaturesPlugin.getInstance());
    }
}


 