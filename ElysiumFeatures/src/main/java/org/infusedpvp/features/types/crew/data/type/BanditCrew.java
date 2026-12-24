package org.infusedpvp.features.types.crew.data.type;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.features.types.crew.data.Crew;

public class BanditCrew extends Crew {
    public BanditCrew() {
        super("Stellar", ChatColor.LIGHT_PURPLE, Material.LAPIS_BLOCK);
    }

    public Map<PotionEffectType, Integer> getPotionEffects() {
        return Collections.singletonMap(PotionEffectType.DAMAGE_RESISTANCE, 0);
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Permanent Resistance I", "Deal +5% Bow Damage");
    }

    public void applyEffects(Player crewHolder) {
        super.applyEffects(crewHolder);
    }

    public void applyAttackEffects(Player crewHolder, EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Projectile && ((Projectile) event.getDamager()).getShooter() instanceof Player && ((Projectile) event.getDamager()).getShooter() == crewHolder)
            event.setDamage(event.getDamage() * 1.05D);
    }
}


