package org.infusedpvp.enchants.enchant.armor;

import com.rit.sucy.EnchantmentAPI;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.MathUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Chance of adding Regeneration IV to yourself while being attacked. Requires Judgement V on item to apply.")
public class OmniJudgementEnchant extends InfusedEnchant {
  private final Map<UUID, Cooldown> cooldowns;
  
  public OmniJudgementEnchant() {
    super("Omni Judgement", MaterialList.ARMOR);
    this.cooldowns = new HashMap<>();
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Judgement") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.JUDGEMENT.getEnchant(), -1) >= 5);
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.JUDGEMENT.getEnchant();
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageEvent event) {
    double chance = (user.hasMetadata("luckyExtraProcs") ? 1.25D : 1.0D) * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    if (user.hasPotionEffect(PotionEffectType.REGENERATION))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    int time = MathUtil.scaleBetween(enchantLevel, 2, 5, 1, getInfo().maxLevel());
    user.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, time * 20, 3), true);
    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(8, 12)));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */