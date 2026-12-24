package org.infusedpvp.bins.menus.newmenu;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.bins.BinPlugin;
import org.infusedpvp.bins.struct.CollectionItem;
import org.infusedpvp.bins.struct.CollectionType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.commons.utils.PlayerUtils;

public class NewMenu {
  private final Player player;
  
  private final CollectionType type;
  
  private final List<CollectionItem> collectionItems;
  
  private final PaginatedMenu paginatedMenu;
  
  public Player getPlayer() {
    return this.player;
  }
  
  public CollectionType getType() {
    return this.type;
  }
  
  public List<CollectionItem> getCollectionItems() {
    return this.collectionItems;
  }
  
  public PaginatedMenu getPaginatedMenu() {
    return this.paginatedMenu;
  }
  
  public NewMenu(Player player, CollectionType type, List<CollectionItem> collectionItems) {
    this.player = player;
    this.type = type;
    this.collectionItems = collectionItems;
    this.paginatedMenu = new PaginatedMenu(type.getDisplayName() + " &7Claim", 6, 28);
    buildMenu();
  }
  
  private Button getButton(Player player, CollectionItem item) {
    ItemBuilder builder = new ItemBuilder(item.getItem().clone());
    builder.lore("");
    builder.lore(this.type.getColor() + "Information:");
    builder.lore(this.type.getColor() + " • &fSource: " + this.type.getColor() + item.getOrigin());
    builder.lore(this.type.getColor() + " • &fReceived: " + this.type.getColor() + convertMillisToDate(item.getDate()));
    builder.lore("");
    builder.lore(this.type.getColor() + "Left Click &7to collect this item.");
    builder.lore(this.type.getColor() + "Shift Left Click &7to delete this item.");
    return new Button(builder, (player1, clickInformation) -> {
          if (clickInformation.getClickType().isShiftClick() && clickInformation.getClickType().isLeftClick()) {
            player.sendMessage(BinPlugin.prefix("&cYou have successfully removed this item."));
            removeItem(item);
            PlayerUtils.playSound(player, Sound.WITHER_IDLE, 1.25F);
            return;
          } 
          player.sendMessage(BinPlugin.prefix("&aYou have successfully received this item."));
          PlayerUtils.giveOrDropProtectedItem(player, item.getItem(), 30);
          removeItem(item);
          PlayerUtils.playSound(player, Sound.LEVEL_UP, 1.25F);
        });
  }
  
  private void removeItem(CollectionItem item) {
    BinPlugin.getInstance().getBinManager().getUuidListMap().get(this.player.getUniqueId()).remove(item);
    this.collectionItems.remove(item);
    buildMenu();
  }
  
  private void refreshMenu() {
    this.paginatedMenu.clear();
    for (CollectionItem item1 : this.collectionItems)
      this.paginatedMenu.addButton(getButton(this.player, item1)); 
    this.paginatedMenu.buildInventory();
    this.paginatedMenu.show(this.player);
  }
  
  public static String convertMillisToDate(long millis) {
    Date date = new Date(millis);
    SimpleDateFormat dateFormat = new SimpleDateFormat("MM-dd-yyyy HH:mm:ss");
    dateFormat.setTimeZone(TimeZone.getTimeZone("EST"));
    return dateFormat.format(date);
  }
  
  public void buildMenu() {
    this.paginatedMenu.clear();
    this.paginatedMenu.setRefresh(true);
    this.paginatedMenu.fillSides(Button.PLACEHOLDER);
    for (CollectionItem item : this.collectionItems)
      this.paginatedMenu.addButton(getButton(this.player, item)); 
    this.paginatedMenu.buildInventory();
    this.paginatedMenu.show(this.player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */