package org.infusedpvp.enchants.item.scroll;

import com.infusedpvp.commons.nbt.NBTItem;
import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.EnchantmentAPI;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.item.ApplicableItem;
import org.infusedpvp.enchants.item.ItemManager;
import org.infusedpvp.enchants.struct.Rarity;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

public class BlackScroll extends ApplicableItem {
  private static final Material BOOK_MATERIAL = Material.INK_SACK;
  
  private static final String ITEM_NAME = StringUtil.color("&8» &c&lBlack Scroll &8«");
  
  private static final String ITEM_NAME_HEROIC = StringUtil.color("&8» &d&lHeroic&c&l Black Scroll &8«");
  
  public BlackScroll() {
    super("Black");
  }
  
  public static BlackScroll get() {
    return ItemManager.blackScroll();
  }
  
  public boolean isHeroic(ItemStack itemStack) {
    return itemStack.getItemMeta().getDisplayName().equals(ITEM_NAME_HEROIC);
  }
  
  public int getRate(ItemStack itemStack, boolean success) {
    return StringUtil.stringToInt(ChatColor.stripColor(itemStack.getItemMeta().getLore().get(success ? 0 : 1).split(" ")[0]));
  }
  
  public ItemStack getBlackScroll() {
    return getBlackScroll(false);
  }
  
  public ItemStack getBlackScroll(boolean heroic) {
    if (heroic)
      return getBlackScroll(RandomUtil.getRandInt(40, 100), RandomUtil.getRandInt(1, 50), true); 
    return getBlackScroll(RandomUtil.getRandInt(30, 80), RandomUtil.getRandInt(1, 100), false);
  }
  
  public ItemStack getBlackScroll(int successRate, int destroyRate, boolean heroic) {
    NBTItem item;
    if (heroic) {
      item = new NBTItem(new ItemBuilder(BOOK_MATERIAL).name(ITEM_NAME_HEROIC).lore(StringUtil.format("&a{0}% Success Rate", successRate), StringUtil.format("&c{0}% Destroy Rate", destroyRate), " ", "&fIf this item succeeds, a random", "&fenchant will be taken off. Otherwise,", "&fit will be destroyed.", " ", "&7&oPlace this on an item to use it.", ""));
    } else {
      item = new NBTItem(new ItemBuilder(BOOK_MATERIAL).name(ITEM_NAME).lore(StringUtil.format("&a{0}% Success Rate", successRate), StringUtil.format("&c{0}% Destroy Rate", destroyRate), " ", "&fIf this item succeeds, a random", "&fenchant will be taken off. Otherwise,", "&fit will be destroyed.", " ", "&7&oPlace this on an item to use it.", ""));
    } 
    item.setString("applicableItem", getName());
    return item.getItem();
  }
  
  public ItemStack createItem() {
    return getBlackScroll();
  }
  
  public boolean isItem(ItemStack itemStack) {
    return (itemStack.getType() == BOOK_MATERIAL && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && (itemStack.getItemMeta().getDisplayName().equalsIgnoreCase(ITEM_NAME) || itemStack.getItemMeta().getDisplayName().equalsIgnoreCase(ITEM_NAME_HEROIC)) && itemStack.getItemMeta().hasLore() && itemStack.getItemMeta().getLore().get(0).startsWith(ChatColor.GREEN.toString()) && itemStack.getItemMeta().getLore().get(0).endsWith("Success Rate"));
  }
  
  public boolean canApply(Player player, ItemStack itemStack, ItemStack cursor) {
    boolean heroic = isHeroic(cursor);
    Map<CustomEnchantment, Integer> enchants = EnchantmentAPI.getEnchantments(itemStack);
    if (enchants.isEmpty()) {
      player.sendMessage(Enchants.prefix("This item does not have any enchants to remove."));
      return false;
    } 
    return true;
  }
  
  public boolean tryToApply(Player player, ItemStack itemStack, ItemStack cursor) {
    boolean heroic = isHeroic(cursor);
    boolean expeditionEnchant = (
      new NBTItem(itemStack).hasKey("expeditionArmor") || new NBTItem(itemStack).hasKey("expeditionArmorSet"));
    Map<CustomEnchantment, Integer> enchantMap = EnchantmentAPI.getEnchantments(itemStack);
    Set<CustomEnchantment> enchants = enchantMap.keySet();
    enchants.removeIf(enchant -> {
          EnchantType enchantType = EnchantType.fromName(enchant.name());
          return (enchantType.getRarity() == Rarity.HEROIC && !heroic);
        });
    if (enchants.isEmpty()) {
      player.sendMessage(Enchants.prefix("&cThere are no valid enchants you may blackscroll from this item."));
      return false;
    } 
    int successRate = getRate(cursor, true), destroyRate = getRate(cursor, false);
    if (!RandomUtil.getChance(successRate)) {
      String displayName = MaterialList.fromItem(itemStack).getDisplayName().toLowerCase();
      if (RandomUtil.getChance(destroyRate)) {
        if (WhiteScroll.get().hasScroll(itemStack)) {
          player.sendMessage(Enchants.prefix(StringUtil.format("Your {0} would have been destroyed by your Black Scroll, but your White Scroll saved it. However, your White Scroll was destroyed in the process.", displayName)));
          WhiteScroll.get().removeFromItem(itemStack);
        } else {
          player.sendMessage(Enchants.prefix(StringUtil.format("Your {0} {1} destroyed by your Black Scroll.", displayName, displayName.endsWith("s") ? "were" : "was")));
          player.getInventory().remove(itemStack);
          player.updateInventory();
        } 
      } else {
        player.sendMessage(Enchants.prefix(StringUtil.format("The Black Scroll failed to apply on your {0}.", displayName)));
      } 
      return true;
    } 
    CustomEnchantment randomEnchant = new ArrayList<CustomEnchantment>(enchants).get(RandomUtil.getRandInt(0, enchants.size() - 1));
    randomEnchant.removeFromItem(itemStack);
    PlayerUtils.giveOrDropProtectedItem(player, ItemManager.enchantBook().getEnchantBook((InfusedEnchant)randomEnchant, enchantMap.get(randomEnchant), successRate, destroyRate, expeditionEnchant), -1);
    StatTrackerScroll.get().invalidate(itemStack);
    return true;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */