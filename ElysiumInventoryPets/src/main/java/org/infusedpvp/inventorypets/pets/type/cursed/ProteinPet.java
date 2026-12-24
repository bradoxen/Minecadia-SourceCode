package org.infusedpvp.inventorypets.pets.type.cursed;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import java.util.Arrays;
import java.util.List;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;
import org.infusedpvp.inventorypets.utils.MathUtil;

public class ProteinPet extends InventoryPet {
  public ProteinPet() {
    super("Protein", "Protein", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjhiNjRjZWQxYTM4YTljYzBmYTQ3ZTEzN2ZjZWJhOGJhYjU4YzIxNGZmZmYwZmNhNzYxYjg0NmU2OGNiZWU5YSJ9fX0=");
    setDescription("Gives all allies within a 8 block radius a temporary Strength buff.");
    setPetTier(PetTier.CURSED);
    setType(PetType.ACTIVE);
  }
  
  public int getCooldown(int level) {
    return MathUtil.scaleBetween(level, 180, 300, 1, 100);
  }
  
  public String getCooldownString() {
    return "3 - 5 minutes";
  }
  
  public List<String> getBuffDisplay() {
    return Arrays.asList("&f1 ➟ 25 &7- &fStrength III &7(2 seconds)", "&f26 ➟ 75 &7- &fStrength III &7(3 seconds)", "&f76 ➟ 99 &7- &fStrength III &7(4 seconds)", "&f100 ➟ &7- &fStrength IV &7(4 seconds)");
  }
  
  public void applyActiveEffect(Player player, int level) {
    int[] info = getInfo(level);
    for (Entity entity : player.getNearbyEntities(8.0D, 8.0D, 8.0D)) {
      if (!(entity instanceof Player))
        continue; 
      Player other = (Player)entity;
      if (!player.canSee(other))
        continue; 
      if (!FactionUtil.isAlly(player, other))
        continue; 
      EffectUtil.applyEffect(other, new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 20 * info[1], info[0]));
    } 
    EffectUtil.applyEffect(player, new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 20 * info[1], info[0]));
    FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
    if (fPlayer.hasFaction())
      for (Player onlinePlayer : fPlayer.getFaction().getOnlinePlayers())
        applyCooldown(onlinePlayer, level);  
  }
  
  private int[] getInfo(int level) {
    if (level == 100)
      return new int[] { 3, 4 }; 
    if (level > 76)
      return new int[] { 2, 4 }; 
    if (level > 26)
      return new int[] { 2, 3 }; 
    return new int[] { 2, 2 };
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */