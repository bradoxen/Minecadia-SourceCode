package org.infusedpvp.enchants.enchant.weapons.swords;

import com.rit.sucy.EnchantmentAPI;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Chance to deal a delayed hit and spin your opponent around.")
public class SpinfulTrickshotEnchant extends InfusedEnchant {
  public Map<UUID, Cooldown> cooldowns;
  
  public SpinfulTrickshotEnchant() {
    super("Spinful Trickshot", MaterialList.MELEE_WEAPONS);
    this.cooldowns = new HashMap<>();
  }
  
  public boolean canEnchantOnto(ItemStack item) {
    return (super.canEnchantOnto(item) && EnchantmentAPI.itemHasEnchantment(item, "Trickshot") && EnchantmentAPI.getEnchantments(item).getOrDefault(EnchantType.TRICKSHOT.getEnchant(), -1) >= 5);
  }
  
  public InfusedEnchant getRequirement() {
    return EnchantType.TRICKSHOT.getEnchant();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    double chance = 0.3D * enchantLevel;
    if (user.hasMetadata("silence"))
      return; 
    if (!RandomUtil.getChance(chance))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(20, 60)));
    target.sendMessage(Enchants.prefix("&c&l* {0} &7You have been spinful trickshotted!", this.enchantName));
    Location location = target.getLocation();
    location.setYaw(location.getYaw() + 180.0F);
    target.teleport(location);
    double damage = event.getDamage();
    if (damage == 0.0D)
      damage = event.getDamage(EntityDamageEvent.DamageModifier.BASE); 
    double finalDamage = damage;
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> target.damage(Math.min(8.0D, finalDamage), user)).runSyncLater((RandomUtil.getRandInt(10, 20) - enchantLevel));
    if(user instanceof Player)
    EnchantDebug.logDamageIncrease((Player)user, finalDamage, "Spinful Trickshot");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */