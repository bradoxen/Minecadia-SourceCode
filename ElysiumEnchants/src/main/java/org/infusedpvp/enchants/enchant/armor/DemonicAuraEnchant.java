package org.infusedpvp.enchants.enchant.armor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, expeditionEnchant = true, description = "Chance of giving your attacker the wither effect.")
public class DemonicAuraEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Cooldown> cooldowns;
  
  public DemonicAuraEnchant() {
    super("Demonic Aura", MaterialList.ARMOR);
    setInternalName("demonicAuraEnchant");
    this.cooldowns = new HashMap<>();
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    double chance = 1.0D * enchantLevel;
    if (!RandomUtil.getChance(chance)) return;
    if (user.hasMetadata("silence")) return;

    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());

    if (cooldown != null && !cooldown.isOver()) return;

    if(!(attacker instanceof Player)) return;

    int time = 20 * RandomUtil.getRandInt(1, 3) * enchantLevel;
    Player player = (Player)attacker;
    player.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, time, Math.max(3, enchantLevel - 1)), true);
    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(12, 20)));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */