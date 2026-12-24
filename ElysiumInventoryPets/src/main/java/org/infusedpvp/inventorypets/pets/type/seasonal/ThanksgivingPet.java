package org.infusedpvp.inventorypets.pets.type.seasonal;

import java.util.Arrays;
import java.util.List;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class ThanksgivingPet extends InventoryPet {
  public ThanksgivingPet() {
    super("Thanksgiving", "Thanksgiving", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODBmNjljMWQ2MTFkNjQ3MjI4NjZmNTk5MWRlM2JiZDdjNmY3ZjA1ODVjNWVjZjg4YmRiNWY2YWZiNGM3OGQifX19");
    setDescription("Starves your nearby enemies.");
    setPetTier(PetTier.SEASONAL);
    setType(PetType.ACTIVE);
  }
  
  public int getCooldown(int level) {
    return MathUtil.scaleBetween(level, 60, 120, 1, 100);
  }
  
  public String getCooldownString() {
    return "1 - 2 minutes";
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 10 &7- &f4 hunger bars", "&f11 ➟ 25 &7- &f6 hunger bars", "&f26 ➟ 50 &7- &f8 hunger bars", "&f51 ➟ 75 &7- &f9 hunger bars", "&f76 ➟ 100 &7- &f20 hunger bars");
  }
  
  public void applyActiveEffect(Player player, int level) {
    int starve = 8;
    if (level > 75) {
      starve = 20;
    } else if (level > 50) {
      starve = 18;
    } else if (level > 25) {
      starve = 16;
    } else if (level > 10) {
      starve = 12;
    }

    for (Entity entity : player.getNearbyEntities(5.0D, 5.0D, 5.0D)) {
      if (!(entity instanceof Player))
        continue;

      Player other = (Player)entity;

      if (FactionUtil.isAlly(player, other))
        continue;

      if (other.hasMetadata("chefMask"))
        continue;

      other.setFoodLevel(Math.max(other.getFoodLevel() - starve, 0));
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */