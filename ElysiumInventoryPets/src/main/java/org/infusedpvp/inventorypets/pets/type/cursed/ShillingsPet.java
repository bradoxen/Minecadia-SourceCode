package org.infusedpvp.inventorypets.pets.type.cursed;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;

public class ShillingsPet extends InventoryPet {
  public ShillingsPet() {
    super("Shillings", "Shillings", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjZiOTcyZTMyZDc2MWIxOTI2MjZlNWQ2ZDAxZWRjMDk0OTQwOTEwMTAzY2VhNWUyZTJkMWYyMzFhZGI3NTVkNSJ9fX0=");
    setType(PetType.PASSIVE);
    setPetTier(PetTier.CURSED);
    setDescription("This pet scours the ocean and shares the profits.");
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 25 &7- &f$1,000 - $3,000", "&f26 ➟ 50 &7- &f$5,000 - $8,000", "&f51 ➟ 75 &7- &f$8,000 - $12,000", "&f76 ➟ 99 &7- &f$10,000 - $12,000", "&f100 &7- &f$13,000 - $18,000");
  }
  
  public void applyPassiveEffect(Player player, int level) {
    if (ThreadLocalRandom.current().nextBoolean()) {
      int[] currentRolls = getInfo(level);
      int amountToGive = RandomUtil.getRandInt(currentRolls[0], currentRolls[1]);
      CommonsPlugin.getInstance().getEconomy().depositPlayer(player, amountToGive);
    } 
  }
  
  public int[] getInfo(int level) {
    if (level > 99)
      return new int[] { 13000, 18000 }; 
    if (level > 75)
      return new int[] { 10000, 12000 }; 
    if (level > 50)
      return new int[] { 8000, 12000 }; 
    if (level > 25)
      return new int[] { 5000, 8000 }; 
    return new int[] { 1000, 3000 };
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */