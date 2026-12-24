package org.infusedpvp.kits.vkit.listener;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.kits.vkit.VKitAbility;
import org.infusedpvp.kits.vkit.manager.AbilityManager;

public class VKitListener implements Listener {
  private final AbilityManager abilityManager;
  
  public VKitListener(AbilityManager abilityManager) {
    this.abilityManager = abilityManager;
  }
  
  @EventHandler
  public void onInteract(PlayerInteractEvent event) {
    Player player = event.getPlayer();
    ItemStack itemStack = event.getItem();
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return; 
    if (!MaterialList.WEAPONS.hasMaterial(itemStack.getType()))
      return; 
    VKitAbility vKitAbility = this.abilityManager.getVKitFromItem(itemStack);
    if (vKitAbility == null)
      return; 
    if (!player.isSneaking())
      return; 
    Action action = event.getAction();
    switch (action) {
      case LEFT_CLICK_AIR:
      case LEFT_CLICK_BLOCK:
        vKitAbility.activate(player);
    }
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */