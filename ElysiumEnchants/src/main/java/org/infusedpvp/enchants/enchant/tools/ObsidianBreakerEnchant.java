package org.infusedpvp.enchants.enchant.tools;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockEvent;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.LocUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Chance to automatically break obsidian on swing.")
public class ObsidianBreakerEnchant extends InfusedEnchant {
  public ObsidianBreakerEnchant() {
    super("Obsidian Breaker", MaterialList.PICKAXE);
  }
  
  public void applyToolEffect(Player player, Block block, int enchantLevel, BlockEvent event) {
    if (event instanceof org.bukkit.event.block.BlockDamageEvent) {
      if (block.getType() != Material.OBSIDIAN)
        return; 
      if (!LocUtil.canBreak(player, block.getLocation()))
        return; 
      if (player.hasMetadata("boned"))
        return; 
      double chance = 10.0D * enchantLevel;
      if (!RandomUtil.getChance(chance))
        return; 
      RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> block.breakNaturally(player.getItemInHand())).runSync();
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */