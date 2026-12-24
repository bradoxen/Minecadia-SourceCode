package org.infusedpvp.enchants.enchant.weapons.swords;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.EntityEffect;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.enchant.armor.MirrorEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Chance to smite your enemy removing positive buffs.")
public class PurgeEnchant extends InfusedEnchant implements Listener {
  private final PotionEffectType[] positiveEffects;
  
  private final Map<UUID, Cooldown> cooldowns;
  
  public PurgeEnchant() {
    super("Purge", MaterialList.SWORD_RODS);
    this.positiveEffects = new PotionEffectType[] { PotionEffectType.HEAL, PotionEffectType.DAMAGE_RESISTANCE, PotionEffectType.ABSORPTION, PotionEffectType.REGENERATION };
    setInternalName("purgeEnchant");
    this.cooldowns = new HashMap<>();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    Player toEffect;
    if (!(target instanceof Player) || !(user instanceof Player))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    double chance = (user.hasMetadata("luckyCharmExtraProcs") ? 0.75D : 0.5D) * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    if (target.hasMetadata("purgeImmunity") || target.hasMetadata("no_purge"))
      return; 
    if (MirrorEnchant.isMirroring((Player)target)) {
      toEffect = (Player)user;
    } else {
      toEffect = (Player)target;
    } 
    toEffect.getWorld().strikeLightningEffect(target.getLocation());
    for (PotionEffectType effectType : this.positiveEffects) {
      if (toEffect.hasPotionEffect(effectType) && 
        !ThreadLocalRandom.current().nextBoolean())
        toEffect.removePotionEffect(effectType); 
    } 
    toEffect.sendMessage(Enchants.prefix("&c&l* {0} &7You have been struck", this.enchantName));
    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(10, 15)));
    toEffect.playEffect(EntityEffect.VILLAGER_ANGRY);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */