package org.infusedpvp.modules.modules.types.patches;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.utils.FactionUtils;

public class CannonPatchesModule extends Module implements Listener {
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onBlow(EntityExplodeEvent e) {
    if (e.getEntity().getLocation().getBlock().isLiquid())
      return; 
    if (e.getEntityType() != EntityType.PRIMED_TNT)
      return; 
    TNTPrimed tntPrimed = (TNTPrimed)e.getEntity();
    if (tntPrimed.getSourceLoc() == null)
      return; 
    if (FactionUtils.getFactionAt(tntPrimed.getSourceLoc()).isWilderness())
      return; 
    String at = FactionUtils.getFactionID(e.getLocation());
    if (at.equals(FactionUtils.getFactionID(tntPrimed.getSourceLoc()))) {
      e.setCancelled(true);
      e.blockList().clear();
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */