package org.infusedpvp.inventorypets.pets.type.rare;

import java.util.Arrays;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class DemonSlayerPet extends InventoryPet implements Listener {
  public DemonSlayerPet() {
    super("Demon_Slayer", "Demon Slayer", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2RmNzRlMzIzZWQ0MTQzNjk2NWY1YzU3ZGRmMjgxNWQ1MzMyZmU5OTllNjhmYmI5ZDZjZjVjOGJkNDEzOWYifX19");
    setDescription("Deal an extra 50% more to hostile mobs (including bosses) for a limited time.");
    setPetTier(PetTier.RARE);
    setType(PetType.ACTIVE);
  }
  
  public int getCooldown(int level) {
    return MathUtil.scaleBetween(level, 180, 240, 1, 100);
  }
  
  public String getCooldownString() {
    return "3 - 4 minutes";
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 15 &7- &f50% more damage &7(15 seconds)", "&f14 ➟ 30 &7- &f50% more damage &7(20 seconds)", "&f41 ➟ 70 &7- &f50% more damage &7(30 seconds)", "&f71 ➟ 100 &7- &f50% more damage &7(60 seconds)");
  }
  
  public void applyActiveEffect(Player player, int level) {
    int time = 15;
    if (level > 70) {
      time = 60;
    } else if (level > 30) {
      time = 30;
    } else if (level > 14) {
      time = 20;
    } 
    player.setMetadata("demon_slayer", new FixedMetadataValue(PetsPlugin.getInstance(), true));
    RunnableBuilder.bind(() -> player.removeMetadata("demon_slayer", PetsPlugin.getInstance())).runSyncLater(time * 20L);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
    if (!(event.getDamager() instanceof Player))
      return; 
    if (event.getEntity() instanceof Player)
      return; 
    Player player = (Player)event.getDamager();
    if (!player.hasMetadata("demon_slayer"))
      return; 
    event.setDamage(event.getDamage() * 1.5D);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */