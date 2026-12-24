package org.infusedpvp.enchants.enchant.tools;

import com.google.common.collect.ImmutableSet;
import com.rit.sucy.EnchantmentAPI;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.LocUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 9, description = "Summons up to a 3x3x3 explosion around any blocks you break.")
public class DetonateEnchant extends InfusedEnchant {
  private final Set<Material> IGNORED_MATERIALS;
  
  public DetonateEnchant() {
    super("Detonate", MaterialList.PICKAXE);
    this.IGNORED_MATERIALS = ImmutableSet.of(Material.AIR, Material.BEDROCK, Material.OBSIDIAN, Material.MOB_SPAWNER, Material.CHEST, Material.TRAPPED_CHEST, Material.ENDER_CHEST, Material.WATER, Material.STATIONARY_WATER, Material.LAVA, Material.STATIONARY_LAVA, Material.NETHERRACK, Material.BARRIER);
  }
  
  public void applyToolEffect(Player player, Block block, int enchantLevel, BlockEvent event) {
    if (!(event instanceof BlockBreakEvent))
      return; 
    double chance = 10.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    ((BlockBreakEvent)event).setCancelled(true);
    Map<Material, AtomicInteger> drops = new HashMap<>();
    ItemStack pickaxe = player.getItemInHand();
    boolean hasSilkTouch = pickaxe.containsEnchantment(Enchantment.SILK_TOUCH);
    boolean hasAutoSmelt = EnchantmentAPI.itemHasEnchantment(pickaxe, "Auto Smelt");
    int radius = 3;
    Location location = block.getLocation();
    for (int x = location.getBlockX() - radius; x <= location.getBlockX() + radius; x++) {
      for (int y = location.getBlockY() - radius; y <= location.getBlockY() + radius; y++) {
        for (int z = location.getBlockZ() - radius; z <= location.getBlockZ() + radius; z++) {
          Block otherBlock = location.getWorld().getBlockAt(x, y, z);
          if (otherBlock != null && 
            !this.IGNORED_MATERIALS.contains(otherBlock.getType())) {
            Location otherLocation = otherBlock.getLocation();
            if (LocUtil.canBreak(player, otherLocation) && 
              !LocUtil.isOutsideOfBorder(player, location)) {
              if (otherBlock.getType().isSolid()) {
                AtomicInteger dropAmount = drops.computeIfAbsent(otherBlock.getType(), b -> new AtomicInteger());
                dropAmount.incrementAndGet();
              } 
              otherBlock.setType(Material.AIR);
              if (RandomUtil.getChance(10.0D))
                location.getWorld().spigot().playEffect(otherLocation, Effect.EXPLOSION); 
            } 
          } 
        } 
      } 
    } 
    for (Map.Entry<Material, AtomicInteger> entry : drops.entrySet()) {
      int amount = entry.getValue().get();
      if (amount <= 0)
        continue; 
      Material material = entry.getKey();
      if (!hasSilkTouch && hasAutoSmelt)
        try {
          material = Material.valueOf(block.getType().name().split("_")[0] + "_INGOT");
        } catch (Exception e) {} 
      ItemStack itemStack = new ItemStack(material, amount);
      location.getWorld().dropItemNaturally(location, itemStack);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */