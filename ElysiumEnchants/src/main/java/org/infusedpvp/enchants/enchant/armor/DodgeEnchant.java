package org.infusedpvp.enchants.enchant.armor;

import org.bukkit.EntityEffect;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "Chance to dodge physical enemy attacks, increased chance if sneaking.")
public class DodgeEnchant extends InfusedEnchant {
  public DodgeEnchant() {
    super("Dodge", MaterialList.ARMOR);
    this.stacks = false;
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (!(attacker instanceof Player))
      return; 
    if (!(user instanceof Player))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    double chance = (((Player)user).isSneaking() ? 1.2D : 0.8D) * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    event.setDamage(0.0D);
    event.setCancelled(true);
    user.sendMessage(Enchants.prefix("You've dodged your opponent!"));
    user.playEffect(EntityEffect.FIREWORK_EXPLODE);
    EnchantDebug.logDamageReduced((Player)user, 0.0D, "Dodge");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */