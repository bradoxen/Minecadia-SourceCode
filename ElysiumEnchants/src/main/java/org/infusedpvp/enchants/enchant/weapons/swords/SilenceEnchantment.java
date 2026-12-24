package org.infusedpvp.enchants.enchant.weapons.swords;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.enchant.armor.MirrorEnchant;
import org.infusedpvp.enchants.util.IndicatorUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, expeditionEnchant = true, description = "Chance to stop activation of your enemy's custom enchants.")
public class SilenceEnchantment extends InfusedEnchant {
  private final Map<UUID, Cooldown> cooldowns;
  
  public SilenceEnchantment() {
    super("Silence", MaterialList.SWORD_RODS);
    setInternalName("silenceEnchant");
    this.cooldowns = new HashMap<>();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if(!(user instanceof Player) || !(target instanceof Player)) return;

    Player toEffect;

    if (user.hasMetadata("silence"))
      return; 
    Player attacked = (Player)target;
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    double chance = enchantLevel * 0.5D;
    if (!RandomUtil.getChance(chance))
      return; 
    if (target.hasMetadata("diablo"))
      return; 
    if (MirrorEnchant.isMirroring(attacked)) {
      toEffect = (Player)user;
    } else {
      toEffect = attacked;
    } 
    toEffect.setMetadata("silence", new FixedMetadataValue(Enchants.getInstance(), true));
    toEffect.sendMessage(Enchants.prefix("&c&l* {0} &7You have been silenced!", this.enchantName));
    toEffect.getNearbyEntities(16.0D, 16.0D, 16.0D).stream().filter(entity -> entity instanceof Player).map(Player.class::cast).forEach(player -> player.sendMessage(Enchants.prefix("&c&l* {0} &7" + target.getName() + " has been silenced!", this.enchantName)));
    IndicatorUtil.sendToNearbyPlayers(toEffect, target.getLocation(), 10.0D, "&5&l* SILENCED [&7" + target.getName() + "&5&L] *");
    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(8, 14)));
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> target.removeMetadata("silence", Enchants.getInstance())).runSyncLater(enchantLevel * 20L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */