package org.infusedpvp.enchants.enchant.armor.helmets;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EnchantDebug;
import org.infusedpvp.enchants.struct.Rarity;
import org.infusedpvp.enchants.util.IndicatorUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 6, expeditionEnchant = true, description = "Once an enemy is inflicted with this mark, all incoming damage is increased by 2x for up to 4 seconds.")
public class CursedMarkEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Cooldown> cooldowns;
  
  public CursedMarkEnchant() {
    super("Cursed Mark", MaterialList.HELMET);
    setInternalName("cursedMark");
    this.cooldowns = new HashMap<>();
  }
  
  public void applyEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageByEntityEvent event) {
    if (!(target instanceof Player))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    double chance = 0.25D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    if (target.hasMetadata("cursedMark"))
      return; 
    target.setMetadata("cursedMark", new FixedMetadataValue(Enchants.getInstance(), true));
    RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> {
          if (target.hasMetadata("cursedMark"))
            target.removeMetadata("cursedMark", Enchants.getInstance());
        }).runSyncLater((enchantLevel / 2) * 20L);
    user.sendMessage(Enchants.prefix("You have marked &c{0} &7with the {1}Cursed Mark&7!", target.getName(), Rarity.CURSED.getColor()));
    target.sendMessage(Enchants.prefix("You have received the {0}Cursed Mark &7from &c{1}&7! Be careful, all damage received will be multiplied by &c2.0&7!", Rarity.CURSED.getColor(), user.getName()));
    IndicatorUtil.sendToNearbyPlayers((Player)target, target.getLocation(), 10.0D, "&4&lCursed Mark &7[" + target.getName() + " - 2x DMG]");
    this.cooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(240, 300)));
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
  public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
    if (!(event.getEntity() instanceof Player))
      return; 
    Player player = (Player)event.getEntity();
    if (!player.hasMetadata("cursedMark"))
      return; 
    event.setDamage(event.getDamage() * 1.5D);
    EnchantDebug.logDamageTaken((Player)event.getEntity(), event.getDamage(), "Cursed Mark (Took More Damage)");
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */