package org.infusedpvp.enchants.enchant.armor.helmets;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 2, expeditionEnchant = true, description = "Slowness and slow swinging with a chance to give buffed strength.")
public class DrunkEnchant extends InfusedEnchant implements Listener {
  private final Map<Player, Integer> drunkeds;
  
  public DrunkEnchant() {
    super("Drunk", MaterialList.HELMET);
    this.drunkeds = new HashMap<>();
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> this.drunkeds.forEach((player, level) -> {
            if (player.isOnline() && !player.isDead()) {
              PotionEffect currentStrength = player.getActivePotionEffects().stream().filter(potionEffect -> (potionEffect.getType().getId() == PotionEffectType.INCREASE_DAMAGE.getId())).findFirst().orElse(null);
              if (currentStrength == null || currentStrength.getAmplifier() < level || (currentStrength.getAmplifier() == level && currentStrength.getDuration() < 200))
                player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, Integer.MAX_VALUE, level), true); 
            } 
          })).runSyncTimer(100L, 200L);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    int[] info = getInfo(enchantLevel);
    player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, Integer.MAX_VALUE, info[0]), true);
    player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, Integer.MAX_VALUE, info[1]), true);
    player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, Integer.MAX_VALUE, info[2]), true);
    this.drunkeds.put(player, info[2]);
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    this.drunkeds.remove(player);
    if (player.hasPotionEffect(PotionEffectType.SLOW))
      player.removePotionEffect(PotionEffectType.SLOW); 
    if (player.hasPotionEffect(PotionEffectType.SLOW_DIGGING))
      player.removePotionEffect(PotionEffectType.SLOW_DIGGING); 
    if (player.hasPotionEffect(PotionEffectType.INCREASE_DAMAGE))
      player.removePotionEffect(PotionEffectType.INCREASE_DAMAGE); 
  }
  
  private int[] getInfo(int level) {
    switch (level) {
      case 1:
        return new int[] { 0, 0, 0 };
      case 2:
        return new int[] { 0, 0, 1 };
    } 
    return new int[] { 0, 0, 1 };
  }
  
  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    this.drunkeds.remove(event.getPlayer());
  }
  
  @EventHandler
  public void onKick(PlayerKickEvent event) {
    this.drunkeds.remove(event.getPlayer());
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onDeath(PlayerDeathEvent event) {
    this.drunkeds.remove(event.getEntity());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */