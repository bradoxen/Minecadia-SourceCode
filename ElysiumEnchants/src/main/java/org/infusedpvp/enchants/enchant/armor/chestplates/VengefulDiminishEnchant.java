package org.infusedpvp.enchants.enchant.armor.chestplates;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 6, description = "When this effect procs, the next attack dealt to you cannot deal more than the (total amount of damage / 2) you took from the previous attack. Any damage above this limit will be dealt to the attacker. Requires Diminish VI enchant on item to apply.")
public class VengefulDiminishEnchant extends InfusedEnchant {
  public VengefulDiminishEnchant() {
    super("Vengeful Diminish", MaterialList.CHESTPLATE);
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Diminish") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.DIMINISH.getEnchant(), -1) >= 6);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (!(attacker instanceof Player))
      return; 
    double damage = getDamage(user);
    if (damage == -1.0D) {
      double chance = 0.5D * enchantLevel;
      if (!RandomUtil.getChance(chance))
        return; 
      user.setMetadata("diminishDamage", new FixedMetadataValue(Enchants.getInstance(), event.getDamage()));
      return;
    } 
    event.setDamage(RandomUtil.getRandDouble(Math.min(0.3D, damage / 2.0D), damage / 2.0D));
    double dmg = RandomUtil.getRandDouble(Math.min(0.3D, damage / 2.0D), damage / 2.0D);
    RunnableBuilder.bind(() -> attacker.damage(dmg)).runSync();
    user.removeMetadata("diminishDamage", Enchants.getInstance());
    EnchantDebug.logDamageIncrease((Player)user, event.getDamage(), "Vengeful Diminish");
    EnchantDebug.logDamageTaken((Player)attacker, damage, "Vengeful Diminish (" + user.getName() + ")");
  }
  
  private double getDamage(LivingEntity user) {
    if (!user.hasMetadata("diminishDamage"))
      return -1.0D; 
    return user.getMetadata("diminishDamage").get(0).asDouble();
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.DIMINISH.getEnchant();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */