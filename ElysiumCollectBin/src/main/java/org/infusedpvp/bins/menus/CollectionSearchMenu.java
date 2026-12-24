package org.infusedpvp.bins.menus;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.bins.BinPlugin;
import org.infusedpvp.bins.struct.CollectionItem;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;

public class CollectionSearchMenu extends PaginatedMenu {
  private final Player player;
  
  private final List<CollectionItem> collectionItems;
  
  public Player getPlayer() {
    return this.player;
  }
  
  public List<CollectionItem> getCollectionItems() {
    return this.collectionItems;
  }
  
  public CollectionSearchMenu(Player player, List<CollectionItem> collectionItems) {
    super(StringUtil.color("&a&lSearch&7 Claim"), 36, new ArrayList<>());
    this.player = player;
    this.collectionItems = collectionItems;
    for (CollectionItem item : collectionItems)
      getButtons().add(getButton(player, item)); 
  }
  
  public static String convertMillisToDate(long millis) {
    Date date = new Date(millis);
    SimpleDateFormat dateFormat = new SimpleDateFormat("MM-dd-yyyy HH:mm:ss");
    dateFormat.setTimeZone(TimeZone.getTimeZone("EST"));
    return dateFormat.format(date);
  }
  
  private ClickableItem getButton(Player player, CollectionItem item) {
    ItemBuilder builder = new ItemBuilder(item.getItem().clone());
    builder.lore("");
    builder.lore("&aInformation:");
    builder.lore("&a • &fType: " + item.getType().getDisplayName());
    builder.lore("&a • &fSource: &a" + item.getOrigin());
    builder.lore("&a • &fReceived: &a" + convertMillisToDate(item.getDate()));
    builder.lore("");
    builder.lore("&aLeft Click &7to collect this item.");
    builder.lore("&aShift Left Click &7to delete this item.");
    return ClickableItem.of(builder, event -> {
          if (event.isShiftClick() && event.isLeftClick()) {
            player.sendMessage(BinPlugin.prefix("&cYou have successfully removed this item."));
            BinPlugin.getInstance().getBinManager().getUuidListMap().get(player.getUniqueId()).remove(item);
            this.collectionItems.remove(item);
            updateInventory(player);
            PlayerUtils.playSound(player, Sound.WITHER_IDLE, 1.25F);
            return;
          } 
          player.sendMessage(BinPlugin.prefix("&aYou have successfully received this item."));
          PlayerUtils.playSound(player, Sound.LEVEL_UP, 1.25F);
          PlayerUtils.giveOrDropProtectedItem(player, item.getItem(), 30);
          BinPlugin.getInstance().getBinManager().getUuidListMap().get(player.getUniqueId()).remove(item);
          this.collectionItems.remove(item);
          updateInventory(player);
        });
  }
  
  private void updateInventory(Player player) {
    getButtons().clear();
    for (CollectionItem item : this.collectionItems)
      getButtons().add(getButton(player, item)); 
    Optional<InventoryContents> contents = getInventory().getManager().getContents(player);
    contents.ifPresent(inventoryContents -> inventoryContents.inventory().open(player, getCurrentPage()));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */