package org.infusedpvp.enchants.enchant.weapons.rods;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.infusedpvp.commons.cooldown.Cooldown;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.EntityUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 6, description = "A chance to pull a player towards you when you rod them.")
public class GrapplerEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Cooldown> cooldowns;
  
  public GrapplerEnchant() {
    super("Grappler", MaterialList.ROD);
    this.cooldowns = new HashMap<>();
  }
  
  public void applyFishEffect(LivingEntity user, LivingEntity target, int enchantLevel, PlayerFishEvent event) {
    if (!(target instanceof org.bukkit.entity.Player))
      return; 
    double chance = 5.0D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    EntityUtil.pullEntity(user, target, RandomUtil.getRandDouble(1.5D, 2.5D));
    this.cooldowns.put(user.getUniqueId(), new Cooldown(15L));
  }
  
  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    this.cooldowns.remove(event.getPlayer().getUniqueId());
  }
  
  @EventHandler
  public void onKick(PlayerKickEvent event) {
    this.cooldowns.remove(event.getPlayer().getUniqueId());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */