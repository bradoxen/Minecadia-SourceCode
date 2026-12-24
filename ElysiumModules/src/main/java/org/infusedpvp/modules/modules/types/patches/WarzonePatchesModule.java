package org.infusedpvp.modules.modules.types.patches;

import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.event.LandClaimEvent;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.utils.FactionUtils;
import org.infusedpvp.commons.utils.StringUtil;

@ModuleInfo(getInternalName = "WARZONE_PATCHES")
public class WarzonePatchesModule extends Module implements Listener {
  @EventHandler
  public void onBlockFall(EntityChangeBlockEvent event) {
    if (event.getEntityType() != EntityType.FALLING_BLOCK)
      return; 
    if (FactionUtils.getFactionAt(new FLocation(event.getBlock().getLocation())).isWarZone())
      event.setCancelled(true); 
  }
  
  @EventHandler
  public void onLiquidFlow(BlockFromToEvent event) {
    if (event.getToBlock().getLocation().getBlockZ() == event.getBlock().getLocation().getBlockZ() && event.getToBlock().getLocation().getBlockX() == event.getBlock().getLocation().getBlockX())
      return; 
    Location from = event.getBlock().getLocation();
    Location to = event.getToBlock().getLocation();
    if (!FactionUtils.getFactionAt(from).isWarZone() && FactionUtils.getFactionAt(to).isWarZone())
      event.setCancelled(true); 
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onClaim(LandClaimEvent event) {
    if (!event.getPlayer().isOp() && FactionUtils.getFaction(event.getPlayer()).isNormal()) {
      if(event.getLocation().getWorldName().equals("world"))
        return;

      if(event.getLocation().getWorldName().equals("world_flat"))
        return;

      event.getPlayer().sendMessage(StringUtil.color("&cYou cannot claim here."));
      event.setCancelled(true);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */