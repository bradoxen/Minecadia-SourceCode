package org.infusedpvp.inventorypets.pets.type.rare;

import java.util.Arrays;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;

public class PigPet extends InventoryPet {
  public PigPet() {
    super("Pig", "Pig", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTgyYThlZDFhMDE1ODBhYmM5NzMyOWE4MjAxN2UzYjljZDdiZWFhZjUxZDI0MDE1OGRiYjc5YjM4N2Q1NTk0NiJ9fX0=");
    setDescription("Gain a permanent Saturation effect.");
    setPetTier(PetTier.RARE);
    setType(PetType.PASSIVE);
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 10 &7- &fSaturation II", "&f11 ➟ 30 &7- &fSaturation III", "&f31 ➟ 70 &7- &fSaturation IV", "&f71 ➟ 100 &7- &fSaturation V");
  }
  
  public void applyPassiveEffect(Player player, int level) {
    int effectLevel = 1;
    if (level > 70) {
      effectLevel = 4;
    } else if (level > 30) {
      effectLevel = 3;
    } else if (level > 10) {
      effectLevel = 2;
    } 
    if (player.getFoodLevel() < 20)
      player.setFoodLevel(Math.min(player.getFoodLevel() + effectLevel, 20)); 
    PotionEffect activeEffect = player.getActivePotionEffects().stream().filter(potionEffect -> (potionEffect.getType().getId() == PotionEffectType.SATURATION.getId())).findFirst().orElse(null);
    if (activeEffect == null || activeEffect.getAmplifier() < effectLevel || (activeEffect.getAmplifier() == effectLevel && activeEffect.getDuration() < 300))
      player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, 300, effectLevel), true); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */