package org.infusedpvp.modules.modules.types;

import org.bukkit.Material;
import org.bukkit.PortalType;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCreatePortalEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerEditBookEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;

@ModuleInfo(getInternalName = "ANTI_CRASH")
public class AntiCrashModule extends Module implements Listener {
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onChat(PlayerCommandPreprocessEvent event) {
    Player player = event.getPlayer();
    String msg = event.getMessage().toLowerCase();
    if ((msg.startsWith("/mv") || msg.startsWith("/multiverse")) && !player.isOp()) {
      event.setCancelled(true);
      player.sendMessage(StringUtil.color("&b&lModules &8➼ &CThis command has been disabled."));
    } 
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
  public void onCommandTab(PlayerCommandPreprocessEvent event) {
    Player player = event.getPlayer();
    String msg = event.getMessage().toLowerCase();

    if ((msg.contains(":") || msg.contains(";")) && !player.hasPermission("infused.anticrash")) {
      event.setCancelled(true);
      player.sendMessage(StringUtil.color("&b&lModules &8➼ &CYou cannot have a colon in your command."));
    } 
  }
  
  @EventHandler
  public void onBookEdit(PlayerEditBookEvent event) {
    event.setCancelled(true);
    event.getPlayer().sendMessage("Editing books is disabled on this server.");
  }
  
  @EventHandler
  public void onInventoryClick(InventoryClickEvent event) {
    ItemStack currentItem = event.getCurrentItem();
    if (currentItem == null)
      return; 
    if (currentItem.getType() == Material.BOOK_AND_QUILL || currentItem.getType() == Material.WRITTEN_BOOK) {
      event.setCancelled(true);
      if (event.getWhoClicked() instanceof Player)
        event.getWhoClicked().sendMessage("Books are disabled on this server.");
    } 
  }
  
  @EventHandler
  public void onBookUse(PlayerInteractEvent event) {
    Player player = event.getPlayer();
    ItemStack hand = player.getItemInHand();
    if (hand == null || hand.getType() == Material.AIR)
      return; 
    if (hand.getType() == Material.BOOK_AND_QUILL) {
      event.setCancelled(true);
      player.setItemInHand(null);
      event.getPlayer().sendMessage(StringUtil.color("&b&lModules &8➼ &cYou cannot interact with books!"));
      PlayerUtils.playSound(player, Sound.CREEPER_HISS, 14.0F);
    } 
  }
  
  @EventHandler
  public void onBookSign(PlayerEditBookEvent event) {
    event.setCancelled(true);
    event.getPlayer().sendMessage(StringUtil.color("&b&lModules &8➼ &cYou cannot sign books!"));
    PlayerUtils.playSound(event.getPlayer(), Sound.CREEPER_HISS, 14.0F);
  }
  
  @EventHandler
  public void onEntityCreatePortal(EntityCreatePortalEvent event) {
    if (event.getPortalType() == PortalType.ENDER)
      event.setCancelled(true); 
  }
  
  @EventHandler
  public void onPlayerPortal(PlayerPortalEvent event) {
    if (event.getCause() == PlayerTeleportEvent.TeleportCause.END_PORTAL)
      event.setCancelled(true); 
  }
  
  @EventHandler
  public void onEntityCreatePortal1(EntityCreatePortalEvent event) {
    if (event.getPortalType() == PortalType.NETHER)
      event.setCancelled(true); 
  }
  
  @EventHandler
  public void onPlayerPortal1(PlayerPortalEvent event) {
    if (event.getCause() == PlayerTeleportEvent.TeleportCause.NETHER_PORTAL)
      event.setCancelled(true); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */