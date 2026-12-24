package org.infusedpvp.inventorypets.pets.type.cursed;

import java.util.Arrays;
import java.util.List;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class HellHoundPet extends InventoryPet implements Listener {
  public HellHoundPet() {
    super("Hell_Hound", "Hell Hound", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjdjOGJlZjZiZWI3N2UyOWFmODYyN2VjZGMzOGQ4NmFhMmZlYTdjY2QxNjNkYzczYzAwZjlmMjU4ZjlhMTQ1NyJ9fX0=");
    setPetTier(PetTier.CURSED);
    setType(PetType.ACTIVE);
    setDescription("Gain 1.5x damage, Speed V, immune to all freezes, and negate Holy White Scrolls for a short period of time.");
  }
  
  public int getCooldown(int level) {
    return MathUtil.scaleBetween(level, 240, 180, 1, 100);
  }
  
  public String getCooldownString() {
    return "3 - 4 minutes";
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 24 &7- &f4 seconds", "&f25 ➟ 49 &7- &f6 seconds", "&f50 ➟ 74 &7- &f8 seconds", "&f75 ➟ 99 &7- &f9 - 10 seconds", "&f100 ➟ &7- &f12 seconds");
  }
  
  public void applyActiveEffect(Player player, int level) {
    player.playSound(player.getLocation(), Sound.GHAST_SCREAM2, 2.0F, 2.0F);
    player.setMetadata("freezeImmunity", new FixedMetadataValue(PetsPlugin.getInstance(), true));
    player.setMetadata("hahahayourabouttogetbansheed", new FixedMetadataValue(PetsPlugin.getInstance(), true));
    player.setMetadata("hellhoundPetDamage", new FixedMetadataValue(PetsPlugin.getInstance(), true));
    EffectUtil.applyEffect(player, new PotionEffect(PotionEffectType.SPEED, getTime(level) * 20, 4));
    RunnableBuilder.bind(() -> {
          player.removeMetadata("freezeImmunity", PetsPlugin.getInstance());
          player.removeMetadata("hahahayourabouttogetbansheed", PetsPlugin.getInstance());
          player.removeMetadata("hellhoundPetDamage", PetsPlugin.getInstance());
        }).runSyncLater(getTime(level) * 20L);
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onEntityDamageByEntityEvent(EntityDamageByEntityEvent event) {
    if (event.getDamager().hasMetadata("hellhoundPetDamage"))
      event.setDamage(event.getDamage() * 1.2D); 
  }
  
  public int getTime(int level) {
    if (level == 100)
      return 12; 
    if (level > 74)
      return RandomUtil.getRandInt(9, 10); 
    if (level > 49)
      return 8; 
    if (level > 24)
      return 6; 
    return 4;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */