package org.infusedpvp.enchants.enchant.armor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.MathUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Chance of adding regeneration to yourself when being attacked. This enchantment is stackable.")
public class JudgementEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Cooldown> cooldowns;
  
  public JudgementEnchant() {
    super("Judgement", MaterialList.ARMOR);
    this.stacks = true;
    setInternalName("judgementEnchant");
    this.cooldowns = new HashMap<>();
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageEvent event) {
    if (!(target instanceof org.bukkit.entity.Player) || !(user instanceof org.bukkit.entity.Player))
      return; 
    double chance = (user.hasMetadata("luckyExtraProcs") ? 0.45D : 0.2D) * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    if (user.hasPotionEffect(PotionEffectType.REGENERATION))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    if (target.hasMetadata("santasbeardStarItem"))
      return; 
    int time = MathUtil.scaleBetween(enchantLevel, 3, 5, 1, getInfo().maxLevel());
    user.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, time * 20, 0), true);
    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(8, 12)));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */