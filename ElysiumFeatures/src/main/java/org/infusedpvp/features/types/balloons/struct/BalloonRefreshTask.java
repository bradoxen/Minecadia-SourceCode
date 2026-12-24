package org.infusedpvp.features.types.balloons.struct;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.features.types.balloons.data.Balloon;
import org.infusedpvp.features.types.staritems.data.impl.weapon.NeedleStarItem;

public class BalloonRefreshTask extends BukkitRunnable {
    private final BalloonManager balloonManager;

    public BalloonRefreshTask(BalloonManager balloonManager) {
        this.balloonManager = balloonManager;
    }

    public void run() {
        for (UUID uuid : this.balloonManager.getActiveBalloons().keySet()) {
            Player player = Bukkit.getPlayer(uuid);

            if (player == null) {
                Balloon balloon = this.balloonManager.getActiveBalloons().remove(uuid);
                balloon.killVisual(player);
            }

            if (player != null && this.balloonManager.getBalloonEquipped(player.getItemInHand()) == null) {
                this.balloonManager.fetch(player).killVisual(player);
                this.balloonManager.handleBalloonUnEquip(player, this.balloonManager.fetch(player));
            }

            if (player != null && NeedleStarItem.getDisabled().containsKey(player.getUniqueId())) {
                Balloon balloon = this.balloonManager.getActiveBalloons().remove(uuid);
                balloon.killVisual(player);
                this.balloonManager.handleBalloonUnEquip(player, balloon);
            }
        }
    }
}


