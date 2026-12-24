package org.infusedpvp.modules.modules.types;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;

@ModuleInfo(getInternalName = "FOOD_INCREASE")
public class FoodIncreaseModule extends Module implements Listener {
  @EventHandler
  public void onConsume(PlayerItemConsumeEvent event) {
    if (event.getItem().getType().equals(Material.POTION) || event.getItem().getType().equals(Material.MILK_BUCKET))
      return; 
    Player player = event.getPlayer();
    player.setFoodLevel(20);
  }
  
  @EventHandler
  public void onPlayerStarvation(EntityDamageEvent event) {
    if (event.getEntity() instanceof Player && event.getCause() == EntityDamageEvent.DamageCause.STARVATION)
      event.setCancelled(true); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */