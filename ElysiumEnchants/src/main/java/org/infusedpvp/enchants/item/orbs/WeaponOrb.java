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

public class WeaponOrb extends ApplicableItem {
  private static final Material BOOK_MATERIAL = Material.MAGMA_CREAM;
  
  private static final String ITEM_NAME = StringUtil.color("&8» &b&lWeapon Orb &8«");
  
  private static final String LORE_LINE = StringUtil.format("{0}{1}EXTRA ENCHANT", ChatColor.WHITE, ChatColor.BOLD);
  
  public WeaponOrb() {
    super("Weapon");
  }
  
  public static WeaponOrb get() {
    return ItemManager.weaponOrb();
  }
  
  public boolean hasWeaponOrb(ItemStack itemStack) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    return (itemMeta != null && itemMeta.hasLore() && itemMeta.getLore().stream().anyMatch(line -> line.equals(LORE_LINE)));
  }
  
  public ItemStack createItem() {
    return new ItemBuilder(BOOK_MATERIAL).name(ITEM_NAME).lore("", "&fAdds +1 enchantment slot to any weapon", "&fyou apply it to. This will allow you", "&fto surpass the 8 enchant limit per item.", "", "&fWith &bWeapon Orbs&f, you can go up to", "&fa max of &c&n12&f enchants per item.", "", "&7&oPlace this on a weapon to use it.", "");
  }
  
  public boolean isItem(ItemStack itemStack) {
    return (itemStack.getType() == BOOK_MATERIAL && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().equalsIgnoreCase(ITEM_NAME) && itemStack.getItemMeta().hasLore() && (itemStack.getItemMeta().getLore().get(0).isEmpty() || itemStack.getItemMeta().getLore().get(1).endsWith("Adds +1 enchantment slot to any weapon")));
  }
  
  public boolean canApply(Player player, ItemStack itemStack, ItemStack cursor) {
    if (!MaterialUtil.isWeapon(itemStack)) {
      player.sendMessage(Enchants.prefix("&cYou can only place a &b&lWeapon Orb &con weapons."));
      return false;
    } 
    if (hasWeaponOrb(itemStack)) {
      player.sendMessage(Enchants.prefix("&cThis item already has a &b&lWeapon Orb &capplied to it."));
      return false;
    } 
    if (EnchantmentAPI.getEnchantments(itemStack).size() >= 10) {
      player.sendMessage(Enchants.prefix("&cThis item already has the max amount of 10 enchantments applied to it."));
      return false;
    } 
    return true;
  }
  
  public boolean tryToApply(Player player, ItemStack itemStack, ItemStack cursor) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
    lore.add(LORE_LINE);
    itemMeta.setLore(lore);
    itemStack.setItemMeta(itemMeta);
    StatTrackerScroll.get().invalidate(itemStack);
    return true;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */