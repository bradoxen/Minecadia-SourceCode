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
import org.infusedpvp.bins.struct.CollectionType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;

public class CollectionMenu extends PaginatedMenu {
  private final Player player;
  
  private final CollectionType type;
  
  private final List<CollectionItem> collectionItems;
  
  public Player getPlayer() {
    return this.player;
  }
  
  public CollectionType getType() {
    return this.type;
  }
  
  public List<CollectionItem> getCollectionItems() {
    return this.collectionItems;
  }
  
  public CollectionMenu(Player player, CollectionType type, List<CollectionItem> collectionItems) {
    super(StringUtil.color(type.getDisplayName() + "&7 Claim"), 36, new ArrayList<>());
    this.player = player;
    this.type = type;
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
    builder.lore(this.type.getColor() + "Information:");
    builder.lore(this.type.getColor() + " • &fSource: " + this.type.getColor() + item.getOrigin());
    builder.lore(this.type.getColor() + " • &fReceived: " + this.type.getColor() + convertMillisToDate(item.getDate()));
    builder.lore("");
    builder.lore(this.type.getColor() + "Left Click &7to collect this item.");
    builder.lore(this.type.getColor() + "Shift Left Click &7to delete this item.");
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
  
  private ClickableItem getInfoButton(Player player) {
    ItemBuilder builder = new ItemBuilder(this.type.getMaterial());
    builder.name(this.type.getDisplayName());
    builder.lore("&7Claim all your items or delete", "&7them with a simple click");
    builder.lore("");
    builder.lore(this.type.getColor() + "Left Click &7to collect this all items.");
    builder.lore(this.type.getColor() + "Shift Left Click &7to delete all items.");
    return ClickableItem.of(builder, event -> {
          if (event.isShiftClick() && event.isLeftClick()) {
            for (CollectionItem item : getCollectionItems()) {
              BinPlugin.getInstance().getBinManager().getUuidListMap().get(player.getUniqueId()).remove(item);
              this.collectionItems.remove(item);
              updateInventory(player);
              PlayerUtils.playSound(player, Sound.WITHER_IDLE, 1.25F);
            } 
            return;
          } 
          for (CollectionItem item : getCollectionItems()) {
            if (PlayerUtils.isPlayerInventoryFull(player)) {
              player.sendMessage(BinPlugin.prefix("&cYou must clear your inventory to collect all items."));
              return;
            } 
            player.sendMessage(BinPlugin.prefix("&aYou have successfully received all items."));
            PlayerUtils.playSound(player, Sound.LEVEL_UP, 1.25F);
            PlayerUtils.giveOrDropProtectedItem(player, item.getItem(), 30);
            BinPlugin.getInstance().getBinManager().getUuidListMap().get(player.getUniqueId()).remove(item);
            this.collectionItems.remove(item);
            updateInventory(player);
          } 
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