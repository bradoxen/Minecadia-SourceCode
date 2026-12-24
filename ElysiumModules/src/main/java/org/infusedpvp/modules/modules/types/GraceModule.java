package org.infusedpvp.modules.modules.types;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.ModulesPlugin;

@ModuleInfo(getInternalName = "GRACE")
public class GraceModule extends Module implements Listener {
  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onExplode(EntityExplodeEvent event) {
    if (event.getLocation().getWorld().getName().toLowerCase().contains("voyage"))
      return; 
    if (ModulesPlugin.getInstance().getConfig().getBoolean("grace.toggled"))
      event.setCancelled(true); 
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onCreeperPlace(PlayerInteractEvent event) {
    ItemStack item = event.getItem();
    if (!event.hasBlock() || !event.hasItem())
      return; 
    if (event.getAction() != Action.RIGHT_CLICK_BLOCK)
      return; 
    if (!ModulesPlugin.getInstance().getConfig().getBoolean("grace.toggled"))
      return; 
    if (item.getType() != Material.MONSTER_EGG)
      return; 
    if (item.getDurability() != 50)
      return; 
    event.getPlayer().sendMessage(ModulesPlugin.prefix("&cYou cannot place creepers whilst the server is in grace mode."));
    event.setCancelled(true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */