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
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.LocUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Summons up to a 7x7x7 explosion around any block you break. Requires Detonate VII on item to apply.")
public class AtomicDetonateEnchant extends InfusedEnchant {
  private final Set<Material> IGNORED_MATERIALS;
  
  public AtomicDetonateEnchant() {
    super("Atomic Detonate", MaterialList.PICKAXE);
    this.IGNORED_MATERIALS = ImmutableSet.of(Material.AIR, Material.BEDROCK, Material.OBSIDIAN, Material.MOB_SPAWNER, Material.CHEST, Material.TRAPPED_CHEST, Material.ENDER_CHEST, Material.WATER, Material.STATIONARY_WATER, Material.LAVA, Material.STATIONARY_LAVA, Material.NETHERRACK, Material.BARRIER, Material.ENDER_PORTAL, Material.ENDER_PORTAL_FRAME);
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Detonate") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.DETONATE.getEnchant(), -1) >= 7);
  }
  
  public void applyToolEffect(Player player, Block block, int enchantLevel, BlockEvent event) {
    if (!(event instanceof BlockBreakEvent))
      return; 
    ((BlockBreakEvent)event).setCancelled(true);
    Map<Material, AtomicInteger> drops = new HashMap<>();
    ItemStack pickaxe = player.getItemInHand();
    boolean hasSilkTouch = pickaxe.containsEnchantment(Enchantment.SILK_TOUCH);
    boolean hasAutoSmelt = EnchantmentAPI.itemHasEnchantment(pickaxe, "Auto Smelt");
    int radius = getRadius(enchantLevel);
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
  
  public InfusedEnchant getRequirement() {
    return EnchantType.DETONATE.getEnchant();
  }
  
  private int getRadius(int level) {
    return (level <= 4) ? (level + 1) : 3;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */