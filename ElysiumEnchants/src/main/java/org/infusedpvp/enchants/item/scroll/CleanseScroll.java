package org.infusedpvp.enchants.item.scroll;

import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.ApplicableItem;
import org.infusedpvp.enchants.item.ItemManager;

public class CleanseScroll extends ApplicableItem {
  public CleanseScroll() {
    super("Cleanse");
  }
  
  public static CleanseScroll get() {
    return ItemManager.cleanseScroll();
  }
  
  public ItemStack createItem() {
    return new ItemBuilder(Material.PAPER).name("&8» &c&lCleanse Scroll &8«").lore("&7A lost scroll, found within the depths of the planet.", "&7&oHow did this get here?", "", "&7Apply me to any corrupt item to clear it's holy corruption!");
  }
  
  public boolean isItem(ItemStack p) {
    return (p.getType().equals(Material.PAPER) && p.getItemMeta().getLore().get(3).endsWith("corruption!"));
  }
  
  public boolean canApply(Player p, ItemStack item, ItemStack cursor) {
    if (!HolyWhiteScroll.get().isCorrupt(item)) {
      p.sendMessage(Enchants.prefix("&cThis item is not &6&lHoly White Scroll&c corrupted!"));
      return false;
    } 
    return true;
  }
  
  public boolean tryToApply(Player p0, ItemStack p1, ItemStack p2) {
    ItemMeta meta = p1.getItemMeta();
    List<String> lore = meta.getLore();
    lore.removeIf(s -> (s.startsWith(ChatColor.DARK_RED.toString()) && s.contains("CORRUPT")));
    meta.setLore(lore);
    p1.setItemMeta(meta);
    p0.updateInventory();
    return true;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */