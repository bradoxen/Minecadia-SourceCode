package org.infusedpvp.inventorypets.pets.type.cursed;

import java.util.Arrays;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;

public class SpiritPet extends InventoryPet {
  public SpiritPet() {
    super("Spirit", "Spirit", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2JkY2Q2YTA3NGQ1NzBkYmIzNDNlYzRhZGVmMTIxMmE1Y2M1NDlkZDdiNDkwMWJkNjYyYWE2MzMxMWQzYTgzZiJ9fX0=");
    setDescription("This pet harnesses the powers of Spectral while healing the owner, but at the cost of slowness.");
    setPetTier(PetTier.CURSED);
    setType(PetType.ACTIVE);
  }
  
  public String getCooldownString() {
    return "3 minutes";
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 25 &7- &fSpectral &7(3 seconds), &f2.5 hearts&7, Slowness V (3 seconds)", "&f26 ➟ 50 &7- &fSpectral &7(4 seconds), &f3 hearts&7, Slowness V (4 seconds)", "&f51 ➟ 75 &7- &fSpectral &7(5 seconds), &f4 hearts&7, Slowness V (5 seconds)", "&f76 ➟ 99 &7- &fSpectral &7(6 seconds), &f5 hearts&7, Slowness V (6 seconds)", "&f100 &7- &fSpectral &7(6 seconds), &f6 hearts&7, Slowness V (3 seconds)");
  }
  
  public int getCooldown(int level) {
    return 180;
  }
  
  public void applyActiveEffect(Player player, int level) {
    int[] effects = getValues(level);
    player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, effects[0] * 20, 0), true);
    player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, effects[2] * 20, 4));
    player.setMetadata("spectral", new FixedMetadataValue(Enchants.getInstance(), true));
    ParticleEffect.SPELL_INSTANT.display(player.getLocation(), 0.0F, 0.0F, 0.0F, 1.0F, 10);
    double newHealth = Math.max(Math.min(player.getHealth() + (effects[1] * 2), player.getMaxHealth()), 0.0D);
    player.setHealth(newHealth);
    RunnableBuilder.bind(() -> player.removeMetadata("spectral", Enchants.getInstance())).runSyncLater(effects[0] * 20L);
  }
  
  public int[] getValues(int level) {
    if (level >= 100)
      return new int[] { 6, 6, 3 }; 
    if (level > 75)
      return new int[] { 6, 5, 6 }; 
    if (level > 50)
      return new int[] { 5, 4, 5 }; 
    if (level > 25)
      return new int[] { 4, 3, 4 }; 
    return new int[] { 3, 3, 3 };
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */