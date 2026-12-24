package org.infusedpvp.enchants.enchant.weapons.swords;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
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
import org.infusedpvp.enchants.item.souls.SoulGem;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "Active soul Enchantment. Chance to block your opponent's active pets for a limited time. ")
public class LockdownEnchant extends InfusedEnchant {
  private final Map<UUID, Cooldown> cooldowns;
  
  public LockdownEnchant() {
    super("Lockdown", MaterialList.SWORD);
    this.cooldowns = new HashMap<>();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof Player) || !(user instanceof Player))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    double chance = user.hasMetadata("luckyCharmExtraProcs") ? 0.75D : 0.5D;
    if (!RandomUtil.getChance(chance))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    if (!SoulGem.isSoulMode((Player)user))
      return; 
    if (!SoulGem.updateSoulGem((Player)user, RandomUtil.getRandInt(300, 500), true, "Lockdown"))
      return; 
    double duration = enchantLevel * 2.5D;
    target.setMetadata("lockdowned", new FixedMetadataValue(Enchants.getInstance(), enchantLevel));
    target.sendMessage(Enchants.prefix("&c&l* {0} &7You have been lockdowned!", this.enchantName));
    target.getNearbyEntities(16.0D, 16.0D, 16.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).forEach(player -> player.sendMessage(Enchants.prefix("&c&l* {0} &7" + target.getName() + " has been lockdowned!", this.enchantName)));
    RunnableBuilder.bind(() -> target.removeMetadata("lockdowned", Enchants.getInstance())).runSyncLater((long)(duration * 20.0D));
    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(80, 120)));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */