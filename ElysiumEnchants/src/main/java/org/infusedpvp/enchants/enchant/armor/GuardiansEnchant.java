package org.infusedpvp.enchants.enchant.armor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 10, description = "Chance to spawn iron golems to assist you and watch over you.")
public class GuardiansEnchant extends InfusedEnchant implements Listener {
  public Map<UUID, Cooldown> cooldowns;
  
  public GuardiansEnchant() {
    super("Guardians", MaterialList.ARMOR);
    this.cooldowns = new HashMap<>();
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (!(attacker instanceof Player))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    double chance = 0.045D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    this.cooldowns.put(user.getUniqueId(), new Cooldown(15L));
    for (int count = (enchantLevel < 5) ? RandomUtil.getRandInt(Math.min(2, enchantLevel), 4) : RandomUtil.getRandInt(3, ThreadLocalRandom.current().nextBoolean() ? 6 : 8), i = 0; i < count; i++) {
      IronGolem ironGolem = user.getWorld().spawn(user.getLocation(), IronGolem.class);
      ironGolem.setCustomName(ChatColor.RED + user.getName() + "'s Guardian");
      ironGolem.setCustomNameVisible(true);
      ironGolem.setMaxHealth(40.0D);
      ironGolem.setHealth(ironGolem.getMaxHealth());
      ironGolem.setTarget(attacker);
      ironGolem.setMetadata("summoned_mob", new FixedMetadataValue(Enchants.getInstance(), true));
      ironGolem.setMetadata("guardianOwner", new FixedMetadataValue(Enchants.getInstance(), user.getUniqueId().toString()));
      ironGolem.setMetadata("ALLOW_AI_MOB", new FixedMetadataValue(Enchants.getInstance(), this));
      RunnableBuilder.forPlugin(Enchants.getInstance()).with(ironGolem::remove).runSyncLater(200L);
    } 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onTarget(EntityTargetEvent event) {
    Entity entity = event.getEntity();
    if (!(entity instanceof IronGolem) || !entity.hasMetadata("guardianOwner"))
      return; 
    if (!(event.getTarget() instanceof Player))
      return; 
    Player target = (Player)event.getTarget();
    if (target.getUniqueId().toString().equals(entity.getMetadata("guardianOwner").get(0).asString())) {
      event.setCancelled(true);
    } else {
      Player owner = Bukkit.getPlayer(UUID.fromString(entity.getMetadata("guardianOwner").get(0).asString()));
      if (owner == null || !owner.isOnline())
        return; 
      if (FactionUtil.isAlly(owner, target))
        event.setCancelled(true); 
    } 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onDamageByEntity(EntityDamageByEntityEvent event) {
    if (event.getDamager().hasMetadata("guardianOwner") && event.getEntity() instanceof Player) {
      Player owner = Bukkit.getPlayer(UUID.fromString(event.getDamager().getMetadata("guardianOwner").get(0).asString()));
      if (owner != null && owner.getUniqueId().equals(event.getEntity().getUniqueId())) {
        event.setCancelled(true);
      } else {
        if (owner == null || !owner.isOnline())
          return; 
        if (FactionUtil.isAlly(owner, (Player)event.getEntity()))
          event.setCancelled(true); 
      } 
    } else if (event.getEntity().hasMetadata("guardianOwner") && event.getDamager() instanceof Player) {
      Player player = (Player)event.getDamager();
      Player owner2 = Bukkit.getPlayer(UUID.fromString(event.getEntity().getMetadata("guardianOwner").get(0).asString()));
      if (owner2 != null && owner2.getUniqueId().equals(player.getUniqueId())) {
        event.setCancelled(true);
      } else {
        if (owner2 == null || !owner2.isOnline())
          return; 
        if (FactionUtil.isAlly(owner2, player)) {
          event.setCancelled(true);
        } else {
          ((Creature)event.getEntity()).setTarget(player);
        } 
      } 
    } 
  }
  
  @EventHandler(priority = EventPriority.HIGH)
  public void onDeath(EntityDeathEvent event) {
    if (!(event.getEntity() instanceof IronGolem) || !event.getEntity().hasMetadata("guardianOwner"))
      return; 
    event.getDrops().clear();
    event.getEntity().remove();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */