package org.infusedpvp.enchants.enchant.weapons.axes;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 5, description = "Chance to immobilize your enemy when they are hit.")
public class PetrifyEnchant extends InfusedEnchant {
  public PetrifyEnchant() {
    super("Petrify", MaterialList.AXE);
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof Player) || !(user instanceof Player))
      return;

    if (user.hasMetadata("silence"))
      return;

    double chance = (user.hasMetadata("luckyCharmExtraProcs") ? 0.425D : 0.375D) * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return;

    Player player;
    player = (Player)target;

    Player holder = (Player)user;

    if (player.hasMetadata("blindfoldStarItem"))
      player = holder; 
    if (!player.hasMetadata("freezeImmunity")) {
      if (holder == player) {
        player.sendMessage(Enchants.prefix("&c&l* {0} &7Has been reflected due to {1} Blindfold!", this.enchantName, target.getName()));
      } else {
        player.sendMessage(Enchants.prefix("&c&l* {0} &7You have been struck!", this.enchantName));
      } 
      player.setWalkSpeed(0.0F);
      Player finalPlayer = player;
      RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> finalPlayer.setWalkSpeed(0.2F)).runSyncLater(60L);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */