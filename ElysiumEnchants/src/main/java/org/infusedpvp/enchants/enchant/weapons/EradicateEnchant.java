package org.infusedpvp.enchants.enchant.weapons;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.v1_8_R3.EntityLiving;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftLivingEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "When you get a critical hit, there is a chance to deal 1.65x damage.")
public class EradicateEnchant extends InfusedEnchant implements Listener {
  public Map<UUID, Cooldown> cooldowns;
  
  public EradicateEnchant() {
    super("Eradicate", MaterialList.MELEE_WEAPONS);
    setInternalName("eradicateEnchant");
    this.cooldowns = new HashMap<>();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof Player) || !(user instanceof Player))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    Player player = (Player)user;
    EntityLiving entityLiving = ((CraftLivingEntity)user).getHandle();
    boolean crit = (player.getFallDistance() > 0.0F && !player.isOnGround() && !entityLiving.k_() && !entityLiving.V() && !player.hasPotionEffect(PotionEffectType.BLINDNESS) && player.getVehicle() == null && event.getDamage() > 0.0D);
    if (crit) {
      Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
      if (cooldown != null && !cooldown.isOver())
        return; 
      double chance = (user.hasMetadata("luckyCharmExtraProcs") ? 4.0D : 3.3D) * enchantLevel;
      if (!RandomUtil.getChance(chance))
        return; 
      double damage = event.getDamage() * RandomUtil.getRandDouble(1.3D, 1.5D);
      event.setDamage(damage);
      target.sendMessage(Enchants.prefix("&c&l* {0} &7You have been struck!", this.enchantName));
      player.playSound(user.getLocation(), Sound.ANVIL_LAND, 1.0F, 1.0F);
      ParticleEffect.CRIT.display(target.getLocation(), 0.0F, 2.0F, 0.0F, 1.5F, 30);
      this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(3, 7)));
      EnchantDebug.logDamageIncrease((Player)user, damage, "Eradicate");
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */