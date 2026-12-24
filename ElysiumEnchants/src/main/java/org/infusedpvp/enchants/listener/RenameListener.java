package org.infusedpvp.enchants.listener;

import org.bukkit.EntityEffect;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.scroll.RenameScroll;
import org.infusedpvp.enchants.util.ItemNames;
import org.infusedpvp.enchants.util.material.MaterialUtil;

public class everRenameListener implements Listener {
  @EventHandler(priority = EventPriority.NORMAL)
  public void onInteract(PlayerInteractEvent event) {
    if (!event.getAction().name().contains("RIGHT"))
      return; 
    Player player = event.getPlayer();
    ItemStack itemStack = player.getItemInHand();
    if (!RenameScroll.isRenameScroll(itemStack))
      return; 
    event.setCancelled(true);
    if (RenameScroll.isPending(player)) {
      player.sendMessage(Enchants.prefix("&cYou are currently in the renaming process. Type 'cancel' to exit this process."));
      return;
    } 
    player.setMetadata("renaming_pending", new FixedMetadataValue(Enchants.getInstance(), true));
    if (itemStack.getAmount() > 1) {
      itemStack.setAmount(itemStack.getAmount() - 1);
      player.setItemInHand(itemStack);
    } else {
      player.setItemInHand(null);
    } 
    player.updateInventory();
    player.sendMessage(Enchants.prefix("&fYou have begun the item renaming process. Here are the directions to rename an item:"));
    player.sendMessage(StringUtil.color("  &5&l1. &7Hold the item you wish to rename."));
    player.sendMessage(StringUtil.color("  &5&l2. &7Type the new name of the item in chat."));
    player.sendMessage(StringUtil.color("  &5&l3. &7Confirm the name and voila, your item will be renamed."));
    player.sendMessage(StringUtil.color("  &5&l4. &7Type 'cancel' at any time to cancel this process."));
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onChat(AsyncPlayerChatEvent event) {
    Player player = event.getPlayer();
    if (!RenameScroll.isPending(player))
      return; 
    event.setCancelled(true);
    boolean confirming = RenameScroll.isConfirming(player);
    String message = event.getMessage().trim();
    if (message.equalsIgnoreCase("cancel") || (confirming && !message.equalsIgnoreCase("confirm"))) {
      player.removeMetadata("renaming_pending", Enchants.getInstance());
      player.removeMetadata("renaming_confirming", Enchants.getInstance());
      PlayerUtils.giveOrDropProtectedItem(player, RenameScroll.getRenameScroll(), -1);
      player.updateInventory();
      player.playSound(player.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
      player.playEffect(EntityEffect.VILLAGER_ANGRY);
      return;
    } 
    ItemStack itemStack = player.getItemInHand();
    if (itemStack == null || !MaterialUtil.isEquipment(itemStack)) {
      player.sendMessage(Enchants.prefix("&cInvalid item to rename. You can only rename valid equipment."));
      return;
    } 
    if (confirming && message.equalsIgnoreCase("confirm")) {
      String oldName = ItemNames.lookup(itemStack);
      String newName = player.getMetadata("renaming_confirming").get(0).asString();
      ItemMeta itemMeta = itemStack.getItemMeta();
      itemMeta.setDisplayName(newName);
      itemStack.setItemMeta(itemMeta);
      player.setItemInHand(itemStack);
      player.sendMessage(Enchants.prefix("You have renamed your item from '{0}&7' to '{1}&7'!", oldName, newName));
      player.removeMetadata("renaming_pending", Enchants.getInstance());
      player.removeMetadata("renaming_confirming", Enchants.getInstance());
      player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
      player.playEffect(EntityEffect.VILLAGER_HAPPY);
      return;
    } 
    if (message.length() < 1 || message.length() > 70) {
      player.sendMessage(Enchants.prefix("&cYour name must be between 1 and 70 characters."));
      return;
    } 
    if (message.toLowerCase().contains("&k") || message.toLowerCase().contains("�k")) {
      player.sendMessage(Enchants.prefix("&cYou cannot use the magic (") + "&k) color code.");
      return;
    } 
    if (message.contains("�")) {
      player.sendMessage(Enchants.prefix("&cYou cannot use those arrows in your name."));
      return;
    } 
    String newName2 = StringUtil.color(message);
    player.sendMessage(Enchants.prefix("New item name: {0}", newName2));
    player.sendMessage(StringUtil.color("  &fType 'confirm' to confirm this name change."));
    player.sendMessage(StringUtil.color("  &fType 'cancel' to cancel this name change."));
    player.setMetadata("renaming_confirming", new FixedMetadataValue(Enchants.getInstance(), newName2));
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onQuit(PlayerQuitEvent event) {
    handleLeave(event.getPlayer());
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onKick(PlayerKickEvent event) {
    handleLeave(event.getPlayer());
  }
  
  private void handleLeave(Player player) {
    if (!RenameScroll.isPending(player))
      return; 
    PlayerUtils.giveOrDropProtectedItem(player, RenameScroll.getRenameScroll(), -1);
    player.removeMetadata("renaming_pending", Enchants.getInstance());
    player.removeMetadata("renaming_confirming", Enchants.getInstance());
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onDropItem(PlayerDropItemEvent event) {
    Player player = event.getPlayer();
    if (!RenameScroll.isConfirming(player))
      return; 
    handleLeave(player);
    player.sendMessage(Enchants.prefix("&cYour renaming process has been cancelled due to dropping your item."));
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onChangeItem(PlayerItemHeldEvent event) {
    Player player = event.getPlayer();
    if (!RenameScroll.isConfirming(player))
      return; 
    handleLeave(player);
    player.sendMessage(Enchants.prefix("&cYour renaming process has been cancelled due to switching items."));
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onEntityDamage(EntityDamageEvent event) {
    if (!(event.getEntity() instanceof Player))
      return; 
    Player player = (Player)event.getEntity();
    if (!RenameScroll.isConfirming(player))
      return; 
    handleLeave(player);
    player.sendMessage(Enchants.prefix("&cYour renaming process has been cancelled due to taking damage."));
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
  public void onInteractEntity(PlayerInteractEntityEvent event) {
    Player player = event.getPlayer();
    ItemStack itemStack = player.getItemInHand();
    if (!RenameScroll.isRenameScroll(itemStack))
      return; 
    event.setCancelled(true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */