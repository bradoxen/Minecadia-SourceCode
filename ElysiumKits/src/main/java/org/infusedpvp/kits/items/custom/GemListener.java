package org.infusedpvp.kits.items.custom;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.kits.KitsPlugin;

public class GemListener implements Listener {
  @EventHandler
  public void onPlayerUseGem(PlayerInteractEvent event) {
    Player player = event.getPlayer();
    ItemStack item = event.getItem();
    if (item == null || item.getType() == Material.AIR)
      return; 
    if (!event.getAction().name().contains("RIGHT"))
      return; 
    NBTItem nbtItem = new NBTItem(item);
    String gemType = nbtItem.getString("gemType");
    String kitType = nbtItem.getString("kitType");
    boolean isGem = nbtItem.getBoolean("isGem");
    if (!isGem)
      return; 
    if (gemType == null || kitType == null)
      return; 
    String permission = "infused.kits." + kitType;
    if (player.hasPermission(permission)) {
      player.sendMessage(KitsPlugin.prefix("You already have access to this kit!"));
      return;
    } 
    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + player.getName() + " permission set " + permission + " true");
    player.sendMessage(KitsPlugin.prefix("You have redeemed this item!"));
    if (item.getAmount() > 1) {
      item.setAmount(item.getAmount() - 1);
    } else {
      player.setItemInHand(null);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */