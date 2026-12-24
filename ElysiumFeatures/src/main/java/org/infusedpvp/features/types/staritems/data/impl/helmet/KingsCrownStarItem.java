package org.infusedpvp.features.types.staritems.data.impl.helmet;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.Arrays;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class KingsCrownStarItem extends StarItem {
    public KingsCrownStarItem() {
        super("Kings_Crown");
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Permanent Strength III.", "-10% Incoming Damage from Heroic Weapons.");
    }

    public String getDisplayName() {
        return StringUtil.color("&6&lKing's &e&lCrown");
    }

    public String getLore() {
        return "Ever wanted to feel like royalty? Harness the power of Kings of Old and become the sovereign of the New.";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemStack(Material.GOLD_HELMET);
    }

    public MaterialList getApplyable() {
        return MaterialList.HELMET;
    }

    public void applyEquipEffect(Player user) {
        user.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, Integer.MAX_VALUE, 2), true);
    }

    public void applyUnequipEffect(Player user) {
        user.removePotionEffect(PotionEffectType.INCREASE_DAMAGE);
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
        if (!(attacker instanceof Player))
            return;

        if (((Player) attacker).getItemInHand() == null || ((Player) attacker).getItemInHand().getType() == Material.AIR)
            return;

        NBTItem nbtItem = new NBTItem(((Player) attacker).getItemInHand());

        if (nbtItem.hasKey("heroic") || nbtItem.hasKey("heroicHook"))
            event.setDamage(event.getDamage() * 0.9D);
    }
}


 