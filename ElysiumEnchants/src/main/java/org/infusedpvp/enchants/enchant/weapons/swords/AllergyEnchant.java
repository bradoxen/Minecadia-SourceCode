package org.infusedpvp.enchants.enchant.weapons.swords;

import com.rit.sucy.EnchantmentAPI;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 6, description = "Chance to delete your opponents health boost hearts for a short period of time.")
public class AllergyEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Cooldown> cooldowns;
  
  public AllergyEnchant() {
    super("Allergy", MaterialList.WEAPONS);
    this.cooldowns = new HashMap<>();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof Player) || !(user instanceof Player))
      return; 
    double chance = enchantLevel * 0.2D;
    if (!RandomUtil.getChance(chance))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    sendMessage(user, "&f{0} &7has stolen &f{1} health boost hearts!", user.getName(), target.getName());
    target.removePotionEffect(PotionEffectType.HEALTH_BOOST);
    RunnableBuilder.bind(() -> {
          reactivateHealthBoost((Player)target);
          target.sendMessage(Enchants.prefix("You have regained your health boost hearts!"));
          target.setHealth(user.getMaxHealth());
        }).runSyncLater(enchantLevel * 10L);
    this.cooldowns.put(user.getUniqueId(), new Cooldown(300L));
  }
  
  public void reactivateHealthBoost(Player smited) {
    int healthBoostLevel = 0;
    for (ItemStack item : smited.getInventory().getArmorContents()) {
      if (EnchantmentAPI.itemHasEnchantment(item, "Godly Health Boost")) {
        int level = EnchantmentAPI.getLevelOnEnchant(item, "Godly Health Boost");
        if (level > healthBoostLevel)
          healthBoostLevel = level; 
        EnchantmentAPI.getEnchantment("Godly Health Boost").applyEquipEffect(smited, level);
      } 
      if (!EnchantmentAPI.itemHasEnchantment(item, "Godly Health Boost") && 
        EnchantmentAPI.itemHasEnchantment(item, "Health Boost")) {
        int level = EnchantmentAPI.getLevelOnEnchant(item, "Health Boost");
        if (level > healthBoostLevel)
          healthBoostLevel = level; 
        EnchantmentAPI.getEnchantment("Health Boost").applyEquipEffect(smited, level);
      } 
      if (healthBoostLevel == Integer.MAX_VALUE)
        break; 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */