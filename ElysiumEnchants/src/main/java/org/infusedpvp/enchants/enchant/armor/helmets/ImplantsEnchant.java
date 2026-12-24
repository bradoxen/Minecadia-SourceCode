package org.infusedpvp.enchants.enchant.armor.helmets;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, expeditionEnchant = true, description = "Restores the wearer's health and hunger whilst moving.")
public class ImplantsEnchant extends InfusedEnchant implements Listener {
  public ImplantsEnchant() {
    super("Implants", MaterialList.HELMET);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    player.setMetadata("planter", new FixedMetadataValue(Enchants.getInstance(), enchantLevel));
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onFoodLevelChange(FoodLevelChangeEvent event) {
    if (!(event.getEntity() instanceof Player))
      return; 
    Player player = (Player)event.getEntity();
    if (!player.hasMetadata("planter"))
      return; 
    if (player.hasMetadata("thanksgiving_silence"))
      return; 
    event.setFoodLevel(20);
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    player.removeMetadata("planter", Enchants.getInstance());
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
  public void onMove(PlayerMoveEvent event) {
    if (event.getTo().getBlockX() == event.getTo().getBlockX() && event.getTo().getBlockY() == event.getFrom().getBlockY() && event.getTo().getBlockZ() == event.getFrom().getBlockZ())
      return; 
    Player player = event.getPlayer();
    if (!player.hasMetadata("planter"))
      return; 
    if (player.getFoodLevel() == 0)
      return; 
    int level = player.getMetadata("planter").get(0).asInt();
    double chance = 17.5D * level;
    if (!RandomUtil.getChance(chance))
      return; 
    int foodGain = (int)Math.ceil(player.getFoodLevel() * 0.1D);
    player.setFoodLevel(Math.min(player.getFoodLevel() + foodGain, 20));
    double healthChance = 1.0D * level;
    if (!RandomUtil.getChance(healthChance))
      return; 
    double healthGain = Math.min(RandomUtil.getRandDouble(0.01D, 0.35D) * level, 1.0D);
    player.setHealth(Math.min(player.getHealth() + healthGain, player.getMaxHealth()));
    EnchantDebug.logHealthAdded(player, healthGain, "Implants");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */