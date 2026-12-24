package org.infusedpvp.enchants.item.orbs;

import com.rit.sucy.EnchantmentAPI;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.ApplicableItem;
import org.infusedpvp.enchants.item.ItemManager;
import org.infusedpvp.enchants.item.scroll.StatTrackerScroll;
import org.infusedpvp.enchants.util.material.MaterialUtil;

public class ArmorOrb extends ApplicableItem {
  private static final Material BOOK_MATERIAL = Material.MAGMA_CREAM;
  
  private static final String ITEM_NAME = StringUtil.color("&8» &b&lArmor Orb &8«");
  
  private static final String LORE_LINE = StringUtil.format("{0}{1}EXTRA ENCHANT", ChatColor.WHITE, ChatColor.BOLD);
  
  public ArmorOrb() {
    super("Armor");
  }
  
  public static ArmorOrb get() {
    return ItemManager.armorOrb();
  }
  
  public boolean hasArmorOrb(ItemStack itemStack) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    return (itemMeta != null && itemMeta.hasLore() && itemMeta.getLore().stream().anyMatch(line -> line.equals(LORE_LINE)));
  }
  
  private void updateLore(ItemStack itemStack, boolean add) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
    if (add) {
      lore.add(LORE_LINE);
    } else {
      lore.remove(LORE_LINE);
    } 
    itemMeta.setLore(lore);
    itemStack.setItemMeta(itemMeta);
    StatTrackerScroll.get().invalidate(itemStack);
  }
  
  public ItemStack createItem() {
    return new ItemBuilder(BOOK_MATERIAL).name(ITEM_NAME).lore("", "&fAdds +1 enchantment slot to any piece of", "&farmor you apply it to. This will allow you", "&fto surpass the 8 enchant limit per item.", "", "&fWith &bArmor Orbs&f, you can go up to", "&fa max of &c&n10&f enchants per item.", "", "&7&oPlace this on armor to use it.", "");
  }
  
  public boolean isItem(ItemStack itemStack) {
    return (itemStack.getType() == BOOK_MATERIAL && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().equalsIgnoreCase(ITEM_NAME) && itemStack.getItemMeta().hasLore() && (itemStack.getItemMeta().getLore().get(0).isEmpty() || itemStack.getItemMeta().getLore().get(1).endsWith("Adds +1 enchantment slot to any piece of")));
  }
  
  public boolean canApply(Player player, ItemStack itemStack, ItemStack cursor) {
    if (!MaterialUtil.isArmor(itemStack)) {
      player.sendMessage(Enchants.prefix("&cYou can only place &bArmor Orbs &con armor."));
      return false;
    } 
    if (hasArmorOrb(itemStack)) {
      player.sendMessage(Enchants.prefix("&cThis item already has an &bArmor Orb &capplied to it."));
      return false;
    } 
    if (EnchantmentAPI.getEnchantments(itemStack).size() >= 10) {
      player.sendMessage(Enchants.prefix("&cThis item already has the max 10 enchantments applied to it."));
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