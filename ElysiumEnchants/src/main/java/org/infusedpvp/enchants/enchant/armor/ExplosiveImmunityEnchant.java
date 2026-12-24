package org.infusedpvp.enchants.enchant.armor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 3, description = "Wearer gains immunity to explosions with a chance to regain health.")
public class ExplosiveImmunityEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Integer> immune;
  
  public ExplosiveImmunityEnchant() {
    super("Explosive Immunity", MaterialList.HELMET_CHEST_LEGS);
    this.immune = new HashMap<>();
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    this.immune.put(player.getUniqueId(), enchantLevel);
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    this.immune.remove(player.getUniqueId());
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onDamage(EntityDamageEvent event) {
    if (!(event.getEntity() instanceof Player)) return;

    if (!event.getCause().name().endsWith("EXPLOSION")) return;

    Player player = (Player) event.getEntity();

    int level = this.immune.getOrDefault(player.getUniqueId(), -1);
    if (level == -1) return;

    double chance = 10.0D * level;

    if (!RandomUtil.getChance(chance)) return;

    event.setCancelled(true);
    double healAmount = Math.min(event.getDamage() * level / 2.0D, RandomUtil.getRandDouble(6.0D, 8.0D));
    player.setHealth(Math.min(player.getHealth() + healAmount, player.getMaxHealth()));
  }
  
  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    this.immune.remove(event.getPlayer().getUniqueId());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */