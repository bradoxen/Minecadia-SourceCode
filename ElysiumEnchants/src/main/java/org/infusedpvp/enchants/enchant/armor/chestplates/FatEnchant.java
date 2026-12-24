package org.infusedpvp.enchants.enchant.armor.chestplates;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 6, description = "Gain a chance to receive absorption hearts when under health boost hearts.")
public class FatEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Cooldown> cooldowns;
  
  public FatEnchant() {
    super("Fat", MaterialList.CHESTPLATE);
    setInternalName("fatEnchant");
    this.cooldowns = new HashMap<>();
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (user.getHealth() >= 20.0D)
      return; 
    if (attacker instanceof org.bukkit.potion.Potion)
      return; 
    if (user.hasMetadata("silence"))
      return; 
    if (attacker == null)
      return; 
    if (attacker.isDead())
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    double chance = 5.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    if (user.hasPotionEffect(PotionEffectType.ABSORPTION))
      user.removePotionEffect(PotionEffectType.ABSORPTION); 
    user.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 100, 3));
    ((Player)user).playSound(user.getLocation(), Sound.BURP, 1.0F, 1.0F);
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> {
          if (user.hasPotionEffect(PotionEffectType.ABSORPTION))
            user.removePotionEffect(PotionEffectType.ABSORPTION); 
        }).runSyncLater(95L);
    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(60, 75)));
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    player.removePotionEffect(PotionEffectType.ABSORPTION);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */