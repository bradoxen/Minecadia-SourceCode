package org.infusedpvp.enchants.util;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class EntityUtil {
  public static void pushAwayEntity(LivingEntity player, Entity entity, double speed) {
    Vector unitVector = entity.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
    entity.setVelocity(unitVector.multiply(speed));
  }
  
  public static void pullEntity(LivingEntity player, Entity entity, double speed) {
    Vector unitVector = player.getLocation().toVector().subtract(entity.getLocation().toVector()).normalize();
    entity.setVelocity(unitVector.multiply(speed));
  }
  
  public static void damagePlayer(Player player, double damage) {
    player.damage(damage);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */