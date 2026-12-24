package org.infusedpvp.commons.utils.task;

import java.beans.ConstructorProperties;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.particle.massivecraft.ParticleEffect;

public class HelixTask implements Runnable {
   private final Player player;
   private float phi;
   private float angle;

   public void run() {
      if (!this.player.hasMetadata("vanish") && !this.player.hasMetadata("invis")) {
         this.angle += 0.2F;
         if (this.angle > 360.0F) {
            this.angle = 0.0F;
         }

         this.phi = (float)((double)this.phi + 0.39269908169872414D);
         Location location = this.player.getLocation().clone();

         for(double t = 0.0D; t <= 6.283185307179586D; t += 0.19634954084936207D) {
            double x = 0.3D * (6.283185307179586D - t) * 0.75D * Math.cos(t + (double)this.phi + 1.5707963267948966D);
            double y = 0.5D * t;
            double z = 0.3D * (6.283185307179586D - t) * 0.75D * Math.sin(t + (double)this.phi + 1.5707963267948966D);
            double yangle = Math.toRadians((double)this.angle);
            double yAxisCos = Math.cos(-yangle);
            double yAxisSin = Math.sin(-yangle);
            Vector vector = new Vector(x, y, z);
            this.rotateAroundAxisY(vector, yAxisCos, yAxisSin);
            ParticleEffect.SPELL_WITCH.display(0.0F, 0.0F, 0.0F, 0.0F, 2, location.toVector().add(vector).toLocation(location.getWorld()), 25.0D);
            vector = new Vector(-x, y, -z);
            this.rotateAroundAxisY(vector, yAxisCos, yAxisSin);
            ParticleEffect.SPELL_WITCH.display(0.0F, 0.0F, 0.0F, 0.0F, 2, location.toVector().add(vector).toLocation(location.getWorld()), 25.0D);
         }

      }
   }

   private Vector rotateAroundAxisY(Vector v, double cos, double sin) {
      double x = v.getX() * cos + v.getZ() * sin;
      double z = v.getX() * -sin + v.getZ() * cos;
      return v.setX(x).setZ(z);
   }

   @ConstructorProperties({"player"})
   public HelixTask(Player player) {
      this.player = player;
   }
}
