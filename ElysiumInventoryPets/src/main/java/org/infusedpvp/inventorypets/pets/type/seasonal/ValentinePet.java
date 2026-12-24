package org.infusedpvp.inventorypets.pets.type.seasonal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;

public class ValentinePet extends InventoryPet implements Listener {
  public static ConcurrentHashMap<String, List<Item>> items = new ConcurrentHashMap<>();
  
  public ValentinePet() {
    super("Valentine", "Valentine", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGI0MzJiN2M4NDY4Y2Y2ODkyODY4ZDg2M2QzOGRkOWU2YjRjYzA1NTU3NjhiOGUwNzEzN2Y4NzhmMzNlNWIifX19");
    setDescription("Gain regeneration on activation.");
    setPetTier(PetTier.SEASONAL);
    setType(PetType.ACTIVE);
  }
  
  public String getCooldownString() {
    return "60 - 90 seconds";
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 10 &7- &fRegeneration II &7(5 seconds)", "&f11 ➟ 30 &7- &fRegeneration III &7(5 seconds)", "&f31 ➟ 70 &7- &f&fRegeneration IV &7(5 seconds)", "&f71 ➟ 100 &7- &f&fRegeneration V &7(5 seconds)");
  }
  
  public int getCooldown(int level) {
    if (level > 70)
      return 90; 
    if (level > 30)
      return 80; 
    if (level > 10)
      return 70; 
    return 60;
  }
  
  public void applyActiveEffect(Player player, int level) {
    int[] effects = getInfo(level);
    EffectUtil.applyEffect(player, new PotionEffect(PotionEffectType.REGENERATION, effects[1], effects[0]));
    ParticleEffect.HEART.display(player.getLocation().clone().add(0.0D, 1.4D, 0.0D), 0.0F, 0.0F, 0.0F, 2.0F, 30);
    player.getWorld().playSound(player.getLocation(), Sound.EXPLODE, 3.0F, 1.4F);
  }
  
  private int[] getInfo(int level) {
    if (level > 70)
      return new int[] { 4, 100 }; 
    if (level > 30)
      return new int[] { 3, 100 }; 
    if (level > 10)
      return new int[] { 2, 100 }; 
    return new int[] { 1, 100 };
  }
  
  @EventHandler
  public void onItemPickup(InventoryPickupItemEvent event) {
    if (event.getItem().hasMetadata("no_pickup"))
      event.setCancelled(true); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */