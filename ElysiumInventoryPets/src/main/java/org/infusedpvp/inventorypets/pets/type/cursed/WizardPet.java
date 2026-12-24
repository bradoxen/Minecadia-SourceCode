package org.infusedpvp.inventorypets.pets.type.cursed;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.Potion;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;

public class WizardPet extends InventoryPet {
  private final Potion HEALING_POTION;
  
  public WizardPet() {
    super("Wizard", "Wizard", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjEyNzg5ZWYwMjk1MzAwNzQ1ODU0NDJmYWUxMmJkOTFjODk0N2MwZjFiNDU2Y2YxMGMxYThkZWUyMDkxMDNkYyJ9fX0=");
    setDescription("Provides you with Healing potions when you need it.");
    setPetTier(PetTier.CURSED);
    setType(PetType.ACTIVE);
    setCanMutate(true);
    setSkinIfMutated("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzk3OTk1ZDk2NzU0YWNiYmUyOGNlZDU2NDAwZTljZjk1ODM0ZmU4MGEyYmFlMTVmMDQ4ZWYxMDU4M2NjNDIwZCJ9fX0=");
    this.HEALING_POTION = Potion.fromDamage(16421);
  }
  
  public int getCooldown(int level) {
    return 60;
  }
  
  public String getCooldownString() {
    return "1 minute";
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 20 &7- &f3-4 potions", "&f21 ➟ 40 &7- &f5 potions", "&f41 ➟ 60 &7- &f6 potions", "&f61 ➟ 80 &7- &f7 potions", "&f81 ➟ 100 &7- &f8 potions");
  }
  
  public List<String> getMutatedBuffDisplay() {
    return Arrays.asList("&f101 ➟ 124 &7- &f9 potions", "&f125 ➟ 149 &7- &f9-10 potions", "&f150 &7- &f10 potions");
  }
  
  public void applyActiveEffect(Player player, int level) {
    int amount = RandomUtil.getRandInt(3, 4);
    if (level > 149) {
      amount = 10;
    } else if (level > 124) {
      amount = RandomUtil.getRandInt(9, 10);
    } else if (level > 100) {
      amount = 9;
    } else if (level > 80) {
      amount = 8;
    } else if (level > 60) {
      amount = 7;
    } else if (level > 40) {
      amount = 6;
    } else if (level > 20) {
      amount = 5;
    } 
    ItemStack itemStack = this.HEALING_POTION.toItemStack(1);
    IntStream.range(0, amount).forEach(i -> InvUtil.addItems(player, itemStack));
    player.updateInventory();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */