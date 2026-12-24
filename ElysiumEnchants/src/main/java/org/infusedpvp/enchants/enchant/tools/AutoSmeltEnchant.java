package org.infusedpvp.enchants.enchant.tools;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(description = "Ores are automatically smelted when mined.")
public class AutoSmeltEnchant extends InfusedEnchant {
  public AutoSmeltEnchant() {
    super("Auto Smelt", MaterialList.PICKAXE);
  }
  
  public void applyToolEffect(Player player, Block block, int enchantLevel, BlockEvent event) {
    Material toDrop;
    if (!(event instanceof BlockBreakEvent))
      return; 
    if (!block.getType().name().contains("_ORE"))
      return; 
    ItemStack stack = player.getItemInHand();
    if (stack.containsEnchantment(Enchantment.SILK_TOUCH))
      return; 
    try {
      toDrop = Material.valueOf(block.getType().name().split("_")[0] + "_INGOT");
    } catch (Exception ex) {
      return;
    } 
    ((BlockBreakEvent)event).setCancelled(true);
    int dropAmount = 1;
    int fortuneLevel = stack.getEnchantmentLevel(Enchantment.LOOT_BONUS_BLOCKS);
    if (fortuneLevel != 0)
      dropAmount *= ThreadLocalRandom.current().nextBoolean() ? fortuneLevel : 1; 
    System.out.println("Dlasod");
    block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(toDrop, dropAmount));
    block.setType(Material.AIR);
    block.getState().update(true, true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */