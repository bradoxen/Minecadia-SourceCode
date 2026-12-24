package org.infusedpvp.lootbags.listeners;

import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.noties.NotificationFeature;
import org.infusedpvp.features.types.noties.data.NotificationType;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.battle.BattleInfo;
import org.infusedpvp.lootbags.events.HypeBoxFinishEvent;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.modules.utils.ItemUtil;

public class HyperBoxListener implements Listener {
  private final LootBagPlugin plugin;
  
  public HyperBoxListener(LootBagPlugin plugin) {
    this.plugin = plugin;
  }
  
  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    this.plugin.getHypeManager().removePlayer(event.getPlayer());
  }
  
  @EventHandler
  public void onQuit(PlayerDeathEvent event) {
    this.plugin.getHypeManager().removePlayer(event.getEntity());
  }
  
  @EventHandler
  public void onKick(PlayerKickEvent event) {
    this.plugin.getHypeManager().removePlayer(event.getPlayer());
  }
  
  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onCommand(PlayerCommandPreprocessEvent event) {
    if (this.plugin.getHypeManager().getOpeningHypeBoxes().contains(event.getPlayer().getUniqueId())) {
      event.setMessage("");
      event.setCancelled(true);
    } 
  }
  
  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onCommand(AsyncPlayerChatEvent event) {
    if (this.plugin.getHypeManager().getOpeningHypeBoxes().contains(event.getPlayer().getUniqueId()))
      event.setCancelled(true); 
  }
  
  @EventHandler
  public void onHypeOpen(HypeBoxFinishEvent event) {
    Player player = event.getPlayer();
    this.plugin.getHypeManager().removePlayer(event.getPlayer());
    this.plugin.getHypeManager().getActiveHypeBoxes().remove(event.getHypeBox());
    Reward item = event.getItem();
    for (Player all : Bukkit.getOnlinePlayers()) {
      if (FeatureManager.getInstance().getByClass(NotificationFeature.class).isDisabledFor(all, NotificationType.HYPEBOX))
        continue; 
      all.sendMessage(StringUtil.color("&c&lH&E&LY&A&LP&B&LE&D&LB&C&LO&E&LX &8⤖ &r" + player.getDisplayName() + " &fopened a &r" + event.getHypeBox().getLootBag().getDisplayName() + "&f and received " + ItemUtil.getDisplayName(item.getItemStack().clone()) + "&f! &a&lW &for &c&lL&f?"));
    } 
    item.handleGive(player);
    this.plugin.getHypeManager().createHypeChat();
  }
  
  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onGlitch(PlayerTeleportEvent event) {
    if (this.plugin.getHypeManager().getOpeningHypeBoxes().contains(event.getPlayer().getUniqueId()))
      event.setCancelled(true); 
  }
  
  @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
  public void onInteract(PlayerInteractEvent event) {
    if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK) && event.getClickedBlock() != null && event.getClickedBlock().getType().name().contains("CHEST") && this.plugin.getHypeManager().getOpeningHypeBoxes().contains(event.getPlayer().getUniqueId()))
      event.setCancelled(true); 
  }
  
  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onOpen(InventoryOpenEvent event) {
    Player player = (Player)event.getPlayer();
    UUID playerUUID = player.getUniqueId();
    if (this.plugin.getHypeManager().getOpeningHypeBoxes().contains(playerUUID)) {
      if (event.getView().getTopInventory().getTitle() != null && 
        event.getView().getTopInventory().getTitle().contains(StringUtil.color("&8 - Hype Box")))
        return; 
      event.setCancelled(true);
      return;
    } 
    BattleInfo battleInfo = null;
    for (BattleInfo battleLoop : LootBagPlugin.getInstance().getBattleManager().getActiveBattles()) {
      if ((battleLoop.getPlayerOne() != null && battleLoop.getPlayerOne().getPlayer() != null && battleLoop.getPlayerOne().getPlayer().getName().equals(player.getName())) || (
        battleLoop.getPlayerTwo() != null && battleLoop.getPlayerTwo().getPlayer() != null && battleLoop.getPlayerTwo().getPlayer().getName().equals(player.getName()))) {
        battleInfo = battleLoop;
        break;
      } 
    } 
    if (battleInfo != null) {
      if (event.getView().getTopInventory().getTitle() != null && 
        event.getView().getTopInventory().getTitle().contains(StringUtil.color("&8 - Hype Box Battle")))
        return; 
      event.setCancelled(true);
    } 
  }
  
  @EventHandler
  public void onInventoryClick1(InventoryClickEvent event) {
    if (event.getInventory().getHolder() instanceof org.infusedpvp.lootbags.battle.BattleMenu)
      event.setCancelled(true); 
  }
  
  @EventHandler
  public void onInventoryDrag(InventoryDragEvent event) {
    if (event.getInventory().getHolder() instanceof org.infusedpvp.lootbags.battle.BattleMenu)
      event.setCancelled(true); 
  }
  
  @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
  public void onHypeChat(AsyncPlayerChatEvent event) {
    if (this.plugin.getHypeManager().getHypeChatTask() != null) {
      Player player = event.getPlayer();
      String message = event.getMessage().toUpperCase();
      if (message.equalsIgnoreCase("W") || message.equalsIgnoreCase("L")) {
        if (this.plugin.getHypeManager().getHypeChatTask().getRedeemed().contains(player.getUniqueId()))
          return; 
        this.plugin.getHypeManager().getHypeChatTask().getRedeemed().add(player.getUniqueId());
        Bukkit.getScheduler().runTask(LootBagPlugin.getInstance(), () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "gold give " + player.getName() + " 5"));
      } 
    } 
  }
  
  @EventHandler
  public void onInventoryClick(InventoryClickEvent event) {
    Player player = (Player)event.getWhoClicked();
    Bukkit.getScheduler().runTaskLater(LootBagPlugin.getInstance(), player::updateInventory, 1L);
  }
  
  @EventHandler
  public void onInventoryClose(InventoryCloseEvent event) {
    Player player = (Player)event.getPlayer();
    Bukkit.getScheduler().runTaskLater(LootBagPlugin.getInstance(), player::updateInventory, 1L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */