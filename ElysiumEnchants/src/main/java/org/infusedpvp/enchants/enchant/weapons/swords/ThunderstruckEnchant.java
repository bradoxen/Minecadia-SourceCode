package org.infusedpvp.enchants.enchant.weapons.swords;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "Causes lightning bolts to strike nearby mobs significantly depleting the health of the mobs.")
public class ThunderstruckEnchant extends InfusedEnchant {
  private final Map<UUID, Cooldown> cooldowns;
  
  public ThunderstruckEnchant() {
    super("Thunderstruck", MaterialList.SWORD);
    this.cooldowns = new HashMap<>();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!target.hasMetadata("expoMob"))
      return; 
    double chance = enchantLevel * 0.5D;
    if (!RandomUtil.getChance(chance))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    target.getWorld().strikeLightningEffect(target.getLocation());
    event.setDamage(event.getDamage() * 2.0D);
    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(20, 30)));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */