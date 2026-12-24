package org.infusedpvp.features.types.masks.type;

import com.rit.sucy.EnchantmentAPI;

import java.util.Arrays;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.features.types.masks.data.Mask;

public class ParrotMask extends Mask {
    public ParrotMask() {
        super("Parrot", ChatColor.GOLD);
    }

    public String getOrigin() {
        return "A bird";
    }

    public String getDescription() {
        return "\"The bird who dares to fall is the bird who learns to fly.\"";
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWRmNGIzNDAxYTRkMDZhZDY2YWM4YjVjNGQxODk2MThhZTYxN2Y5YzE0MzA3MWM4YWMzOWE1NjNjZjRlNDIwOCJ9fX0=";
    }

    public List<String> getAbilities() {
        return Arrays.asList("Permanent Speed III effect.", "Rocket Escape III effect.");
    }

    public void applyEquipEffect(Player player) {
        EnchantmentAPI.getEnchantment("Rocket Escape").applyEquipEffect(player, 3);
        if (!player.hasMetadata("no_freeze"))
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2));
    }

    public void applyUnequipEffect(Player player) {
        EnchantmentAPI.getEnchantment("Rocket Escape").applyUnequipEffect(player, 3);
        player.removePotionEffect(PotionEffectType.SPEED);
    }
}


