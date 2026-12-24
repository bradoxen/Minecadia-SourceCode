package org.infusedpvp.enchants.enchant.weapons;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 10, description = "Weapons repair themselves when in combat.")
public class HellforgedEnchant extends InfusedEnchant implements Listener {
  public HellforgedEnchant() {
    super("Hellforged", MaterialList.WEAPONS);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if(!(user instanceof Player)) return;
    tryRepairWeapon((Player)user, enchantLevel, 2.0D);
  }
  
  public void applyFishEffect(LivingEntity user, LivingEntity target, int enchantLevel, PlayerFishEvent event) {
    if(!(user instanceof Player)) return;
    tryRepairWeapon((Player)user, enchantLevel, 5.0D);
  }
  
  private void tryRepairWeapon(Player user, int enchantLevel, double chanceMultiple) {
    double chance = chanceMultiple * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    ItemStack weapon = user.getItemInHand();
    if (weapon == null || !MaterialList.WEAPONS.hasMaterial(weapon.getType()))
      return; 
    weapon.setDurability((short)(weapon.getDurability() - RandomUtil.getRandInt(1, Math.min(3, enchantLevel))));
    user.updateInventory();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */