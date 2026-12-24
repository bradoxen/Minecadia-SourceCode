package org.infusedpvp.enchants.enchant.armor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Heals all nearby allies at set intervals.")
public class TimeHealEnchant extends InfusedEnchant {
  private final Map<UUID, Integer> healers = new HashMap<>();
  
  public TimeHealEnchant() {
    super("Time Heal", MaterialList.HELMET);
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> {
          for (Map.Entry<UUID, Integer> entry : this.healers.entrySet()) {
            UUID uuid = entry.getKey();
            Player player = Bukkit.getPlayer(uuid);
            if (player == null || !player.isOnline())
              continue; 
            int level = entry.getValue();
            double[] info = getInfo(level);
            double range = info[0];
            double healAmount = info[1];
            for (Entity entity : player.getNearbyEntities(range, range, range)) {
              Player other;
              if (!(entity instanceof Player) || !FactionUtil.isAlly(player, other = (Player)entity))
                continue; 
              other.setHealth(Math.min(other.getHealth() + healAmount, other.getMaxHealth()));
            } 
          } 
        }).runSyncTimer(100L, 100L);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    this.healers.put(player.getUniqueId(), enchantLevel);
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    this.healers.remove(player.getUniqueId());
  }
  
  private double[] getInfo(int level) {
    switch (level) {
      case 1:
        return new double[] { 2.0D, 0.75D };
      case 2:
        return new double[] { 2.0D, 1.0D };
      case 3:
        return new double[] { 3.0D, 1.5D };
      case 4:
        return new double[] { 4.0D, 1.5D };
    } 
    return new double[] { 5.0D, 1.75D };
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */