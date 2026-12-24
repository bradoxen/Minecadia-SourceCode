package org.infusedpvp.inventorypets.pets.type.mythic;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;

public class ChickenPet extends InventoryPet {
  public ChickenPet() {
    super("Chicken", "Chicken", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTYzODQ2OWE1OTljZWVmNzIwNzUzNzYwMzI0OGE5YWIxMWZmNTkxZmQzNzhiZWE0NzM1YjM0NmE3ZmFlODkzIn19fQ==");
    setDescription("Gain a permanent Speed effect.");
    setType(PetType.PASSIVE);
    setPetTier(PetTier.MYTHIC);
    setCanMutate(true);
    setSkinIfMutated("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjRiNTc1NjY0YjA5ZTBiODNiNmQyZjU3MDIxNGFlNjRlOThiZTY3YjM0Zjg5ZGIyZGRiMDNjYmRhYjRkNTUwYiJ9fX0=");
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 50 &7- &fSpeed II", "&f51 ➟ 99 &7- &fSpeed III", "&f100 ➟ &7- &fSpeed IV");
  }
  
  public List<String> getMutatedBuffDisplay() {
    return Collections.singletonList("&f150 &7- &fSpeed V");
  }
  
  public void applyPassiveEffect(Player player, int level) {
    int speedLevel = 1;
    if (level == 150) {
      speedLevel = 4;
    } else if (level == 100) {
      speedLevel = 3;
    } else if (level > 50) {
      speedLevel = 2;
    } 
    PotionEffect activeEffect = player.getActivePotionEffects().stream().filter(potionEffect -> (potionEffect.getType().getId() == PotionEffectType.SPEED.getId())).findFirst().orElse(null);
    if (activeEffect == null || activeEffect.getAmplifier() < speedLevel || (activeEffect.getAmplifier() == speedLevel && activeEffect.getDuration() < 300))
      player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 300, speedLevel), true); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */