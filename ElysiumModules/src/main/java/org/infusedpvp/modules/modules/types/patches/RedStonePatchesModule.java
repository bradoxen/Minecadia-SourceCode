package org.infusedpvp.modules.modules.types.patches;

import com.google.common.collect.Lists;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.Dispenser;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;

@ModuleInfo(getInternalName = "REDSTONE_PATCHES")
public class RedStonePatchesModule extends Module implements Listener {
  private static final List<Material> BUTTON_TYPES = Lists.newArrayList(Material.STONE_BUTTON, Material.WOOD_BUTTON, Material.LEVER);
  
  private final Map<Block, Cooldown> buttonCoolDown = new HashMap<>();
  
  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onInteract(PlayerInteractEvent event) {
    if (event.getAction() != Action.RIGHT_CLICK_BLOCK)
      return; 
    if (event.getClickedBlock() == null)
      return; 
    Block block = event.getClickedBlock();
    Player player = event.getPlayer();
    if (player.getWorld().getName().contains("arcade"))
      return; 
    if (!LocUtil.canBreak(player, block.getLocation()))
      return; 
    if (!BUTTON_TYPES.contains(block.getType()))
      return; 
    Cooldown cooldown = this.buttonCoolDown.get(block);
    if (cooldown != null && !cooldown.isOver()) {
      PlayerUtils.playSound(player, Sound.NOTE_PLING, 0.75F);
      player.sendMessage(StringUtil.color("&b&lModules &8➼ &cYou cannot interact with this for another &l" + cooldown.getRemainingTime() + "ms&c."));
      event.setCancelled(true);
      return;
    } 
    this.buttonCoolDown.put(block, new Cooldown(5L));
  }
  
  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onDispenserExplode(EntityExplodeEvent event) {
    for (Block block : event.blockList()) {
      if (block.getType() != Material.DISPENSER)
        continue; 
      Dispenser dispenser = (Dispenser)block.getState();
      for (int z = 0; z < 9; z++) {
        if (dispenser.getInventory().getItem(z) != null && dispenser.getInventory().getItem(z).getType().equals(Material.TNT))
          dispenser.getInventory().setItem(z, null); 
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */