package org.infusedpvp.enchants.enchant.weapons.axes;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;
import org.infusedpvp.enchants.util.task.BleedTask;

@EnchantInfo(maxLevel = 6, description = "Enemies affected by Deep Bleed are slowed up to 200% more and take more damage. Requires Bleed VI on enchant to apply.")
public class DeepBleedEnchant extends InfusedEnchant implements Listener {
  public DeepBleedEnchant() {
    super("Deep Bleed", MaterialList.AXE);
    setInternalName("deepBleedEnchant");
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Bleed") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.BLEED.getEnchant(), -1) >= 6);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof Player))
      return; 
    double chance = 0.5D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    Player other = (Player)target;
    if (other.hasMetadata("chewyMask"))
      return; 
    new BleedTask(other, RandomUtil.getRandInt(3, 3 * enchantLevel)).runTaskTimer(Enchants.getInstance(), 10L, RandomUtil.getRandInt(5, 13));
    if (!other.hasMetadata("freezeImmunity")) {
      other.setWalkSpeed(0.12F);
      RunnableBuilder.bind(() -> other.setWalkSpeed(0.2F)).runSyncLater(60L);
    } 
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.BLEED.getEnchant();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */