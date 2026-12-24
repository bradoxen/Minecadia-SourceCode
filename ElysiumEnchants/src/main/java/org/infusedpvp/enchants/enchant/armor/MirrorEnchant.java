package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Has a chance to place a mirror in front of your opponents reflecting Silence and Purge enchantment procs.")
public class MirrorEnchant extends InfusedEnchant {
  public MirrorEnchant() {
    super("Mirror", MaterialList.ARMOR);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageEvent event) {
    if (!(user instanceof Player) || !(target instanceof Player))
      return; 
    if (user.hasMetadata("mirroringProcs"))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    double chance = 0.125D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    user.setMetadata("mirroringProcs", new FixedMetadataValue(Enchants.getInstance(), enchantLevel));
    user.sendMessage(Enchants.prefix("&c&l* {0} &7is now active for " + enchantLevel + "s and you will be reflecting procs.", this.enchantName));
    RunnableBuilder.bind(() -> user.removeMetadata("mirroringProcs", Enchants.getInstance())).runSyncLater(enchantLevel * 20L);
  }
  
  public static boolean isMirroring(Player target) {
    return target.hasMetadata("mirroringProcs");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */