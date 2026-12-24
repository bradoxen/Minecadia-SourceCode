package org.infusedpvp.inventorypets.pets.type.common;

import java.util.Arrays;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;

public class SilverfishPet extends InventoryPet {
  public SilverfishPet() {
    super("Silverfish", "Silverfish", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTJlYzJjM2NiOTVhYjc3ZjdhNjBmYjRkMTYwYmNlZDRiODc5MzI5YjYyNjYzZDdhOTg2MDY0MmU1ODhhYjIxMCJ9fX0=");
    setDescription("Gain a permanent Haste effect.");
    setPetTier(PetTier.COMMON);
    setType(PetType.PASSIVE);
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 25 &7- &fHaste I", "&f26 ➟ 50 &7- &fHaste II", "&f51 ➟ 75 &7- &fHaste III", "&f76 ➟ 100 &7- &fHaste IV");
  }
  
  public void applyPassiveEffect(Player player, int level) {
    int hasteLevel = 0;
    if (level > 75) {
      hasteLevel = 3;
    } else if (level > 50) {
      hasteLevel = 2;
    } else if (level > 25) {
      hasteLevel = 1;
    } 
    PotionEffect activeEffect = player.getActivePotionEffects().stream().filter(potionEffect -> (potionEffect.getType().getId() == PotionEffectType.FAST_DIGGING.getId())).findFirst().orElse(null);
    if (activeEffect == null || activeEffect.getAmplifier() < hasteLevel || (activeEffect.getAmplifier() == hasteLevel && activeEffect.getDuration() < 300))
      player.addPotionEffect(new PotionEffect(PotionEffectType.FAST_DIGGING, 300, hasteLevel), true); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */