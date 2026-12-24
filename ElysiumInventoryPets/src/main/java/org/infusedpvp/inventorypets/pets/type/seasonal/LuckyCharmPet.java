package org.infusedpvp.inventorypets.pets.type.seasonal;

import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;

public class LuckyCharmPet extends InventoryPet {
  public LuckyCharmPet() {
    super("Lucky_Charm", "Lucky Charm", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZmI1MjljOGRlZmU4YWEzODNjYzhmMmExNGE1YjQ3NjE5NDExZjZjODU0NTMyMWIwNjA3MDk2NDFjYjE3NzAifX19");
    setDescription("Gain an increased chance of offensive enchantments from activating for a limited time");
    setPetTier(PetTier.SEASONAL);
    setType(PetType.ACTIVE);
  }
  
  public int getCooldown(int level) {
    if (level > 70)
      return 120; 
    if (level > 30)
      return 100; 
    if (level > 10)
      return 80; 
    return 60;
  }
  
  public String getCooldownString() {
    return "1 - 2 minutes";
  }
  
  public void applyActiveEffect(Player player, int level) {
    int time = 4;
    if (level > 70) {
      time = 8;
    } else if (level > 30) {
      time = 7;
    } else if (level > 10) {
      time = 5;
    } 
    player.setMetadata("luckyCharmExtraProcs", new FixedMetadataValue(PetsPlugin.getInstance(), time));
    RunnableBuilder.bind(() -> player.removeMetadata("luckyCharmExtraProcs", PetsPlugin.getInstance())).runSyncLater(player.getMetadata("luckyCharmExtraProcs").get(0).asInt() * 20L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */