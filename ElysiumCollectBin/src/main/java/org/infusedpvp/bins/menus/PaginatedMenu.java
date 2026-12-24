package org.infusedpvp.bins.menus;

import com.massivecraft.factions.util.CC;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.InventoryListener;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.commons.utils.inventory.content.Pagination;
import org.infusedpvp.commons.utils.inventory.content.SlotIterator;

public class PaginatedMenu implements InventoryProvider {
  private static final ItemStack PANES = new ItemBuilder(Material.STAINED_GLASS_PANE).name(" ").durability(7);
  
  private static final ItemStack FORWARD = new ItemBuilder(Material.ARROW).name("&aNext Page").lore("&7Click me to go to the next page.");
  
  private static final ItemStack BACK = new ItemBuilder(Material.ARROW).name("&cPrevious Page").lore("&7Click me to go to the previous page.");
  
  private final SmartInventory inventory;
  
  private final String title;
  
  private final List<ClickableItem> buttons;
  
  private final int itemsPerPage;
  
  public SmartInventory getInventory() {
    return this.inventory;
  }
  
  public String getTitle() {
    return this.title;
  }
  
  public List<ClickableItem> getButtons() {
    return this.buttons;
  }
  
  public int getItemsPerPage() {
    return this.itemsPerPage;
  }
  
  private int currentPage = 0;
  
  public void setCurrentPage(int currentPage) {
    this.currentPage = currentPage;
  }
  
  public int getCurrentPage() {
    return this.currentPage;
  }
  
  private boolean isPaginating = false;
  
  public PaginatedMenu(String title, int itemsPerPage, List<ClickableItem> buttons) {
    this.title = title;
    this.buttons = buttons;
    this.itemsPerPage = itemsPerPage;
    this
      
      .inventory = SmartInventory.builder().id("paginated-menu" + title).provider(this).title(CC.DarkGray + getHeader()).size(6, 9).listener(new InventoryListener<>(InventoryCloseEvent.class, event -> {
            if (this.isPaginating) {
              this.isPaginating = false;
              return;
            }

            onClose((Player) event.getPlayer(), event);
          })).build();
  }
  
  public String getHeader() {
    int totalPages = (int)Math.ceil(this.buttons.size() / this.itemsPerPage);
    return String.format("%s - %d/%d", this.title, this.currentPage + 1, totalPages + 1);
  }
  
  public void onClose(Player player, InventoryCloseEvent event) {}
  
  public void init(Player player, InventoryContents contents) {
    contents.fillBorders(ClickableItem.empty(PANES));
    ClickableItem[] all = this.buttons.toArray(new ClickableItem[0]);
    Pagination pagination = contents.pagination();
    pagination.setItems(all);
    pagination.setItemsPerPage(Math.min(this.itemsPerPage, 36));
    pagination.addToIterator(contents.newIterator(SlotIterator.Type.HORIZONTAL, 1, 0));
    if (!pagination.isFirst())
      contents.set(0, 0, ClickableItem.of(BACK, event -> handleNavigation(player, pagination.previous().getPage(), -1))); 
    if (!pagination.isLast())
      contents.set(0, 8, ClickableItem.of(FORWARD, event -> handleNavigation(player, pagination.next().getPage(), 1))); 
  }
  
  private void handleNavigation(Player player, int page, int increment) {
    this.isPaginating = true;
    this.currentPage += increment;
    this.inventory.open(player, page);
  }
  
  public boolean isPaginating() {
    return this.isPaginating;
  }
  
  public void setPaginating(boolean isPaginating) {
    this.isPaginating = isPaginating;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */