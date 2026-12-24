package org.infusedpvp.enchants.enchant.armor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.cooldown.Cooldown;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 8, description = "Chance to spawn wolf allies when you take damage.")
public class WolvesEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Cooldown> cooldowns = new HashMap<>();
  
  public WolvesEnchant() {
    super("Wolves", MaterialList.ARMOR);
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    if (!(attacker instanceof Player))
      return; 
    double chance = 0.05D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    this.cooldowns.put(user.getUniqueId(), new Cooldown(15L));
    int count = (enchantLevel < 5) ? RandomUtil.getRandInt(Math.min(2, enchantLevel), 4) : RandomUtil.getRandInt(3, 5);
    for (int i = 0; i < count; i++) {
      Wolf wolf = user.getWorld().spawn(user.getLocation(), Wolf.class);
      wolf.setCustomName(ChatColor.RED + user.getName() + "'s Wolf");
      wolf.setCustomNameVisible(true);
      wolf.setMaxHealth(20.0D);
      wolf.setHealth(wolf.getMaxHealth());
      wolf.setTarget(attacker);
      wolf.setMetadata("summoned_mob", new FixedMetadataValue(Enchants.getInstance(), true));
      wolf.setMetadata("wolfOwner", new FixedMetadataValue(Enchants.getInstance(), user.getUniqueId().toString()));
      wolf.setMetadata("ALLOW_AI_MOB", new FixedMetadataValue(Enchants.getInstance(), this));
      RunnableBuilder.forPlugin(Enchants.getInstance()).with(wolf::remove).runSyncLater(200L);
    } 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onTarget(EntityTargetEvent event) {
    Entity entity = event.getEntity();
    if (!(entity instanceof Wolf) || !entity.hasMetadata("wolfOwner"))
      return; 
    if (!(event.getTarget() instanceof Player))
      return; 
    Player target = (Player)event.getTarget();
    if (target.getUniqueId().toString().equals(entity.getMetadata("wolfOwner").get(0).asString())) {
      event.setCancelled(true);
    } else {
      Player owner = Bukkit.getPlayer(UUID.fromString(entity.getMetadata("wolfOwner").get(0).asString()));
      if (owner == null || !owner.isOnline())
        return; 
      if (FactionUtil.isAlly(owner, target))
        event.setCancelled(true); 
    } 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onDamageByEntity(EntityDamageByEntityEvent event) {
    if (event.getDamager().hasMetadata("wolfOwner") && event.getEntity() instanceof Player) {
      Player owner = Bukkit.getPlayer(UUID.fromString(event.getDamager().getMetadata("wolfOwner").get(0).asString()));
      if (owner != null && owner.getUniqueId().equals(event.getEntity().getUniqueId())) {
        event.setCancelled(true);
      } else {
        if (owner == null || !owner.isOnline())
          return; 
        if (FactionUtil.isAlly(owner, (Player)event.getEntity()))
          event.setCancelled(true); 
      } 
    } else if (event.getEntity().hasMetadata("wolfOwner") && event.getDamager() instanceof Player) {
      Player player = (Player)event.getDamager();
      Player owner2 = Bukkit.getPlayer(UUID.fromString(event.getEntity().getMetadata("wolfOwner").get(0).asString()));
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
    if (!(event.getEntity() instanceof Wolf) || !event.getEntity().hasMetadata("wolfOwner"))
      return; 
    event.getDrops().clear();
    event.getEntity().remove();
  }
  
  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    this.cooldowns.remove(event.getPlayer().getUniqueId());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */