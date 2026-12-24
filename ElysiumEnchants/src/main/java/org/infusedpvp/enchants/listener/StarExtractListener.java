package org.infusedpvp.enchants.listener;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.enchants.item.scroll.StarExtractorScroll;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class StarExtractListener implements Listener {
  private final StarExtractorScroll scroll = new StarExtractorScroll();
  
  @EventHandler
  public void onClick(InventoryClickEvent event) {
    Player player = (Player)event.getWhoClicked();
    if (event.getClickedInventory() != player.getInventory())
      return; 
    ItemStack cursor = event.getCursor();
    ItemStack clicked = event.getCurrentItem();
    if (!event.isLeftClick())
      return; 
    if (!this.scroll.canApply(clicked, cursor))
      return; 
    if (!this.scroll.hasStarItem(clicked))
      return; 
    if (cursor == null || cursor.getType().equals(Material.AIR))
      return; 
    StarItem starItem = this.scroll.getStarFeature().getManager().getStarItemEquippedToItemStack(clicked);
    if (starItem == null)
      return; 
    event.setCancelled(true);
    if (this.scroll.isItem(cursor) && cursor.getAmount() > 1) {
      player.sendMessage(this.scroll.getStarFeature().prefix("&cYou cannot have more than 1 extractor at a time."));
      PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.75F);
      return;
    } 
    if (starItem == this.scroll.getStarFeature().getManager().getByName("Superior_Protection") || starItem == this.scroll.getStarFeature().getManager().getByName("Founder") || starItem == this.scroll.getStarFeature().getManager().getByName("Superior_Sharpness")) {
      player.sendMessage(this.scroll.getStarFeature().prefix("&cYou cannot extract this star item!"));
      PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.75F);
      return;
    } 
    event.setCursor(starItem.getStarItemAsItem());
    player.sendMessage(this.scroll.getStarFeature().prefix("&AYou have successfully extracted the {0}&a Star Item!", starItem.getDisplayName()));
    PlayerUtils.playSound(player, Sound.LEVEL_UP, 1.25F);
    event.setCurrentItem(this.scroll.removeStarItem(clicked));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */