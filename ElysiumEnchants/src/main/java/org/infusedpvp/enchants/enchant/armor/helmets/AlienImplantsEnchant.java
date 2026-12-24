package org.infusedpvp.enchants.enchant.armor.helmets;

import com.rit.sucy.EnchantmentAPI;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Automatically heal 2x the HP of normal Implants at 2x the rate, and at max level all hunger loss is disabled. Requires Implants III enchant on item to apply. Once applied, this enchantment can only be extracted from items with Heroic black scrolls.")
public class AlienImplantsEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Integer> planters;
  
  public AlienImplantsEnchant() {
    super("Alien Implants", MaterialList.HELMET);
    this.planters = new HashMap<>();
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Implants") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.IMPLANTS.getEnchant(), -1) >= 3);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    this.planters.put(player.getUniqueId(), enchantLevel);
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    this.planters.remove(player.getUniqueId());
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
  public void onMove(PlayerMoveEvent event) {
    if (event.getTo().getBlockX() == event.getFrom().getBlockX() && event.getTo().getBlockY() == event.getFrom().getBlockY() && event.getTo().getBlockZ() == event.getFrom().getBlockZ())
      return; 
    Player player = event.getPlayer();
    int level = this.planters.getOrDefault(player.getUniqueId(), -1);
    if (level < 1)
      return; 
    double chance = 10.0D * level;
    if (!RandomUtil.getChance(chance))
      return; 
    if (level == 3) {
      if (player.getFoodLevel() != 20)
        player.setFoodLevel(20); 
    } else {
      int foodGain = (int)Math.ceil(player.getFoodLevel() * 0.1D);
      player.setFoodLevel(Math.min(player.getFoodLevel() + foodGain, 20));
    } 
    double healthChance = 2.5D * level;
    if (!RandomUtil.getChance(healthChance))
      return; 
    double healthGain = Math.min(RandomUtil.getRandDouble(0.05D, 0.5D) * level, 1.0D);
    player.setHealth(Math.min(player.getHealth() + healthGain, player.getMaxHealth()));
    EnchantDebug.logHealthAdded(player, healthChance, "Alien Implants");
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onFoodLevelChange(FoodLevelChangeEvent event) {
    if (!(event.getEntity() instanceof Player))
      return; 
    Player player = (Player)event.getEntity();
    if (!this.planters.containsKey(player.getUniqueId()))
      return; 
    event.setFoodLevel(20);
  }
  
  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    this.planters.remove(event.getPlayer().getUniqueId());
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.IMPLANTS.getEnchant();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */