package org.infusedpvp.features.types.staritems.data.impl.chestplate;

import java.util.Arrays;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class BandageStarItem extends StarItem {
    public BandageStarItem() {
        super("Bandage");
        setViewable(false);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Enjoy a 5% damage reduction.", "Gain +1 HP every time you bleed.");
    }

    public String getLore() {
        return "Got a boo-boo? Use this bandage to take care of all your troubles.";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemStack(Material.DETECTOR_RAIL);
    }

    public MaterialList getApplyable() {
        return MaterialList.CHESTPLATE;
    }

    public String getDisplayName() {
        return "&c&lBandage";
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("bleed_healing", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("bleed_healing", FeaturesPlugin.getInstance());
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 0.95D);
    }
}


