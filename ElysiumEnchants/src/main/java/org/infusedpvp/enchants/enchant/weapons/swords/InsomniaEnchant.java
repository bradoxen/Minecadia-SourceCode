package org.infusedpvp.enchants.enchant.weapons.swords;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 7, description = "Chance to give slowness, slow swinging, and confusion during combat.")
public class InsomniaEnchant extends InfusedEnchant {
  public Map<UUID, Cooldown> cooldown;
  
  public InsomniaEnchant() {
    super("Insomnia", MaterialList.SWORD);
    this.cooldown = new HashMap<>();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    double chance = 1.0D * enchantLevel;

    if (!RandomUtil.getChance(chance))
      return;

    Cooldown cooldown = this.cooldown.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return;

    int time = (int)(20.0D * RandomUtil.getRandDouble(0.5D, 1.2D)) * enchantLevel;
    int effectLevel = (enchantLevel - 1 > 3) ? 2 : (enchantLevel - 1);

    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, time, effectLevel + 2));
    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, time, effectLevel));
    target.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, time, effectLevel));

    this.cooldown.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(20, 30)));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */