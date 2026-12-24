package org.infusedpvp.features.types.staritems.data.impl.weapon;

import java.util.Arrays;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.armorsets.sets.DiamondHook;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class SoulOpenerStarItem extends StarItem {
    public SoulOpenerStarItem() {
        super("Soul_Opener");
        setViewable(true);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Immune to Soul Usage.", "+10% damage to players using &b&lDiamond Hooks&7.");
    }

    public String getLore() {
        return "Become a reaper and utilize limitless souls to devour your opponents.";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.REDSTONE);
    }

    public MaterialList getApplyable() {
        return MaterialList.WEAPONS;
    }

    public String getDisplayName() {
        return "&4&lSoul Opener";
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        if (DiamondHook.isHook(target.getEquipment().getItemInHand()))
            event.setDamage(event.getDamage() * 1.1D);
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("soulOpener", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("soulOpener", FeaturesPlugin.getInstance());
    }
}


