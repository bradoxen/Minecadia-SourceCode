package org.infusedpvp.features.types.staritems.task;

import java.awt.Color;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.particle.ParticleEffect;

public class NitroParticleTask extends BukkitRunnable {
    private final Player wearer;

    private double radius;

    private int time;

    private int angle;

    public NitroParticleTask(Player wearer) {
        this.wearer = wearer;
        this.radius = 2.0D;
        this.time = 10;
        this.angle = 30;
    }

    public void run() {
        if (this.time == 0) {
            cancel();
            return;
        }

        for (int i = 0; i <= 360; i += this.angle) {
            double x = this.wearer.getLocation().getX() + this.radius * Math.cos(i);
            double y = this.wearer.getLocation().getY() + 1.0D;
            double z = this.wearer.getLocation().getZ() + this.radius * Math.sin(i);

            ParticleEffect.REDSTONE.sendColor(this.wearer.getWorld().getPlayers(), new Location(this.wearer.getWorld(), x, y, z), Color.RED);
            ParticleEffect.REDSTONE.sendColor(this.wearer.getWorld().getPlayers(), new Location(this.wearer.getWorld(), x, y, z), Color.RED);
            ParticleEffect.REDSTONE.sendColor(this.wearer.getWorld().getPlayers(), new Location(this.wearer.getWorld(), x, y, z), Color.RED);
            ParticleEffect.REDSTONE.sendColor(this.wearer.getWorld().getPlayers(), new Location(this.wearer.getWorld(), x, y, z), Color.RED);
        }
        this.angle -= 2;
        this.radius += 0.75D;
        this.time--;
    }
}


