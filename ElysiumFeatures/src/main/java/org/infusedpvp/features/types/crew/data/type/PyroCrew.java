package org.infusedpvp.features.types.crew.data.type;

import com.google.common.collect.ImmutableMap;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.features.types.crew.data.Crew;

public class PyroCrew extends Crew {
    public PyroCrew() {
        super("Pulsar", ChatColor.RED, Material.GOLD_BLOCK);
    }

    public Map<PotionEffectType, Integer> getPotionEffects() {
        return ImmutableMap.of(PotionEffectType.FIRE_RESISTANCE, 0, PotionEffectType.SATURATION, 1);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Permanent Fire Resistance I", "Permanent Saturation II", "Deal +5% Axe Damage");
    }

    public void applyEffects(Player crewHolder) {
        super.applyEffects(crewHolder);
    }

    public void applyAttackEffects(Player crewHolder, EntityDamageByEntityEvent event) {
        ItemStack itemStack = crewHolder.getItemInHand();
        if (itemStack != null && itemStack.getType().name().contains("_AXE"))
            event.setDamage(event.getDamage() * 1.05D);
    }
}


