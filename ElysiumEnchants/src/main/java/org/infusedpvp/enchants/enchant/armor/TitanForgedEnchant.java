package org.infusedpvp.enchants.enchant.armor;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Chance to negate durability damage for one random piece of armor. This enchantment is stackable.")
public class TitanForgedEnchant extends InfusedEnchant {
  public TitanForgedEnchant() {
    super("Titan Forged", MaterialList.ARMOR);
    this.stacks = true;
  }
  
  public String getDescription() {
    return "Chance to negate durability damage for one random piece of armor. This enchantment is stackable.";
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    double chance = 20.0D * enchantLevel;
    if (!RandomUtil.getChance(chance) || !(user instanceof Player)) return;

    Player player = (Player)user;
    ItemStack itemStack = player.getInventory().getArmorContents()[ThreadLocalRandom.current().nextInt((player.getInventory().getArmorContents()).length)];
    if (itemStack == null || itemStack.getType() == Material.AIR || itemStack.getDurability() == 0)
      return; 
    itemStack.setDurability((short)Math.max(0, itemStack.getDurability() - enchantLevel + RandomUtil.getRandInt(1, 5)));
    ParticleEffect.VILLAGER_HAPPY.display(user.getLocation(), 0.0F, 0.0F, 0.0F, 1.0F, 10);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */