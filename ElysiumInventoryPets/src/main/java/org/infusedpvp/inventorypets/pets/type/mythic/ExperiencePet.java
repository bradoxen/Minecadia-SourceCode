package org.infusedpvp.inventorypets.pets.type.mythic;

import java.util.Arrays;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class ExperiencePet extends InventoryPet implements Listener {
  public ExperiencePet() {
    super("Experience", "Experience", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzA1NGMyOWM3ODA5MDQ3MWMxZWEwNThiZDY0MTg5NzM5MWM5ZTQ2OTRhYTlkMTQwYWZiYmE4ZDBjYzQzNjM3In19fQ");
    setDescription("Gain an EXP multiplier for a limited time.");
    setPetTier(PetTier.MYTHIC);
    setType(PetType.ACTIVE);
  }
  
  public int getCooldown(int level) {
    return MathUtil.scaleBetween(level, 60, 120, 1, 100);
  }
  
  public String getCooldownString() {
    return "1 - 2 minutes";
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 25 &7- &f1.5x XP multiplier &7(15 seconds)", "&f26 ➟ 50 &7- &f2.0x XP multiplier &7(20 seconds)", "&f51 ➟ 75 &7- &f2.0x XP multiplier &7(35 seconds)", "&f76 ➟ 100 &7- &f3.0x XP multiplier &7(45 seconds)");
  }
  
  public void applyActiveEffect(Player player, int level) {
    int time = 15;
    double multiplier = 1.5D;
    if (level > 75) {
      time = 45;
      multiplier = 3.0D;
    } else if (level > 50) {
      time = 30;
      multiplier = 2.0D;
    } else if (level > 25) {
      time = 20;
      multiplier = 2.0D;
    } 
    player.setMetadata("experienced", new FixedMetadataValue(PetsPlugin.getInstance(), multiplier));
    RunnableBuilder.bind(() -> player.removeMetadata("experienced", PetsPlugin.getInstance())).runSyncLater(time * 20L);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onExpChange(PlayerExpChangeEvent event) {
    Player player = event.getPlayer();
    if (!player.hasMetadata("experienced"))
      return; 
    double multiplier = player.getMetadata("experienced").get(0).asDouble();
    event.setAmount((int)(event.getAmount() * multiplier));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */