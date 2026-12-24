package org.infusedpvp.rolls.menus;

import com.massivecraft.factions.util.CC;
import java.util.List;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.InventoryListener;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.commons.utils.inventory.content.Pagination;
import org.infusedpvp.commons.utils.inventory.content.SlotIterator.Type;

public class PaginatedMenu implements InventoryProvider {

   private static final ItemStack PANES;
   private static final ItemStack FORWARD;
   private static final ItemStack BACK;

   @Getter
   private final SmartInventory inventory;
   @Getter
   private final String title;
   @Getter
   private final List<ClickableItem> buttons;
   @Getter
   private final int itemsPerPage;
   @Getter
   @Setter
   private int currentPage = 0;
   private boolean isPaginating = false;

   public PaginatedMenu(String title, int itemsPerPage, List<ClickableItem> buttons) {
      this.title = title;
      this.buttons = buttons;
      this.itemsPerPage = itemsPerPage;

      this.inventory = SmartInventory.builder()
              .id("paginated-menu-" + title)
              .provider(this)
              .title(CC.DarkGray + getHeader())
              .size(6, 9)
              .listener(new InventoryListener<>(InventoryCloseEvent.class, event -> {
                 if (isPaginating) {
                    isPaginating = false;
                 } else {
                    onClose((Player) event.getPlayer(), event);
                 }
              }))
              .build();
   }

   public String getHeader() {
      int totalPages = (int) Math.ceil((double) buttons.size() / (double) itemsPerPage);
      return String.format("%s - %d/%d", this.title, this.currentPage + 1, totalPages);
   }

   public void onClose(Player player, InventoryCloseEvent event) {
   }

   @Override
   public void init(Player player, InventoryContents contents) {
      contents.fillBorders(ClickableItem.empty(PANES));

      Pagination pagination = contents.pagination();
      pagination.setItems(buttons.toArray(new ClickableItem[0]));
      pagination.setItemsPerPage(Math.min(itemsPerPage, 36));
      pagination.addToIterator(contents.newIterator(Type.HORIZONTAL, 1, 0));

      if (!pagination.isFirst()) {
         contents.set(0, 0, ClickableItem.of(BACK, event -> handleNavigation(player, pagination.previous().getPage(), -1)));
      }

      if (!pagination.isLast()) {
         contents.set(0, 8, ClickableItem.of(FORWARD, event -> handleNavigation(player, pagination.next().getPage(), 1)));
      }
   }

   private void handleNavigation(Player player, int page, int increment) {
      this.isPaginating = true;
      this.currentPage += increment;
      this.inventory.open(player, page);
   }

   public boolean isPaginating() {
      return isPaginating;
   }

   public void setPaginating(boolean isPaginating) {
      this.isPaginating = isPaginating;
   }

   static {
      PANES = new ItemBuilder(Material.STAINED_GLASS_PANE).name(" ").data((short) 7);
      FORWARD = new ItemBuilder(Material.ARROW).name("&aNext Page").lore("&7Click to go to the next page.");
      BACK = new ItemBuilder(Material.ARROW).name("&cPrevious Page").lore("&7Click to go to the previous page.");
   }
}
