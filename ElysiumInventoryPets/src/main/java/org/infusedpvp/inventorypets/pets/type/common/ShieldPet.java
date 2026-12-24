package org.infusedpvp.inventorypets.pets.type.common;

import java.util.Arrays;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class ShieldPet extends InventoryPet {
  public ShieldPet() {
    super("Shield", "Shield", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2Q0NzMwYWQ1MmE5Yjk5Nzk1MGU2MzdlNTk1NDJmNjY2NDFhYTJmY2Q5OWFmM2E5Mzc3MzZmMDQyNjQyNjg4In19fQ==");
    setPetTier(PetTier.COMMON);
    setDescription("Gain a temporary Resistance effect.");
    setType(PetType.ACTIVE);
    setCanMutate(true);
    setSkinIfMutated("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzM0NTJiOThhYjlhODhkMTc1N2YwMzJjMDcyYWY4MWNmYTM1ZGRiNDc5NDU4NTkxNDc4MTFiY2RjZmQ5ODcxZSJ9fX0=");
  }
  
  public int getCooldown(int level) {
    return MathUtil.scaleBetween(level, 120, 180, 1, 150);
  }
  
  public String getCooldownString() {
    return "2 - 3 minutes.";
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 20 &7- &fResistance I &7(6 seconds)", "&f21 ➟ 40 &7- &fResistance II &7(6 seconds)", "&f41 ➟ 60 &7- &fResistance III &7(6 seconds)", "&f61 ➟ 80 &7- &fResistance III &7(8 seconds)", "&f81 ➟ 100 &7- &fResistance III &7(12 seconds)");
  }
  
  public List<String> getMutatedBuffDisplay() {
    return Arrays.asList("&f101 ➟ 124 &7- &fResistance IV &7(4 seconds)", "&f125 ➟ 150 &7- &fResistance IV &7(7 seconds)");
  }
  
  public void applyActiveEffect(Player player, int level) {
    int[] info = getInfo(level);
    EffectUtil.applyEffect(player, new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, info[1], info[0]));
  }
  
  private int[] getInfo(int level) {
    if (level > 124)
      return new int[] { 3, 140 }; 
    if (level > 100)
      return new int[] { 3, 80 }; 
    if (level > 80)
      return new int[] { 2, 240 }; 
    if (level > 60)
      return new int[] { 2, 160 }; 
    if (level > 40)
      return new int[] { 2, 120 }; 
    if (level > 20)
      return new int[] { 1, 120 }; 
    return new int[] { 0, 120 };
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */