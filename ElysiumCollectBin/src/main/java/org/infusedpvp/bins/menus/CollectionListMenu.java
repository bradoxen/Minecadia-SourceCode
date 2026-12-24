package org.infusedpvp.bins.menus;

import com.massivecraft.factions.util.CC;
import java.util.List;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.infusedpvp.bins.BinPlugin;
import org.infusedpvp.bins.struct.CollectionItem;
import org.infusedpvp.bins.struct.CollectionType;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;

public class CollectionListMenu implements InventoryProvider {
  private final BinPlugin plugin;
  
  private final SmartInventory inventory;
  
  public BinPlugin getPlugin() {
    return this.plugin;
  }
  
  public SmartInventory getInventory() {
    return this.inventory;
  }
  
  public CollectionListMenu(BinPlugin plugin) {
    this.plugin = plugin;
    this.inventory = SmartInventory.builder().id("collection-list-menu").provider(this).title(CC.DarkGray + "Claim").size(3, 9).build();
  }
  
  public void init(Player player, InventoryContents contents) {
    int i = 0;
    for (CollectionType type : CollectionType.values()) {
      if (type != CollectionType.UNKNOWN) {
        contents.set(1, 1 + i, ClickableItem.of(type.build(), event -> {
                List<CollectionItem> items = this.plugin.getBinManager().getFromType(player, type);
                if (items == null || items.isEmpty()) {
                  PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.75F);
                  player.sendMessage(BinPlugin.prefix("&cYou do not have any items in the category!"));
                  return;
                } 
                if (event.getClick() == ClickType.SHIFT_LEFT) {
                  player.sendMessage(BinPlugin.prefix("&eShift-click detected!"));
                  for (CollectionItem collectionItem : items)
                    BinPlugin.getInstance().getBinManager().getUuidListMap().get(player.getUniqueId()).remove(collectionItem);
                  player.sendMessage(BinPlugin.prefix("&cYou have cleared this collection bin!"));
                  return;
                } 
                new CollectionMenu(player, type, items).getInventory().open(player);
              }));
        i += 3;
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */