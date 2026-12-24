package org.infusedpvp.enchants.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.books.EnchantBook;
import org.infusedpvp.enchants.item.scroll.BlackScroll;
import org.infusedpvp.enchants.menu.BlenderMenu;
import org.infusedpvp.enchants.util.SetExpFix;

public class BlenderListener implements Listener {
  @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
  public void onClick(InventoryClickEvent event) {
    Player player = (Player)event.getWhoClicked();
    BlenderMenu blenderMenu = BlenderMenu.CACHE.get(player.getUniqueId());
    if (blenderMenu == null)
      return; 
    event.setCancelled(true);
    ItemStack itemStack = event.getCurrentItem();
    if (itemStack == null)
      return; 
    boolean isEnchantBook = EnchantBook.get().isItem(itemStack);
    boolean isBlackScroll = BlackScroll.get().isItem(itemStack);
    if (!isEnchantBook && !isBlackScroll)
      return; 
    int slot = event.getSlot();
    if (event.getClickedInventory() instanceof org.bukkit.inventory.PlayerInventory) {
      if (blenderMenu.getEnchantOne() == null) {
        ItemStack enchantOne = itemStack.clone();
        enchantOne.setAmount(1);
        blenderMenu.setEnchantOne(enchantOne);
      } else if (blenderMenu.getEnchantTwo() == null) {
        ItemStack enchantTwo = itemStack.clone();
        enchantTwo.setAmount(1);
        blenderMenu.setEnchantTwo(enchantTwo);
      } else {
        return;
      } 
      if (itemStack.getAmount() > 1) {
        itemStack.setAmount(itemStack.getAmount() - 1);
        event.setCurrentItem(itemStack);
      } else {
        event.setCurrentItem(null);
      } 
      event.getClickedInventory().setItem(slot, event.getCurrentItem());
    } else if (slot == blenderMenu.getEnchantSlotOne() && blenderMenu.getEnchantOne() != null) {
      PlayerUtils.giveOrDropProtectedItem(player, blenderMenu.getEnchantOne(), -1);
      blenderMenu.setEnchantOne(null);
    } else if (slot == blenderMenu.getEnchantSlotTwo() && blenderMenu.getEnchantTwo() != null) {
      PlayerUtils.giveOrDropProtectedItem(player, blenderMenu.getEnchantTwo(), -1);
      blenderMenu.setEnchantTwo(null);
    } else if (slot == blenderMenu.getResultSlot() && blenderMenu.getResult() != null) {
      int totalXp = SetExpFix.getTotalExperience(player);
      if (totalXp < 5000) {
        player.sendMessage(Enchants.prefix("You need &c{0} XP &7to blend these items. ({1} XP needed)", 5000, 5000 - totalXp));
        return;
      } 
      SetExpFix.setTotalExperience(player, totalXp - 5000);
      blenderMenu.end(false);
      return;
    } 
    blenderMenu.updateInventory();
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onClose(InventoryCloseEvent event) {
    Player player = (Player)event.getPlayer();
    BlenderMenu blenderMenu = BlenderMenu.CACHE.remove(player.getUniqueId());
    if (blenderMenu == null)
      return; 
    blenderMenu.end(true);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */