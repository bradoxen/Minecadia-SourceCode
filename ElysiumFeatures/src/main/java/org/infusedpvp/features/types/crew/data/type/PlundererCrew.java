package org.infusedpvp.features.types.crew.data.type;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.features.types.crew.data.Crew;

public class PlundererCrew extends Crew {
    public PlundererCrew() {
        super("Atlas", ChatColor.AQUA, Material.SOUL_SAND);
    }

    public Map<PotionEffectType, Integer> getPotionEffects() {
        return Collections.singletonMap(PotionEffectType.SPEED, 2);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Permanent Speed III", "Deal +5% Sword Damage");
    }

    public void applyEffects(Player crewHolder) {
        super.applyEffects(crewHolder);
    }

    public void applyAttackEffects(Player crewHolder, EntityDamageByEntityEvent event) {
        ItemStack itemStack = crewHolder.getItemInHand();
        if (itemStack != null && itemStack.getType().name().contains("_SWORD"))
            event.setDamage(event.getDamage() * 1.05D);
    }
}


 