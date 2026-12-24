package org.infusedpvp.enchants.enchant.armor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.GenericAttributes;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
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

@EnchantInfo(maxLevel = 10, description = "When hit, you have a chance to spawn zombie hordes to distract and disorient your opponents.")
public class NecromancerEnchant extends InfusedEnchant implements Listener {
  private final Map<UUID, Cooldown> cooldowns;
  
  public NecromancerEnchant() {
    super("Necromancer", MaterialList.ARMOR);
    setInternalName("necromancerEnchant");
    this.cooldowns = new HashMap<>();
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity attacker, int enchantLevel, EntityDamageEvent event) {
    double chance = 0.05D * enchantLevel;
    if (!RandomUtil.getChance(chance))
      return; 
    if (user.hasMetadata("silence"))
      return; 
    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    this.cooldowns.put(user.getUniqueId(), new Cooldown(15L));
    for (int count = (enchantLevel < 5) ? RandomUtil.getRandInt(Math.min(2, enchantLevel), 4) : RandomUtil.getRandInt(3, ThreadLocalRandom.current().nextBoolean() ? 6 : 8), i = 0; i < count; i++) {
      Zombie zombie = user.getWorld().spawn(user.getLocation(), Zombie.class);
      zombie.setCustomName(ChatColor.RED + user.getName() + "'s Necro Zombie");
      zombie.setCustomNameVisible(true);
      ((EntityInsentient)((CraftEntity)zombie).getHandle()).getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(0.4D);
      zombie.setMaxHealth(2.0D);
      zombie.setHealth(zombie.getMaxHealth());
      zombie.setTarget(attacker);
      zombie.setMetadata("summoned_mob", new FixedMetadataValue(Enchants.getInstance(), true));
      zombie.setMetadata("necroOwner", new FixedMetadataValue(Enchants.getInstance(), user.getUniqueId().toString()));
      zombie.setMetadata("ALLOW_AI_MOB", new FixedMetadataValue(Enchants.getInstance(), this));
      RunnableBuilder.forPlugin(Enchants.getInstance()).with(zombie::remove).runSyncLater(200L);
    } 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onTarget(EntityTargetEvent event) {
    Entity entity = event.getEntity();
    if (!(entity instanceof Zombie) || !entity.hasMetadata("necroOwner"))
      return; 
    if (!(event.getTarget() instanceof Player))
      return; 
    Player target = (Player)event.getTarget();
    if (target.getUniqueId().toString().equals(entity.getMetadata("necroOwner").get(0).asString())) {
      event.setCancelled(true);
    } else {
      Player owner = Bukkit.getPlayer(UUID.fromString(entity.getMetadata("necroOwner").get(0).asString()));
      if (owner == null || !owner.isOnline())
        return; 
      if (FactionUtil.isAlly(owner, target))
        event.setCancelled(true); 
    } 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onDamageByEntity(EntityDamageByEntityEvent event) {
    if (event.getDamager().hasMetadata("necroOwner") && event.getEntity() instanceof Player) {
      Player owner = Bukkit.getPlayer(UUID.fromString(event.getDamager().getMetadata("necroOwner").get(0).asString()));
      if (owner != null && owner.getUniqueId().equals(event.getEntity().getUniqueId())) {
        event.setCancelled(true);
      } else {
        if (!(event.getEntity() instanceof Player))
          return; 
        if (owner == null || !owner.isOnline())
          return; 
        if (FactionUtil.isAlly(owner, (Player)event.getEntity()))
          event.setCancelled(true); 
      } 
    } else if (event.getEntity().hasMetadata("necroOwner") && event.getDamager() instanceof Player) {
      Player player = (Player)event.getDamager();
      Player owner2 = Bukkit.getPlayer(UUID.fromString(event.getEntity().getMetadata("necroOwner").get(0).asString()));
      if (owner2 != null && owner2.getUniqueId().equals(player.getUniqueId())) {
        event.setCancelled(true);
      } else {
        if (owner2 == null || !owner2.isOnline())
          return; 
        if (FactionUtil.isAlly(owner2, player)) {
          event.setCancelled(true);
        } else if (event.getEntity() instanceof Creature) {
          ((Creature)event.getEntity()).setTarget(player);
        } 
      } 
    } 
  }
  
  @EventHandler(priority = EventPriority.HIGH)
  public void onDeath(EntityDeathEvent event) {
    if (!(event.getEntity() instanceof Zombie) || !event.getEntity().hasMetadata("necroOwner"))
      return; 
    event.getDrops().clear();
    event.getEntity().remove();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */