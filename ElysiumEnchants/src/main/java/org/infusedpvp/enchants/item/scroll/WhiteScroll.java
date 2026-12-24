package org.infusedpvp.enchants.item.scroll;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.ApplicableItem;
import org.infusedpvp.enchants.item.ItemManager;

public class WhiteScroll extends ApplicableItem {
  private final Material BOOK_MATERIAL;
  
  private final String ITEM_NAME;
  
  private final String LORE_LINE;
  
  public WhiteScroll() {
    super("White");
    this.BOOK_MATERIAL = Material.EMPTY_MAP;
    this.ITEM_NAME = StringUtil.color("&8» &a&lWhite Scroll &8«");
    this.LORE_LINE = StringUtil.format("{0}{1}PROTECTED", ChatColor.WHITE, ChatColor.BOLD);
  }
  
  public static WhiteScroll get() {
    return ItemManager.whiteScroll();
  }
  
  public boolean hasScroll(ItemStack itemStack) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    return (itemMeta != null && itemMeta.hasLore() && itemMeta.getLore().stream().anyMatch(line -> line.equals(this.LORE_LINE)));
  }
  
  private void updateLore(ItemStack itemStack, boolean add) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
    if (add) {
      lore.add(this.LORE_LINE);
    } else {
      lore.remove(this.LORE_LINE);
    } 
    itemMeta.setLore(lore);
    itemStack.setItemMeta(itemMeta);
  }
  
  public ItemStack createItem() {
    ItemBuilder itemBuilder = new ItemBuilder(this.BOOK_MATERIAL).name(this.ITEM_NAME).lore("", "&fIf an enchantment book or scroll fails to", "&fapply onto an item, this will prevent", "&fthe item from being destroyed.", " ", "&7&oPlace this on an item to protect it.", "");
    ItemMeta meta = itemBuilder.getItemMeta();
    meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
    itemBuilder.setItemMeta(meta);
    return itemBuilder;
  }
  
  public boolean isItem(ItemStack itemStack) {
    return (itemStack.getType() == this.BOOK_MATERIAL && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().equalsIgnoreCase(this.ITEM_NAME) && itemStack.getItemMeta().hasLore() && (itemStack.getItemMeta().getLore().get(0).isEmpty() || itemStack.getItemMeta().getLore().get(1).endsWith("If an enchantment book or scroll fails to")));
  }
  
  public boolean canApply(Player player, ItemStack itemStack, ItemStack cursor) {
    if (hasScroll(itemStack)) {
      player.sendMessage(Enchants.prefix("&cThis item is already protected by a &a&lWhite Scroll&7."));
      return false;
    } 
    return true;
  }
  
  public boolean tryToApply(Player player, ItemStack itemStack, ItemStack cursor) {
    updateLore(itemStack, true);
    return true;
  }
  
  public void removeFromItem(ItemStack itemStack) {
    updateLore(itemStack, false);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */