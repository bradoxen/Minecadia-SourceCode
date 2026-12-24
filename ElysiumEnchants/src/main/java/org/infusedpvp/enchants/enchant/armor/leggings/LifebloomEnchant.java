package org.infusedpvp.enchants.enchant.armor.leggings;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Heals all allies and truces on your death.")
public class LifebloomEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Integer> bloomers;
  
  public LifebloomEnchant() {
    super("Lifebloom", MaterialList.LEGGINGS);
    this.bloomers = new HashMap<>();
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    this.bloomers.put(player.getUniqueId(), enchantLevel);
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    this.bloomers.remove(player.getUniqueId());
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onDeath(PlayerDeathEvent event) {
    Player player = event.getEntity();
    int level = this.bloomers.getOrDefault(player.getUniqueId(), -1);
    if (level == -1)
      return; 
    double healAmount = Math.min(10.0D, level * RandomUtil.getRandDouble(2.0D, 3.0D));
    for (Player other : Bukkit.getOnlinePlayers()) {
      if (!FactionUtil.isAlly(player, other))
        continue; 
      other.setHealth(Math.min(other.getHealth() + healAmount, player.getMaxHealth()));
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */