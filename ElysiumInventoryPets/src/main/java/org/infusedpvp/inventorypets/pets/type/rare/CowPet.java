package org.infusedpvp.inventorypets.pets.type.rare;

import java.util.Arrays;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;

public class CowPet extends InventoryPet {
  private final PotionEffectType[] negativeEffects;
  
  public CowPet() {
    super("Cow", "Cow", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2RmYTBhYzM3YmFiYTJhYTI5MGU0ZmFlZTQxOWE2MTNjZDYxMTdmYTU2OGU3MDlkOTAzNzQ3NTNjMDMyZGNiMCJ9fX0=");
    setDescription("Removes negative debuffs.");
    setType(PetType.PASSIVE);
    setPetTier(PetTier.RARE);
    this.negativeEffects = new PotionEffectType[] { PotionEffectType.BLINDNESS, PotionEffectType.WITHER, PotionEffectType.POISON, PotionEffectType.SLOW, PotionEffectType.HARM, PotionEffectType.SLOW_DIGGING, PotionEffectType.CONFUSION, PotionEffectType.HUNGER, PotionEffectType.WEAKNESS };
  }
  
  public void applyPassiveEffect(Player player, int level) {
    Arrays.stream(this.negativeEffects).forEach(player::removePotionEffect);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */