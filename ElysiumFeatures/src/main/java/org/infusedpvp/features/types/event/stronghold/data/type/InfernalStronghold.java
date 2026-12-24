package org.infusedpvp.features.types.event.stronghold.data.type;

import com.massivecraft.factions.Faction;

import java.util.Arrays;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.features.types.event.stronghold.data.Stronghold;

public class InfernalStronghold extends Stronghold {
    public InfernalStronghold() {
        super("Infernal", ChatColor.RED, new ItemStack(Material.FIREBALL));
        setDescription("Forged from the fires of eternal hell, a lost tomb was found. Many scattered artifacts and remnants are still present in this fiery tomb.");
        setBuffs(Arrays.asList("Deal an extra 10% damage to all enemies.", "100% Holy White Scroll Negation.", "20% Pet Collar Negation.", "Permanent Speed IV."));
        setSlot(12);
    }

    public void applyPassiveEffects(Faction faction) {
        for (Player player : faction.getOnlinePlayers()) {
            PotionEffect activeEffect = player.getActivePotionEffects().stream().filter(type -> (type.getType() == PotionEffectType.SPEED)).findFirst().orElse(null);
            PotionEffect newEffect = new PotionEffect(PotionEffectType.SPEED, 300, 3);
            if (activeEffect == null || activeEffect.getAmplifier() < newEffect.getAmplifier() || (activeEffect.getAmplifier() == newEffect.getAmplifier() && activeEffect.getDuration() < newEffect.getDuration()))
                player.addPotionEffect(newEffect, true);
        }
    }
}


