package org.infusedpvp.enchants.item.misc;

import com.infusedpvp.commons.nbt.NBTItem;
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
import org.infusedpvp.enchants.item.scroll.HolyWhiteScroll;
import org.infusedpvp.enchants.item.scroll.StatTrackerScroll;

public class HolyWater extends ApplicableItem {
  private final Material BOOK_MATERIAL;
  
  private final String ITEM_NAME;
  
  public HolyWater() {
    super("HolyWater");
    this.BOOK_MATERIAL = Material.MILK_BUCKET;
    this.ITEM_NAME = StringUtil.color("&8» &6&lHoly Water &6&l[&eMax: {0}&6&l] &8«");
  }
  
  public static HolyWater get() {
    return ItemManager.holyWater();
  }
  
  public int getMaxLevel(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return -1; 
    NBTItem item = new NBTItem(itemStack);
    if (!item.hasKey("holyWaterUses"))
      return -1; 
    return item.getInteger("holyWaterUses");
  }
  
  public ItemStack getItem(int max) {
    NBTItem item = new NBTItem(new ItemBuilder(this.BOOK_MATERIAL).name(StringUtil.format(this.ITEM_NAME, max)).lore("", "&fThis item allows you to increase", "&fthe amount of &6&lHoly White Scrolls", StringUtil.format("&fthat can be applied to an item by {0}.", max - 3), "", "&fThe item must be &c&lSEMI-CORRUPT&f,", "&fotherwise, it cannot be applied.", "", "&7&oPlace this on an item to use it.", ""));
    item.setString("applicableItem", getName());
    item.setInteger("holyWaterUses", max);
    return item.getItem();
  }
  
  public ItemStack createItem() {
    return getItem(4);
  }
  
  public boolean isItem(ItemStack itemStack) {
    return (itemStack.getType() == this.BOOK_MATERIAL && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().contains("Holy Water") && itemStack.getItemMeta().hasLore() && (itemStack.getItemMeta().getLore().get(0).isEmpty() || itemStack.getItemMeta().getLore().get(1).equals("This item allows you to increase")));
  }
  
  public boolean canApply(Player player, ItemStack itemStack, ItemStack cursor) {
    HolyWhiteScroll angelOfDeathScroll = HolyWhiteScroll.get();
    if (!angelOfDeathScroll.isSemiCorrupt(itemStack)) {
      player.sendMessage(Enchants.prefix("&cYou can only apply &6&lHoly Water &con &c&lSEMI-CORRUPT &citems."));
      return false;
    } 
    int currentMax = angelOfDeathScroll.getMaxLevel(itemStack);
    int newMax = getMaxLevel(cursor);
    if (currentMax >= newMax) {
      player.sendMessage(Enchants.prefix("&cThis item already has an amount of &c&n{0}&r &cpossible &6&lHoly White Scrolls &callowed.", currentMax));
      return false;
    } 
    return true;
  }
  
  public boolean tryToApply(Player player, ItemStack itemStack, ItemStack cursor) {
    int newMax = getMaxLevel(cursor);
    ItemMeta itemMeta = itemStack.getItemMeta();
    List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
    for (int i = lore.size() - 1; i >= 0; i--) {
      String line = lore.get(i);
      if (line.startsWith(ChatColor.RED.toString()) && line.contains("SEMI-CORRUPT")) {
        line = StringUtil.strip(line);
        int currentLevel = Integer.parseInt(line.charAt(line.indexOf("/") - 1) + "");
        lore.set(i, StringUtil.format((HolyWhiteScroll.get()).SEMI_LORE, currentLevel, newMax));
        break;
      } 
    } 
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