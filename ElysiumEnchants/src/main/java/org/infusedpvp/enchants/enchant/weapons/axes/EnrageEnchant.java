package org.infusedpvp.enchants.enchant.weapons.axes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.EffectUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "Chance to give you a strength buff on attack which lasts a couple of seconds.")
public class EnrageEnchant extends InfusedEnchant {
  public Map<UUID, Cooldown> cooldowns;
  
  public EnrageEnchant() {
    super("Enrage", MaterialList.AXE);
    this.cooldowns = new HashMap<>();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(user instanceof Player) || !(target instanceof Player))
      return; 
    double chance = (user.hasMetadata("luckyCharmExtraProcs") ? 1.25D : 0.75D) * enchantLevel;
    if (user.hasMetadata("silence"))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    if (!RandomUtil.getChance(chance))
      return; 
    int duration = (enchantLevel <= 2) ? 1 : ((enchantLevel == 3 || enchantLevel == 4) ? 4 : 3);
    EffectUtil.applyEffect((Player)user, new PotionEffect(PotionEffectType.INCREASE_DAMAGE, duration * 20, 2));
    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(15, 20)));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */