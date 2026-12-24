package org.infusedpvp.expeditions.struct.mobs.impl.tiersix.ability;

import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbility;
import org.infusedpvp.expeditions.struct.mobs.ability.ExpeditionMobAbilityType;

public class PearlSpewAbility extends ExpeditionMobAbility implements Listener {
  public PearlSpewAbility() {
    super(ExpeditionMobAbilityType.DEFENSE, 1, 8);
  }
  
  public String getName() {
    return "Pearl Spew";
  }
  
  public String getDescription() {
    return "Upon low health this mob will spew damaging ender pearls in every direction.";
  }
  
  public void execute(ExpeditionMob expeditionMob, Event event) {
    if (!(event instanceof EntityDamageByEntityEvent))
      return; 
    final EntityDamageByEntityEvent entityDamageByEntityEvent = (EntityDamageByEntityEvent)event;
    if (!(entityDamageByEntityEvent.getDamager() instanceof org.bukkit.entity.Player))
      return; 
    final ItemBuilder item = new ItemBuilder(Material.ENDER_PEARL);
    entityDamageByEntityEvent.getEntity().setMetadata("corruptWandererAbility", new FixedMetadataValue(ExpeditionPlugin.getInstance(), true));
    new BukkitRunnable() {
        int times = 0;
        
        public void run() {
          if (this.times < 4) {
            for (int i = 0; i < 4; i++) {
              Item item1 = entityDamageByEntityEvent.getEntity().getLocation().getWorld().dropItemNaturally(entityDamageByEntityEvent.getEntity().getLocation().clone().add(RandomUtil.getRandDouble(-1.0D, 1.0D), 0.0D, RandomUtil.getRandDouble(-1.0D, 1.0D)), item);
              Vector velocity = item1.getVelocity();
              velocity.setY(0.15D);
              item1.setVelocity(velocity);
              item1.setPickupDelay(Integer.MAX_VALUE);
              RunnableBuilder.bind(item1::remove).runAsyncLater(60L);
            } 
            this.times++;
          } else {
            cancel();
            entityDamageByEntityEvent.getEntity().removeMetadata("corruptWandererAbility", ExpeditionPlugin.getInstance());
          } 
        }
      }.runTaskTimer(ExpeditionPlugin.getInstance(), 0L, 20L);
  }
  
  @EventHandler
  public void onDamage(EntityDamageEvent event) {
    if (event.getEntity().hasMetadata("corruptWandererAbility"))
      event.setDamage(event.getDamage() * 0.75D); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */