package org.infusedpvp.enchants.item.scroll;

import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.EnchantmentAPI;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.item.ApplicableItem;
import org.infusedpvp.enchants.item.ItemManager;

public class TransmogScroll extends ApplicableItem {
  public static Comparator<CustomEnchantment> ENCHANTMENT_COMPARATOR;
  
  static {
    ENCHANTMENT_COMPARATOR = ((o2, o1) -> {
        if (!(o1 instanceof InfusedEnchant) || !(o2 instanceof InfusedEnchant))
          return 0; 
        InfusedEnchant enchantOne = (InfusedEnchant)o1;
        InfusedEnchant enchantTwo = (InfusedEnchant)o2;
        EnchantType typeOne = EnchantType.fromName(enchantOne.name());
        EnchantType typeTwo = EnchantType.fromName(enchantTwo.name());
        int rarityComparison = Integer.compare(typeTwo.getRarity().ordinal(), typeOne.getRarity().ordinal());
        return (rarityComparison == 0) ? -enchantTwo.name().compareTo(enchantOne.name()) : rarityComparison;
      });
  }
  
  private final Material BOOK_MATERIAL = Material.PAPER;
  
  private final String ITEM_NAME = StringUtil.color("&8» &b&lTransmog Scroll &8«");
  
  public TransmogScroll() {
    super("Transmog");
  }
  
  public static TransmogScroll get() {
    return ItemManager.transmogScroll();
  }
  
  public ItemStack createItem() {
    return new ItemBuilder(this.BOOK_MATERIAL)
      .name(this.ITEM_NAME)
      .lore("", "&fThis scroll will rearrange the", "&forder of the applied enchants", "&fby their rarity.", " ", "&7&oPlace this on an item to use it.", "");
  }
  
  public boolean isItem(ItemStack itemStack) {
    return (itemStack.getType() == this.BOOK_MATERIAL && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().equalsIgnoreCase(this.ITEM_NAME) && 
      itemStack.getItemMeta().hasLore() && (itemStack.getItemMeta().getLore().get(0).isEmpty() || itemStack.getItemMeta().getLore().get(1).endsWith("This scroll will rearrange the")));
  }
  
  public boolean canApply(Player player, ItemStack itemStack, ItemStack cursor) {
    if (EnchantmentAPI.getEnchantments(itemStack).isEmpty()) {
      player.sendMessage(Enchants.prefix("&cYou must have enchants on this item in order to use this &b&lTransmog Scroll&7."));
      return false;
    } 
    return true;
  }
  
  public boolean tryToApply(Player player, ItemStack itemStack, ItemStack cursor) {
    Map<CustomEnchantment, Integer> enchants = EnchantmentAPI.getEnchantments(itemStack);
    TreeMap<CustomEnchantment, Integer> newEnchants = new TreeMap<>(ENCHANTMENT_COMPARATOR);
    newEnchants.putAll(enchants);
    EnchantmentAPI.removeEnchantments(itemStack);
    for (Map.Entry<CustomEnchantment, Integer> entry : newEnchants.entrySet()) {
      CustomEnchantment enchant = entry.getKey();
      int level = entry.getValue();
      enchant.addToItem(itemStack, level);
    } 
    ItemMeta itemMeta = itemStack.getItemMeta();
    if (itemMeta == null || !itemMeta.hasDisplayName())
      return true; 
    boolean neatWrapped = false;
    String displayName = itemMeta.getDisplayName();
    if (displayName.contains("[") && displayName.contains("]")) {
      String beginning = displayName.substring(0, displayName.indexOf("[") - 4);
      if (displayName.endsWith("]")) {
        displayName = beginning.trim();
      } else {
        displayName = beginning + displayName.substring(Math.min(displayName.indexOf("]") + 1, displayName.length() - 1)).trim();
      } 
    } 
    if (displayName.contains(") && displayName.endsWith(")) {
      neatWrapped = true;
      displayName = displayName.substring(4, displayName.length() - 4).trim();
    } 
    displayName = displayName + StringUtil.colorFormat(" &d&l[&b&l&n{0}&r&d&l]", newEnchants.size());
    if (neatWrapped)
      displayName = StringUtil.colorFormat("{0}", displayName);
    itemMeta.setDisplayName(displayName);
    itemStack.setItemMeta(itemMeta);
    StatTrackerScroll.get().invalidate(itemStack);
    return true;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */