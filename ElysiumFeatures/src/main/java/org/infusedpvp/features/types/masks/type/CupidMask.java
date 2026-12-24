package org.infusedpvp.features.types.masks.type;

import com.rit.sucy.EnchantmentAPI;

import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.features.types.masks.data.Mask;

public class CupidMask extends Mask {
    public CupidMask() {
        super("Cupid", ChatColor.LIGHT_PURPLE);
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2E4MDdhMGVhNGM1MjNjODcwN2M0OWY5OTdkYWQxYmU1NDVkZWMyNjEwZTRmNGE5MTg4YWQwYmY1ZjIwMGQzMCJ9fX0=";
    }

    public void applyEquipEffect(Player player) {
        EnchantmentAPI.getEnchantment("Implants").applyEquipEffect(player, 3);
    }

    public void applyUnequipEffect(Player player) {
        EnchantmentAPI.getEnchantment("Implants").applyUnequipEffect(player, 3);
    }

    public String getOrigin() {
        return "Michael Scott";
    }

    public String getDescription() {
        return "\"Would I rather be feared or loved? Easy. Both. I want people to be afraid of how much they love me.\"";
    }

    public List<String> getAbilities() {
        return Arrays.asList("Implants enchantment ability.", "Gives reduced incoming damage depending on wearers XP level.");
    }

    public void applyDefenseEffect(Player player, LivingEntity attacker, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() - event.getDamage() * Math.ceil(getDamageReduction(player)) * 0.01D);
    }

    public double getDamageReduction(Player player) {
        int exp = player.getTotalExperience();
        if (exp >= 10000000)
            exp = 10000000;
        return exp / 1000000.0D;
    }
}


