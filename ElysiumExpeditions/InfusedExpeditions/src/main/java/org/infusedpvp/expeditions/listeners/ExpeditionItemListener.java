package org.infusedpvp.expeditions.listeners;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.enchants.util.ItemNames;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.item.ExpeditionItems;

public class ExpeditionItemListener implements Listener {
  @EventHandler
  public void onArmorUpgrade(InventoryClickEvent event) {
    ItemStack stack = event.getCurrentItem();
    ItemStack cursor = event.getCursor();
    Player player = (Player)event.getWhoClicked();
    if (cursor == null || cursor.getType() == Material.AIR)
      return; 
    NBTItem attemptedUpgrade = new NBTItem(cursor);
    if (!attemptedUpgrade.hasKey("expeditionItem") || !attemptedUpgrade.getString("expeditionItem").equals("expeditionStar"))
      return; 
    if (stack == null || stack.getType() == Material.AIR || !stack.getType().name().contains("DIAMOND_"))
      return; 
    NBTItem item = new NBTItem(stack);
    if (item.hasKey("expeditionArmor") || item.hasKey("expeditionArmorSet")) {
      player.sendMessage(ExpeditionPlugin.prefix("&cThis item is either already an expedition armorset or already upgraded."));
      return;
    } 
    event.setCancelled(true);
    event.getClickedInventory().setItem(event.getSlot(), ExpeditionItems.buildExpeditionArmor(ArmorPiece.fromMaterial(stack.getType())));
    player.sendMessage(ExpeditionPlugin.prefix("You have upgraded your {0} &7to expedition armor.", ItemNames.lookup(stack)));
    if (cursor.getAmount() > 1) {
      cursor.setAmount(cursor.getAmount() - 1);
      player.setItemOnCursor(cursor);
    } else {
      player.setItemOnCursor(null);
    } 
    player.updateInventory();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */