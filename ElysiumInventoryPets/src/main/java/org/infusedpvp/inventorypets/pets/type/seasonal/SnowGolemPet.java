package org.infusedpvp.inventorypets.pets.type.seasonal;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;

public class SnowGolemPet extends InventoryPet implements Listener {
  public SnowGolemPet() {
    super("Snow_Golem", "Snow Golem", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzIwMGExZDc2YTJiODMwMjUyZTAxN2MyMDJjZDUwYzlhM2NkNjIzYjQ5MTdlZDc4NjYxYTlhMzcyNjBhNDE5MSJ9fX0=");
    setPetTier(PetTier.SEASONAL);
    setType(PetType.ACTIVE);
    setDescription("Become immune to taking damage in exchange for the ability to attack for a short period of time.");
  }
  
  public int getCooldown(int level) {
    return 180;
  }
  
  public String getCooldownString() {
    return "3 minutes";
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 25 &7- &f2 second immunity", "&f26 ➟ 50 &7- &f3 - 4 second immunity", "&f51 ➟ 75 &7- &f3 - 5 second immunity", "&f76 ➟ 100 &7- &f4 - 5 second immunity");
  }
  
  public int getAbilityTime(int level) {
    if (level > 75)
      return RandomUtil.getRandInt(4, 5); 
    if (level > 50)
      return RandomUtil.getRandInt(3, 5); 
    if (level > 25)
      return RandomUtil.getRandInt(3, 4); 
    return 2;
  }
  
  public void applyActiveEffect(final Player player, int level) {
    int time = getAbilityTime(level);
    final int max = time * 10;
    final AtomicInteger counter = new AtomicInteger();
    player.setMetadata("snow_golem_pet", new FixedMetadataValue(PetsPlugin.getInstance(), true));
    new BukkitRunnable() {
        public void run() {
          if (max <= counter.get()) {
            player.removeMetadata("snow_golem_pet", PetsPlugin.getInstance());
            cancel();
            return;
          } 
          player.getWorld().playEffect(player.getLocation().clone().add(0.0D, 2.75D, 0.0D), Effect.STEP_SOUND, Material.SNOW_BLOCK.getId());
          counter.getAndIncrement();
        }
      }.runTaskTimerAsynchronously(PetsPlugin.getInstance(), 0L, 2L);
  }
  
  @EventHandler
  public void onDamageEvent(EntityDamageByEntityEvent event) {
    if (event.getEntity().hasMetadata("snow_golem_pet"))
      event.setDamage(0.0D); 
    if (event.getDamager().hasMetadata("snow_golem_pet"))
      event.setCancelled(true); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */