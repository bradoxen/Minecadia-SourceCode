package org.infusedpvp.features.types.masks.task;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.features.types.masks.MasksFeature;

public class MermaidMaskTask implements Runnable {
    private final MasksFeature feature;

    public MermaidMaskTask(MasksFeature feature) {
        this.feature = feature;
    }

    public void run() {
        for (UUID uuid : this.feature.getMaskRegistry().getActiveMasks().keySet()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline() &&
                    player.hasMetadata("mermaid_mask") && player.getLocation().getBlock().getType().name().contains("WATER")) {
                PotionEffect activeEffect = player.getActivePotionEffects().stream().filter(potionEffect -> (potionEffect.getType().getId() == PotionEffectType.REGENERATION.getId())).findFirst().orElse(null);
                if (activeEffect == null || activeEffect.getAmplifier() < 1 || (activeEffect.getAmplifier() == 1 && activeEffect.getDuration() < 160))
                    player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 160, 1), true);
            }
        }
    }
}


 