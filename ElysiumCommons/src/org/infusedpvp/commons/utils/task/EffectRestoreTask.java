package org.infusedpvp.commons.utils.task;

import java.beans.ConstructorProperties;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

@Getter
public class EffectRestoreTask implements Runnable {
    private final Player player;
    private final PotionEffect before;

    public void run() {
        if (this.player.isOnline()) {
            if (this.player.hasPotionEffect(this.before.getType())) {
                PotionEffect effect = (PotionEffect)this.player.getActivePotionEffects().stream().filter((potionEffect) -> {
                    return potionEffect.getType() == this.before.getType();
                }).findFirst().orElse(null);
                if (effect == null) {
                    return;
                }

                if (effect.getAmplifier() == this.before.getAmplifier()) {
                    if (this.before.getDuration() > effect.getDuration()) {
                        this.player.addPotionEffect(this.before, true);
                    }
                } else {
                    this.player.addPotionEffect(this.before, true);
                }
            } else {
                this.player.addPotionEffect(this.before);
            }

        }
    }

    @ConstructorProperties({"player", "before"})
    public EffectRestoreTask(Player player, PotionEffect before) {
        this.player = player;
        this.before = before;
    }
}
