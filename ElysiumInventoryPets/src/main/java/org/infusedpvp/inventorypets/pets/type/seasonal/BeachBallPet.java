package org.infusedpvp.inventorypets.pets.type.seasonal;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class BeachBallPet extends InventoryPet {
  public BeachBallPet() {
    super("Beach_Ball", "Beach Ball", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWE1YWIwNWVhMjU0YzMyZTNjNDhmM2ZkY2Y5ZmQ5ZDc3ZDNjYmEwNGU2YjVlYzJlNjhiM2NiZGNmYWMzZmQifX19");
    setPetTier(PetTier.SEASONAL);
    setType(PetType.BOTH);
    setDescription("Bounce away your foes and deal extra damage.");
  }
  
  public int getCooldown(int level) {
    return MathUtil.scaleBetween(level, 45, 60, 1, 100);
  }
  
  public String getCooldownString() {
    return "45 - 60 seconds";
  }
  
  public void applyActiveEffect(Player player, int level) {
    for (Entity entity : player.getNearbyEntities(5.0D, 5.0D, 5.0D)) {
      if (!(entity instanceof Player))
        continue; 
      Player other = (Player)entity;
      if (FactionUtil.isAlly(player, other))
        continue; 
      if (!LocUtil.canPvp(other, other.getLocation()))
        continue; 
      Vector unitVector = other.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
      other.setVelocity(unitVector.multiply(RandomUtil.getRandDouble(2.0D, 3.0D)));
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */