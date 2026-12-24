package org.infusedpvp.enchants.enchant.weapons;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.IndicatorUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "Chance to deal a delayed hit")
public class TrickshotEnchant extends InfusedEnchant {
  public Map<UUID, Cooldown> cooldowns;
  
  public TrickshotEnchant() {
    super("Trickshot", MaterialList.MELEE_WEAPONS);
    this.cooldowns = new HashMap<>();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    double chance = enchantLevel;
    if (!(user instanceof Player) || !(target instanceof Player))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    if (!RandomUtil.getChance(chance))
      return; 
    double old = event.getDamage();
    if (old == 0.0D)
      old = event.getDamage(EntityDamageEvent.DamageModifier.BASE); 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    target.sendMessage(Enchants.prefix("&c&l* {0} &7You have been trickshotted!", this.enchantName));
    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(6, 9)));
    double finalDamage = old;
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> target.damage(Math.min(8.0D, finalDamage), user)).runSyncLater((RandomUtil.getRandInt(10, 20) - enchantLevel));
    IndicatorUtil.sendToNearbyPlayers((Player)target, target.getLocation(), 12.0D, StringUtil.color("&6&l* TRICKSHOT *"));
    EnchantDebug.logDamageIncrease((Player)user, finalDamage, "Trickshot");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */