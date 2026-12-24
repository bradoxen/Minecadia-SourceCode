package org.infusedpvp.enchants.enchant.weapons.axes;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;
import org.infusedpvp.enchants.util.task.BleedTask;

@EnchantInfo(maxLevel = 6, description = "Applies bleed stacks to enemies that decrease their movement speed.")
public class BleedEnchant extends InfusedEnchant {
  public BleedEnchant() {
    super("Bleed", MaterialList.AXE);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof Player))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    double chance = (user.hasMetadata("luckyCharmExtraProcs") ? 0.6D : 0.5D) * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    Player other = (Player)target;
    if (other.hasMetadata("chewyMask"))
      return; 
    new BleedTask(other, RandomUtil.getRandInt(3, 3 * enchantLevel)).runTaskTimer(Enchants.getInstance(), 10L, RandomUtil.getRandInt(5, 13));
    if (!other.hasMetadata("freezeImmunity")) {
      other.setWalkSpeed(0.17F);
      RunnableBuilder.bind(() -> other.setWalkSpeed(0.2F)).runSyncLater(40L);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */