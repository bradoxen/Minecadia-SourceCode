package org.infusedpvp.enchants.enchant.weapons;

import com.rit.sucy.EnchantmentAPI;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.IndicatorUtil;
import org.infusedpvp.enchants.util.NumberUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "Chance to deal 2x damage while behind your opponent, 4x chance if sneaking behind your opponent.")
public class ExecuteEnchant extends InfusedEnchant {
  public ExecuteEnchant() {
    super("Execute", MaterialList.AXE_SWORD_RODS);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if(!(user instanceof Player) || !(target instanceof Player)) return;
    Player userPlayer = (Player) user;
    Player targetPlayer = (Player) target;

    double chance = (user.hasMetadata("luckyCharmExtraProcs") ? 1.5D : 1.0D) * enchantLevel;

    if (userPlayer.isSneaking()) {
      Vector c = target.getEyeLocation().toVector().subtract(user.getEyeLocation().toVector());
      Vector d = target.getEyeLocation().getDirection();
      double delta = c.dot(d);
      if (delta > 0.0D)
        chance *= 4.0D;
    }

    if (!RandomUtil.getChance(chance)) return;

    Vector attackerDirection = user.getLocation().getDirection();
    Vector victimDirection = target.getLocation().getDirection();
    boolean behind = (attackerDirection.dot(victimDirection) > 0.0D);
    if (!behind) return;

    double multiple = RandomUtil.getRandDouble(1.15D, 1.3D);
    if (EnchantmentAPI.itemHasEnchantment(targetPlayer.getInventory().getChestplate(), "Backbone")) {
      double backboneChance = (10 * EnchantmentAPI.getLevelOnEnchant(targetPlayer.getInventory().getChestplate(), "Backbone"));
      if (RandomUtil.getChance(backboneChance)) return;
    }

    double damage = event.getDamage() * multiple;
    event.setDamage(damage);

    user.getWorld().playSound(user.getLocation(), Sound.SUCCESSFUL_HIT, 1.0F, 0.0F);
    ParticleEffect.CRIT.display(target.getLocation(), 0.0F, 2.0F, 0.0F, 1.5F, 10);
    IndicatorUtil.sendToNearbyPlayers((Player)target, target.getLocation(), 12.0D, StringUtil.color("&C&l* EXECUTE [&7" + NumberUtil.round(damage, 2) + "&c&l] *"));
    EnchantDebug.logDamageIncrease((Player)user, damage, "Execute");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */