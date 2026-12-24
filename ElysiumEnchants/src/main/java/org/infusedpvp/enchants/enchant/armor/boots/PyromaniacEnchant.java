package org.infusedpvp.enchants.enchant.armor.boots;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 6, description = "Heal +2 HP whilst on fire at a frequency depending on the level.")
public class PyromaniacEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Integer> maniacs = new HashMap<>();
  
  private int tickCounter = 0;
  
  public PyromaniacEnchant() {
    super("Pyromaniac", MaterialList.BOOTS);

    Bukkit.getScheduler().runTaskTimer(Enchants.getInstance(), () -> {
          this.tickCounter++;

          for (Map.Entry<UUID, Integer> entry : this.maniacs.entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());

            if (player == null || !player.isOnline())
              continue;

            int level = entry.getValue();

            if (player.getFireTicks() > 0 && shouldHeal(player, level)) {
              healPlayer(player);
            }
          }

          if (this.tickCounter >= 120) {
            this.tickCounter = 0;
          }
        }, 0L, 1L);
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    this.maniacs.put(player.getUniqueId(), enchantLevel);
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    this.maniacs.remove(player.getUniqueId());
  }
  
  public boolean shouldHeal(Player player, int enchantLevel) {
    int baseInterval = 120;

    int interval = baseInterval / enchantLevel;
    interval = Math.max(interval, 20);

    return (this.tickCounter % interval == 0);
  }
  
  private void healPlayer(Player player) {
    double newHealth = Math.min(player.getHealth() + 2.0D, player.getMaxHealth());
    player.setHealth(newHealth);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */