package org.infusedpvp.inventorypets.pets.type.mythic;

import java.util.Arrays;
import java.util.List;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class IronGolemPet extends InventoryPet {
  public IronGolemPet() {
    super("Iron_Golem", "Iron Golem", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODkwOTFkNzllYTBmNTllZjdlZjk0ZDdiYmE2ZTVmMTdmMmY3ZDQ1NzJjNDRmOTBmNzZjNDgxOWE3MTQifX19");
    setPetTier(PetTier.MYTHIC);
    setDescription("Gain temporary absorption hearts.");
    setType(PetType.ACTIVE);
    setCanMutate(true);
    setSkinIfMutated("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTI3ZmY2NzlhNWQzZDIxYzhjZGE3MmMwMTNhY2M0MjJmM2U2ODExNjJiYzRkODc0MjBjYTI0Njc3ZmJiNjIzNyJ9fX0=");
  }
  
  public int getCooldown(int level) {
    return MathUtil.scaleBetween(level, 25, 20, 1, 150);
  }
  
  public String getCooldownString() {
    return "&f20 - 25 Seconds";
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 25 &7- &fAbsorption III &7(7 seconds)", "&f26 ➟ 50 &7- &fAbsorption IV &7(6 seconds)", "&f51 ➟ 75 &7- &fAbsorption V &7(5 seconds)", "&f76 ➟ 100 &7- &fAbsorption V &7(6 seconds)");
  }
  
  public List<String> getMutatedBuffDisplay() {
    return Arrays.asList("&f101 ➟ 124 &7- &fAbsorption VI &7(5 seconds)", "&f125 ➟ 149 &7- &fAbsorption VI &7(8 seconds)", "&f150 &7- &fAbsorption VII &7(6 seconds)");
  }
  
  public void applyActiveEffect(Player player, int level) {
    PlayerUtils.playSound(player, Sound.EAT, 1.75F);
    if (player.hasPotionEffect(PotionEffectType.ABSORPTION))
      player.removePotionEffect(PotionEffectType.ABSORPTION); 
    if (level > 149) {
      player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 120, 6), true);
    } else if (level > 124) {
      player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 160, 5), true);
    } else if (level > 100) {
      player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 100, 5), true);
    } else if (level > 75) {
      player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 120, 4), true);
    } else if (level > 50) {
      player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 100, 4), true);
    } else if (level > 25) {
      player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 120, 3), true);
    } else {
      player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 140, 2), true);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */