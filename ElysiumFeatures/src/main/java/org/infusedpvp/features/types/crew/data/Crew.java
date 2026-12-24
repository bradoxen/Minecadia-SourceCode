package org.infusedpvp.features.types.crew.data;

import java.util.List;
import java.util.Map;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public abstract class Crew {
    public String friendlyName;

    public ChatColor color;

    public Material material;

    public void setFriendlyName(String friendlyName) {
        this.friendlyName = friendlyName;
    }

    public void setColor(ChatColor color) {
        this.color = color;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public String getFriendlyName() {
        return this.friendlyName;
    }

    public ChatColor getColor() {
        return this.color;
    }

    public Material getMaterial() {
        return this.material;
    }

    public Crew(String friendlyName, ChatColor color, Material material) {
        this.friendlyName = friendlyName;
        this.color = color;
        this.material = material;
    }

    public void applyEffects(Player crewHolder) {
        for (Map.Entry<PotionEffectType, Integer> entry : getPotionEffects().entrySet()) {
            PotionEffect activeEffect = crewHolder.getActivePotionEffects().stream().filter(type -> type.getType().equals(entry.getKey())).findFirst().orElse(null);
            PotionEffect newEffect = new PotionEffect(entry.getKey(), 600, entry.getValue());
            if (activeEffect == null || activeEffect.getAmplifier() < newEffect.getAmplifier() || (activeEffect.getAmplifier() == newEffect.getAmplifier() && activeEffect.getDuration() < newEffect.getDuration()))
                crewHolder.addPotionEffect(newEffect, true);
        }
    }

    public void removeEffects(Player crewHolder) {
    }

    public void applyAttackEffects(Player crewHolder, EntityDamageByEntityEvent event) {
    }

    public abstract Map<PotionEffectType, Integer> getPotionEffects();

    public abstract List<String> getBuffLore();
}


