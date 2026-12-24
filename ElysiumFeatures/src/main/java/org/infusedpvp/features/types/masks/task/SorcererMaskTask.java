package org.infusedpvp.features.types.masks.task;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.types.masks.MasksFeature;

public class SorcererMaskTask implements Runnable {
    private final MasksFeature feature;

    public SorcererMaskTask(MasksFeature feature) {
        this.feature = feature;
    }

    public void run() {
        for (UUID uuid : this.feature.getMaskRegistry().getActiveMasks().keySet()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline() && ((
                    player.hasMetadata("sorcererMask") && player.hasPotionEffect(PotionEffectType.WITHER)) || (player.hasPotionEffect(PotionEffectType.POISON) && RandomUtil.getChance(3.0D)))) {
                double newHealth = Math.min(player.getHealth() + 2.0D, player.getMaxHealth());
                player.setHealth(newHealth);
            }
        }
    }
}


